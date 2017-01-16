package smartloc.driver.talk;

import android.os.AsyncTask;

import java.util.Map;

import smartloc.driver.Main;

public class AsyncHttpRequest extends AsyncTask<Void, Void, String> {
    //Data
    private String URL;
    private Map<String, String> params;

    public AsyncHttpRequest(String URL, Map<String, String> params) {
        this.URL = URL;
        this.params = params;
    }

    @Override
    protected String doInBackground(Void... methodParams) {
        return Main.getInstance().getTalker().getHttpTalker().rawHttpRequest(URL, params);
    }

    @Override
    protected void onPostExecute(String s) {
        if(s != null)
            Main.getInstance().getTalker().getHttpTalker().handleAsyncHttpRequestResponse(s, params);
    }
}
