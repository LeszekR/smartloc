package smartloc.driver.communication.raw.internet;

import android.net.Uri;
import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

import smartloc.driver.Main;
import smartloc.driver.communication.CompositePacket;
import smartloc.driver.communication.raw.RawSender;

public class RawSender_Http {
    //Constants
    private static final String LOG_TAG = "RawSender_Http";
    private static final String SERVER_URL = "http://" + RawSender.SERVER_IP + "/php/0031_odb_tel_http.php";

    void handleAsyncHttpRequestResponse(String response, CompositePacket sentCompositePacket) {
        Log.v(LOG_TAG, "Http request response: " + response);

        //TODO: add status code handling

        if( response != null ) {
            response = response.trim(); // for some reason it ends with a newline
            Main.getInstance().getSender().getRawSender().handleMessageFromServer(response);
        }
    }

    public void trySend(CompositePacket compositePacket) {
        Log.v(LOG_TAG, "Sending composite packet via http asynchronously: " + compositePacket.toSendableString());

        new AsyncHttpRequest(compositePacket).execute();
    }

    String rawHttpRequest(Map<String, String> params) {
        try {
            URL url = new URL(SERVER_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setReadTimeout(10000);
            conn.setConnectTimeout(15000);
            conn.setRequestMethod("POST");
            conn.setDoInput(true);
            conn.setDoOutput(true);

            Uri.Builder builder = new Uri.Builder();

            if(params != null) {
                for (Map.Entry<String, String> elem : params.entrySet()) {
                    builder.appendQueryParameter(elem.getKey(), elem.getValue());
                }
            }

            String query = builder.build().getEncodedQuery();

            OutputStream os = null;
            BufferedWriter writer = null;
            try {
                os = conn.getOutputStream();
                writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(query);
                writer.flush();
            }
            finally {
                try {
                    if(os != null)
                        os.close();

                    if(writer != null)
                        writer.close();
                }
                catch(Exception e) {
                    Log.e(LOG_TAG, "Could not close streams while sending HTTP request.", e);
                    return null;
                }
            }

            conn.connect();

            BufferedReader reader = null;
            try {
                InputStream inputStream = conn.getInputStream();

                if(inputStream == null)
                    return null;

                StringBuffer buffer = new StringBuffer();
                reader = new BufferedReader(new InputStreamReader(inputStream));

                String line;
                while((line = reader.readLine()) != null) {
                    buffer.append(line + '\n');
                }

                return buffer.toString();
            }
            finally {
                conn.disconnect();

                try {
                    if (reader != null)
                        reader.close();
                }
                catch(Exception e) {
                    Log.e(LOG_TAG, "Could not close streams while sending HTTP request.", e);
                    return null;
                }
            }
        }
        catch(Exception e) {
            Log.e(LOG_TAG, "Could not send HTTP request.", e);
            return null;
        }
    }
}
