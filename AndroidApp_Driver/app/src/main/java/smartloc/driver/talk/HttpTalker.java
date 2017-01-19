package smartloc.driver.talk;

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
import java.util.HashMap;
import java.util.Map;

import smartloc.driver.Main;

import static smartloc.server.ServerValues.SERVER_IP;

class HttpTalker {
    //Constants
    private static final String LOG_TAG = "HttpTalker";
    private static final String SERVER_URL = "http://" + SERVER_IP + "/php/0013_zapisz_wiad_telef.php";
    private static final String MESSAGE_POST_FIELD_NAME = "w";

    void handleAsyncHttpRequestResponse(String response, Map<String, String> sentParams) {
        Log.v(LOG_TAG, "Http request response: " + response);

        Main.getInstance().getTalker().handleMessageFromServer(response);
    }

    void sendHttpMessage(String message) {
        Log.v(LOG_TAG, "Sending http message asynchronously: " + message);

        Map<String, String> params = new HashMap<String, String>();
        params.put(MESSAGE_POST_FIELD_NAME, message);

        new AsyncHttpRequest(SERVER_URL, params).execute();
    }

    String rawHttpRequest(String URL, Map<String, String> params) {
        try {
            URL url = new URL(URL);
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
