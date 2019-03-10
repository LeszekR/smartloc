package smartloc.truckPhone.trySome;

import android.app.Activity;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.support.annotation.NonNull;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;

import smartloc.truckPhone.communication.sendReceive.raw.RawSender;
import smartloc.truckPhone.communication.sendReceive.sendReceive.Sender;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.utils.AuthenticationChecker;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
public class HttpsTester extends AsyncTask<Void, Void, String> {

    private static final String LOG_TAG = "HttpTester";

    Activity context;


    // CONSTRUCTOR
    //==============================================================================================
    public HttpsTester(Activity context) {
        this.context = context;
    }


    // ASYNC TASK
    //==============================================================================================
    @Override
    protected void onPreExecute() {
        if (!Util.isNetworkConnected()) {
            // If no connectivity, cancel task and update Callback with null data.
            Toast.makeText(context, "Brak sieci - nie mogę wykonać połączenia", Toast.LENGTH_SHORT).show();
            cancel(true);
        }
        else {
            Toast.makeText(context, "Zaczynam AsyncTask", Toast.LENGTH_SHORT).show();
        }
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected String doInBackground(Void... params) {
//        Toast.makeText(context, "Testuję HTTPS", Toast.LENGTH_SHORT).show();
//        String tx = connectWiki();
//        return tx;

        Main.getInstance().getScheduler().schedPasswordRequest("mock_HttpTester_firebase");
        Sender authCkeck = new Sender();
        authCkeck.trySendScheduledPackets();
        return null;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onPostExecute(String result) {
        Toast.makeText(context, result, Toast.LENGTH_LONG).show();
    }


    // PRIVATE
    //==============================================================================================
    @NonNull
    private String connectWiki() {
        String result = null;
        HttpsURLConnection connection = null;
        InputStream stream = null;

        try {
            URL url = new URL("https://10.0.2.2");
            connection = (HttpsURLConnection) url.openConnection();
            connection.setReadTimeout(10000);
            connection.setConnectTimeout(10000);
            connection.setRequestMethod("POST");
            connection.setDoInput(true);
            connection.connect();

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpsURLConnection.HTTP_OK) {
                throw new IOException("HTTP error code: " + responseCode);
            }
            // Retrieve the response body as an InputStream.
            stream = connection.getInputStream();
            if (stream != null) {
                // Converts Stream to String with max length of 500.
                result = readStream(stream, 100);
            }
        } catch (IOException e) {
            MyLog.e(LOG_TAG, "Could not create an async http request: " + Util.exceptionToString(e));
            return "Błąd połączenia";
        }
        return result;
    }

    //----------------------------------------------------------------------------------------------

    /**
     * Converts the contents of an InputStream to a String.
     */
    public String readStream(InputStream stream, int maxReadSize) throws IOException, UnsupportedEncodingException {
        Reader reader = null;
        reader = new InputStreamReader(stream, "UTF-8");
        char[] rawBuffer = new char[maxReadSize];
        int readSize;
        StringBuffer buffer = new StringBuffer();
        while (((readSize = reader.read(rawBuffer)) != -1) && maxReadSize > 0) {
            if (readSize > maxReadSize) {
                readSize = maxReadSize;
            }
            buffer.append(rawBuffer, 0, readSize);
            maxReadSize -= readSize;
        }
        return buffer.toString();
    }
}
