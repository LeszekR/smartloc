package smartloc.driver.communication.raw;

import android.os.AsyncTask;

import java.util.Map;

import smartloc.driver.Main;

class AsyncHttpRequest extends AsyncTask<Void, Void, String> {
    //Data
    private String URL;
    private Map<String, String> params;

    AsyncHttpRequest(String URL, Map<String, String> params) {
        this.URL = URL;
        this.params = params;
    }

    @Override
    protected String doInBackground(Void... methodParams) {
        return Main.getInstance().getSender().getRawSender().getHttpRawSender().rawHttpRequest(URL, params);
    }

    @Override
    protected void onPostExecute(String s) {
        if(s != null)
            Main.getInstance().getSender().getRawSender().getHttpRawSender().handleAsyncHttpRequestResponse(s, URL, params);
    }
}
