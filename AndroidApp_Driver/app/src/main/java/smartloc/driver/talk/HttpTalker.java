package smartloc.driver.talk;

import android.net.Uri;
import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.URL;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

import smartloc.driver.Main;

public class HttpTalker {
    private final String LogTag = "Talker";
    private final String ServerURL = "127.0.0.1";

    public void handleHttpMessageFromServer(String message) {
        Main.getInstance().getTalker().handleMessageFromServer(message);
    }

    public void handleAsyncHttpRequestResponse(String response, MessageTypeToServer messageType, Map<String, String> params) {
        // TODO
    }

    public void sendHttpMessage(MessageTypeToServer messageType, Map<String, String> params) {
        new AsyncHttpRequest(messageType, params).execute();
    }

    public String rawHttpRequest(Map<String, String> params) {
        try {
            URL url = new URL(ServerURL);
            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();

            conn.setReadTimeout(10000);
            conn.setConnectTimeout(15000);
            conn.setRequestMethod("POST");
            conn.setDoInput(true);
            conn.setDoOutput(true);

            Uri.Builder builder = new Uri.Builder();

            for(Map.Entry<String, String> elem : params.entrySet()) {
                builder.appendQueryParameter(elem.getKey(), elem.getValue());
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
                    Log.e(LogTag, "Could not close streams while sending HTTP request.", e);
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
                    Log.e(LogTag, "Could not close streams while sending HTTP request.", e);
                    return null;
                }
            }
        }
        catch(Exception e) {
            Log.e(LogTag, "Could not send HTTP request.", e);
            return null;
        }
    }
}
