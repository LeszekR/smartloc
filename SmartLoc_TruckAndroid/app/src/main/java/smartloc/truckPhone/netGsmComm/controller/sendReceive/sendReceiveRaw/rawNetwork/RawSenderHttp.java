package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork;

import android.net.Uri;
import android.util.Pair;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckPhone.R;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;
import smartloc.truckPhone.utils.BinaryDataWrapper;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.DebugSettings;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class RawSenderHttp {

    private static final String LOG_TAG = "RawSender_HTTP";

    private Main main;
    private Config config;
    private ReqsStorage reqsStorage;
    private SendStorage sendStorage;
    private PacketUtil packetUtil;
    private Util util;
    private DebugSettings debugSettings;

    // Circular dependencies necessary in send-receive feedback-loop flow (returning unsent
    // packets to SchedulerOutbox on failure, calling Receiver on success)
    @Setter private SchedulerOutbox schedulerOutbox;
    @Setter private RawReceiver rawReceiver;
    //    private HttpFeedbackBox httpFeedbackBox;


    @NonNull
    public List<Packet> packetsBeingSent = new ArrayList<>();

    private static final String BOUNDARY_PREFIX = "--";
    private static final String BOUNDARY_NAME = "*****";


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public RawSenderHttp(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull SendStorage sendStorage,
            @NonNull ReqsStorage reqsStorage,
            @NonNull PacketUtil packetUtil,
            @NonNull Util util,
            @NonNull DebugSettings debugSettings) {
//            @NonNull HttpFeedbackBox httpFeedbackBox) {

        this.config = config;
        this.main = main;
        this.sendStorage = sendStorage;
        this.reqsStorage = reqsStorage;
        this.packetUtil = packetUtil;
        this.util = util;
        this.debugSettings = debugSettings;

//        this.rawReceiver = httpFeedbackBox.getRawReceiver();
//        this.schedulerOutbox = httpFeedbackBox.getSchedulerOutbox();
    }


    // PUBLIC
    //==============================================================================================
    public void trySend(@NonNull CompositePacket compositePacket) {

        MyLog.d(LOG_TAG, "SENDING: " + packetUtil.toSendableString(compositePacket));

        packetsBeingSent.addAll(compositePacket.getPackets());

        try {
            AsyncHttpRequest asyncHttpRequest = main.appGraph.asyncHttpRequest();
            asyncHttpRequest.setRawSenderHttp(this);
            asyncHttpRequest.setCompositePacket(compositePacket);
            asyncHttpRequest.execute();
//            new AsyncHttpRequest(compositePacket).execute();
        } catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not create an async http request: " + util.exceptionToString(e));
            packetsBeingSent.removeAll(compositePacket.getPackets());
        }
    }

    //----------------------------------------------------------------------------------------------
    public boolean isBeingSent(Packet packet) {
        return packetsBeingSent.contains(packet);
    }


    // ---------------------------------------------------------------------------------------------
    public boolean isSendingNow(Packet packet) {
        return packetsBeingSent.contains(packet);
    }


    // HTTP REQUEST AND RESPONSE
    //==============================================================================================
    @Nullable
    Pair<String, Integer> rawHttpRequest(Map<String, String> params, @Nullable BinaryDataWrapper file) {
        HttpsURLConnection conn = null;
        try {
            conn = makeHttpsURLConn();
            conn.setRequestMethod("POST");
            conn.setDoInput(true);
            conn.setDoOutput(true);

            if (!trySetPayload(params, file, conn)) return null;

            conn.connect();

            return retrieveResponse(conn);
        }

        // connection failed
        catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not send HTTP request: " + util.exceptionToString(e));
            return null;    // TODO connection will not be closed in "finally" - perhaps remove this "return"?
        } finally {
            if (conn != null)
                conn.disconnect();
        }
    }

    //----------------------------------------------------------------------------------------------
    void handleAsyncHttpRequestResponse(
            @Nullable String response,
            int statusCode,
            String usedPassword,
            @NonNull CompositePacket sentCompositePacket) {

        MyLog.v(LOG_TAG, "Http request status code: " + statusCode + ", response: " + response);

        List<Packet> sentPackets = sentCompositePacket.getPackets();


        // remove packets sent just now from packets still remaining to be sent
        // in this instance of RawSenderHttp
        packetsBeingSent.removeAll(sentPackets);


        // Change the password if:
        // - it's been rejected by the server
        // - and it has not changed (it could've changed asynchronously in the meantime)
        // Setting password to null will trigger authenticationChecker.update in Main.triggerUpdateOfEverything()
        boolean unauthorized = statusCode == HttpURLConnection.HTTP_UNAUTHORIZED;
        boolean passwordSame = util.stringsSame(reqsStorage.getPassword(), usedPassword);
        if (unauthorized && passwordSame)
            reqsStorage.setPassword(null);


        // Server rejected the message
        if (statusCode != HttpURLConnection.HTTP_OK) {

            // merge packets which failed to be sent back with new ones that were added
            // to MainStorage while they waited for their http response
            for (Packet packet : sentPackets)
                schedulerOutbox.tryMergeWithExistingPacket(packet);

            // record error-response for the user to see it
            reqsStorage.setLastNetworkRequestStatus(new LastNetworkRequestStatus(statusCode, response, usedPassword));
        }

        // Succesful transmission to server
        else {
            // remove successfully sent packets from packets to send waiting in mainStorage
            Set<Packet> packetsToSend = sendStorage.getPacketsToSend();
            packetsToSend.removeAll(sentPackets);
            sendStorage.setPacketsToSend(packetsToSend);

            // handle message if any
            if (response != null) {
                response = response.trim(); // for some reason it ends with a newline
                if (!response.isEmpty())
                    rawReceiver.received(response);
            }
        }
    }

