package smartloc.driver.communication.sendReceive.rawNetwork;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import smartloc.driver.main.Main;
import smartloc.driver.utils.BinaryDataWrapper;
import smartloc.driver.utils.DebugSettings;
import smartloc.driver.utils.MyLog;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.utils.Util;
import smartloc.driver.communication.packet.CompositePacket;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.sendReceive.raw.RawSender;


//==================================================================================================
public class RawSender_Http {

    private static final String LOG_TAG = "RawSender_HTTP";

    //Working vars
    public List<Packet> packetsBeingSent = new ArrayList<>();

    //Constants
    private static final String SERVER_URL = "http://" + RawSender.SERVER_IP + "/php/msg_phone/phone_http.php";
    private static final String BOUNDARY_PREFIX = "--";
    private static final String BOUNDARY_NAME = "*****";


    // PUBLIC
    //==============================================================================================
    public void trySend(CompositePacket compositePacket) {

//        MyLog.v(LOG_TAG, "Sending composite packet via http asynchronously: " + compositePacket.toSendableString());
        MyLog.v(LOG_TAG, "Sending composite packet via http asynchronously: ");

        packetsBeingSent.addAll(compositePacket.getPackets());

        // TODO: usunąć po testach
        MyLog.d(LOG_TAG, "******************************");
        MyLog.d(LOG_TAG, " WHAT IS BEING SENT NOW:");
        DebugSettings.logAllPacketsInList(getPacketsBeingSent(), false);
        MyLog.d(LOG_TAG, "******************************");


        try {
            new AsyncHttpRequest(compositePacket).execute();
        }
        catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not create an async http request: " + Util.exceptionToString(e));
            packetsBeingSent.removeAll(compositePacket.getPackets());
        }
    }

    //----------------------------------------------------------------------------------------------
    public boolean isBeingSent(Packet packet) {
        return packetsBeingSent.contains(packet);
    }


    // PACKAGE
    //==============================================================================================
    void handleAsyncHttpRequestResponse(
            String response,
            int statusCode,
            String usedPassword,
            CompositePacket sentCompositePacket) {

        MyLog.v(LOG_TAG, "Http request status code: " + statusCode + ", response: " + response);

        List<Packet> sentPackets = sentCompositePacket.getPackets();

        // remove from packets being sent
        packetsBeingSent.removeAll(sentPackets);

        PersistentData persistentData = Main.getInstance().getPersistentData();

        //If it's HTTP_UNAUTHORIZED then check if we used our current password (it could've changed in the meantime),
        //if not, then just don't set it as the last network request
        //
        if (statusCode != HttpURLConnection.HTTP_UNAUTHORIZED || Util.stringsSame(persistentData.getPassword(), usedPassword)) {
            LastNetworkRequestStatus lastNetworkRequestStatus = new LastNetworkRequestStatus(statusCode, response, usedPassword);
            persistentData.setLastNetworkRequestStatus(lastNetworkRequestStatus);
        }

        if (statusCode == HttpURLConnection.HTTP_OK) {
            Set<Packet> packetsToSend = persistentData.getPacketsToSend();

            // remove from packets to send, because sent successfully
            packetsToSend.removeAll(sentPackets);
            persistentData.setPacketsToSend(packetsToSend);

            // handle message if any
            if (response != null) {
                response = response.trim(); // for some reason it ends with a newline

                if (!response.isEmpty())
                    Main.getInstance().getReceiver().getRawReceiver().received(response);
            }
        }
    }

    //----------------------------------------------------------------------------------------------
    Pair<String, Integer> rawHttpRequest(Map<String, String> params) {
        return rawHttpRequest(params, null);
    }

    //----------------------------------------------------------------------------------------------
    Pair<String, Integer> rawHttpRequest(Map<String, String> params, BinaryDataWrapper file) {
        try {
            URL url = new URL(SERVER_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setReadTimeout(10000);
            conn.setConnectTimeout(15000);
            conn.setRequestMethod("POST");
            conn.setDoInput(true);
            conn.setDoOutput(true);

            if (file == null) {
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            }
            else {
                conn.setRequestProperty("Connection", "Keep-Alive");
                conn.setRequestProperty("Cache-Control", "no-cache");
                conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + BOUNDARY_NAME);
            }

            OutputStream os = null;
            BufferedWriter writer = null;
            try {
                os = conn.getOutputStream();

                if (file == null) {
                    getUrlEncodedParameters(params, os);
                }
                else {
                    getMultipartFormAndDataRequest(params, file, os);
                }
            }
            finally {
                try {
                    if (os != null)
                        os.close();

                    if (writer != null)
                        writer.close();
                }
                catch (Exception e) {
                    MyLog.e(LOG_TAG, "Could not close streams while sending HTTP request: " + Util.exceptionToString(e));
                    return null;
                }
            }

            conn.connect();

            BufferedReader reader = null;
            try {
                InputStream inputStream;

                try {
                    inputStream = conn.getInputStream();
                }
                catch (Exception e) {
                    try {
                        inputStream = conn.getErrorStream();
                    }
                    catch (Exception e2) {
                        inputStream = null;
                    }
                }

                if (inputStream == null)
                    return new Pair<>(null, conn.getResponseCode());

                StringBuffer buffer = new StringBuffer();
                reader = new BufferedReader(new InputStreamReader(inputStream));

                String line;
                while ((line = reader.readLine()) != null) {
                    buffer.append(line + '\n');
                }

                return new Pair<>(buffer.toString(), conn.getResponseCode());
            }
            finally {
                conn.disconnect();

                try {
                    if (reader != null)
                        reader.close();
                }
                catch (Exception e) {
                    MyLog.e(LOG_TAG, "Could not close streams while sending HTTP request: " + Util.exceptionToString(e));
                    return null;
                }
            }
        }
        catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not send HTTP request: " + Util.exceptionToString(e));
            return null;
        }
    }


    // PRIVATE
    //==============================================================================================
    private void getUrlEncodedParameters(Map<String, String> params, OutputStream os) throws IOException {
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
    private void printBoundary(boolean isFinal, Writer writer) throws IOException {
        writer.write(BOUNDARY_PREFIX + BOUNDARY_NAME + (isFinal ? BOUNDARY_PREFIX : "") + "\r\n");
    }

    //----------------------------------------------------------------------------------------------
    private void printContentDisposition(String fieldName, Writer writer) throws IOException {
        writer.write("Content-Disposition: form-data; name=\"" + fieldName + "\"\r\n");
    }

    //----------------------------------------------------------------------------------------------
    private void printContentDisposition(String fieldName, String filename, Writer writer) throws IOException {
        writer.write("Content-Disposition: form-data; name=\"" +
                fieldName + "\";filename=\"" +
                filename + "\"\r\n");
    }

    //----------------------------------------------------------------------------------------------
    private void getMultipartFormAndDataRequest(Map<String, String> params, BinaryDataWrapper file, OutputStream os) throws IOException {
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


    // TODO: usunąć po testach
    public List<Packet> getPacketsBeingSent() {return packetsBeingSent;};
}
