package smartloc.driver.talk;

import android.os.AsyncTask;

import java.util.Map;

import smartloc.driver.Main;

public class AsyncHttpRequest extends AsyncTask<Void, Void, String> {
    //Data
    private MessageTypeToServer messageType;
    private Map<String, String> params;

    public AsyncHttpRequest(MessageTypeToServer messageType, Map<String, String> params) {
        this.messageType = messageType;
        this.params = params;
    }

    @Override
    protected String doInBackground(Void... methodParams) {
        String URL = ServerAddress.AddressOf(messageType);
        return Main.getInstance().getTalker().getHttpTalker().rawHttpRequest(URL, params);
    }

    @Override
    protected void onPostExecute(String s) {
        if(s != null)
            Main.getInstance().getTalker().getHttpTalker().handleAsyncHttpRequestResponse(s, messageType, params);
    }
}
