package smartloc.truckPhone.trySome;

import android.os.AsyncTask;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.net.URL;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.net.ssl.HttpsURLConnection;

import androidx.annotation.NonNull;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class HttpsTester extends AsyncTask<Void, Void, String> {

    private static final String LOG_TAG = "HttpTester";

    private Main context;
    private AppState appState;
    private SchedulerPositioned schedulerPositioned;
    private Util util;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public HttpsTester(
            @NonNull Main context,
            @NonNull AppState appState,
            @NonNull SchedulerPositioned schedulerPositioned,
            @NonNull Util util) {

        this.context = context;
        this.appState = appState;
        this.schedulerPositioned = schedulerPositioned;
        this.util = util;
    }


    // ASYNC TASK
    //==============================================================================================
    @Override
    protected void onPreExecute() {
        if (!appState.isNetworkConnected()) {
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
//        String tx = connectWiki();
//        return tx;

        schedulerPositioned.schedulePasswordRequest("mock_HttpTester_firebase");
//        Sender authCkeck = new Sender();
//        authCkeck.trySendScheduledPackets();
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
            MyLog.e(LOG_TAG, "Could not create an async http request: " + util.exceptionToString(e));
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
