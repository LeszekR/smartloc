package smartloc.driver.talk;

import android.os.AsyncTask;

import java.util.Map;

import smartloc.driver.Main;

public class AsyncHttpRequest extends AsyncTask<Void, Void, String> {
    private MessageTypeToServer messageType;
    private Map<String, String> params;

    public AsyncHttpRequest(MessageTypeToServer messageType, Map<String, String> params) {
        this.messageType = messageType;
        this.params = params;
    }

    @Override
    protected String doInBackground(Void... params) {
        return Main.getInstance().getTalker().getHttpTalker().rawHttpRequest(null);
    }

    @Override
    protected void onPostExecute(String s) {
        if(s != null)
            Main.getInstance().getTalker().getHttpTalker().handleAsyncHttpRequestResponse(s, messageType, params);
    }
}
