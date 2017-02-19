package smartloc.driver.communication.raw.internet;

import android.os.AsyncTask;

import java.util.HashMap;
import java.util.Map;

import smartloc.driver.Main;
import smartloc.driver.communication.CompositePacket;
import smartloc.driver.communication.raw.RawSender;

class AsyncHttpRequest extends AsyncTask<Void, Void, String> {
    //Data
    private CompositePacket compositePacket;

    AsyncHttpRequest(CompositePacket compositePacket) {
        this.compositePacket = compositePacket;
    }

    @Override
    protected String doInBackground(Void... methodParams) {
        Map<String, String> params = new HashMap<>();
        params.put(RawSender.PARAM_KEY_TO_HANDLE, compositePacket.toSendableString());

        return Main.getInstance().getSender().getRawSender().getHttpRawSender().rawHttpRequest(params);
    }

    @Override
    protected void onPostExecute(String s) {
        Main.getInstance().getSender().getRawSender().getHttpRawSender().handleAsyncHttpRequestResponse(s, compositePacket);
    }
}