//    //----------------------------------------------------------------------------------------------
//    Pair<String, Integer> rawHttpRequest(Map<String, String> params) {
//        return rawHttpRequest(params, null);
//    }


    // PRIVATE
    //==============================================================================================
    private HttpsURLConnection makeHttpsURLConn() throws Exception {

        HttpsURLConnection urlConnection;

        // DEBUG on emulator - we set self-signed apache cert as trusted
        if (Util.isEmulator()) {
            String serverAddress = config.SERVER_URL.replace("***", config.SERVER_IP_EMULATOR);
            URL url = new URL(serverAddress);
            urlConnection = makeURLConnWithLocalSelfSignedCA(url);
            urlConnection.setReadTimeout(30000);
            urlConnection.setConnectTimeout(45000);
        }
        // DEBUG real device in LAN - we set self-signed apache cert as trusted
        else if (debugSettings.USE_LAN_SERVER) {
            String serverAddress = config.SERVER_URL.replace("***", debugSettings.SERVER_LAN_IP);
            URL url = new URL(serverAddress);
            urlConnection = makeURLConnWithLocalSelfSignedCA(url);
            urlConnection.setReadTimeout(10000);
            urlConnection.setConnectTimeout(15000);
        }
        // PRODUCTION version - CA cert must be publicly valid
        else {
            String serverAddress = config.SERVER_URL.replace("***", config.SERVER_IP_WEB);
            URL url = new URL(serverAddress);
            urlConnection = (HttpsURLConnection) url.openConnection();
            urlConnection.setReadTimeout(10000);
            urlConnection.setConnectTimeout(15000);
        }
        return urlConnection;
    }

    //----------------------------------------------------------------------------------------------
    @NonNull
    private HttpsURLConnection makeURLConnWithLocalSelfSignedCA(URL url)
            throws CertificateException, IOException, KeyStoreException, NoSuchAlgorithmException, KeyManagementException {

        // Load CAs from an InputStream
        // (CA could be from a resource or ByteArrayInputStream or ...)
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        //InputStream caInput = main.getResources().openRawResource(R.raw.smartloc_for_emulator);
        InputStream caInput = main.getResources().openRawResource(R.raw.readme_ssl_cert_needed_here);
        Certificate ca;
        try {
            ca = cf.generateCertificate(caInput);
        } finally {
            caInput.close();
        }

        // Create a KeyStore containing our trusted CAs
        String keyStoreType = KeyStore.getDefaultType();
        KeyStore keyStore = KeyStore.getInstance(keyStoreType);
        keyStore.load(null, null);
        keyStore.setCertificateEntry("apache_local_emul", ca);

        // Create a TrustManager that trusts the CAs in our KeyStore
        String tmfAlgorithm = TrustManagerFactory.getDefaultAlgorithm();
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(tmfAlgorithm);
        tmf.init(keyStore);

        // Create an SSLContext that uses our TrustManager
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, tmf.getTrustManagers(), null);

        // Tell the URLConnection to use a SocketFactory from our SSLContext
        HttpsURLConnection urlConnection;
        urlConnection = (HttpsURLConnection) url.openConnection();
        urlConnection.setSSLSocketFactory(context.getSocketFactory());
        return urlConnection;
    }

    //----------------------------------------------------------------------------------------------
    private boolean trySetPayload(
            Map<String, String> params,
            @Nullable BinaryDataWrapper file,
            HttpsURLConnection conn)
            throws IOException {

        // payload type
        if (file == null) {
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        } else {
            conn.setRequestProperty("Connection", "Keep-Alive");
            conn.setRequestProperty("Cache-Control", "no-cache");
            conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + BOUNDARY_NAME);
        }

        // put payload in the request
        OutputStream os = null;
        try {
            os = conn.getOutputStream();
            if (file == null)
                setUrlEncodedParameters(params, os);
            else
                setMultipartFormAndDataRequest(params, file, os);
        }

        // clean up
        finally {
            try {
                if (os != null)
                    os.close();
            } catch (Exception e) {
                MyLog.e(LOG_TAG, "Could not close oubput stream while sending HTTP request: " + util.exceptionToString(e));
                return false;
            }
        }

        return true;
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    private Pair<String, Integer> retrieveResponse(HttpsURLConnection conn) throws IOException {
        BufferedReader reader = null;
        try {
            InputStream inputStream;

            try {
                inputStream = conn.getInputStream();
            } catch (Exception e) {
                MyLog.e(LOG_TAG, "Could not get input stream from HTTP reseponse: " + util.exceptionToString(e));
                try {
                    inputStream = conn.getErrorStream();
                } catch (Exception e2) {
                    MyLog.e(LOG_TAG, "Could not get error stream from HTTP reseponse: " + util.exceptionToString(e));
                    inputStream = null;
                }
            }

            // no payload in the response or error
            if (inputStream == null)
                return new Pair<>(null, conn.getResponseCode());

            // retrieving payload
            reader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuffer buffer = new StringBuffer();
            String line;
            while ((line = reader.readLine()) != null) {
                buffer.append(line).append('\n');
            }
            return new Pair<>(buffer.toString(), conn.getResponseCode());
        }

        // clean up
        finally {
            try {
                if (reader != null)
                    reader.close();
            } catch (Exception e) {
                MyLog.e(LOG_TAG, "could not close input stream while sending HTTP request: " + util.exceptionToString(e));
                return null;
            }
        }
    }

    //----------------------------------------------------------------------------------------------
    private void setUrlEncodedParameters(
            @Nullable Map<String, String> params,
            OutputStream os)
            throws IOException {
        Uri.Builder builder = new Uri.Builder();

        if (params != null) {
            for (Map.Entry<String, String> elem : params.entrySet()) {
                builder.appendQueryParameter(elem.getKey(), elem.getValue());
            }
        }
        String query = builder.build().getEncodedQuery();

        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
        writer.write(query);
        writer.flush();
    }

    //----------------------------------------------------------------------------------------------
    private void setMultipartFormAndDataRequest(
            @Nullable Map<String, String> params,
            @Nullable BinaryDataWrapper file,
            @NonNull OutputStream os)
            throws IOException {

        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));

        if (params != null) {
            for (Map.Entry<String, String> elem : params.entrySet()) {
                printBoundary(false, writer);
                printContentDisposition(elem.getKey(), writer);

                writer.write("\r\n");
                writer.write(elem.getValue());
                writer.write("\r\n");
            }
        }

        if (file != null) {
            printBoundary(false, writer);
            printContentDisposition(file.getName(), file.getFilename(), writer);
            writer.write("\r\n");
            writer.flush();

            os.write(file.getData());

            writer.write("\r\n");
        }

        printBoundary(true, writer);
        writer.flush();
    }

    //----------------------------------------------------------------------------------------------
    private void printBoundary(boolean isFinal, Writer writer) throws IOException {
        writer.write(BOUNDARY_PREFIX + BOUNDARY_NAME + (isFinal ? BOUNDARY_PREFIX : "") + "\r\n");
    }

    //----------------------------------------------------------------------------------------------
    private void printContentDisposition(String fieldName, Writer writer) throws IOException {
        writer.write("Content-Disposition: form-data; id=\"" + fieldName + "\"\r\n");
    }

    //----------------------------------------------------------------------------------------------
    private void printContentDisposition(String fieldName, String filename, Writer writer) throws IOException {
        writer.write("Content-Disposition: form-data; id=\"" +
                fieldName + "\";filename=\"" +
                filename + "\"\r\n");
    }


    // ********************************************
    //TODO - usunąć po testach - FOR TESTING ONLY
    //==============================================================================================
    @NonNull
    public List<Packet> getPacketsBeingSent() {
        return packetsBeingSent;
    }
    // ********************************************
}
