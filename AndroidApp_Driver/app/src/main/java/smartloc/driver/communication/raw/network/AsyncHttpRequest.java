package smartloc.driver.communication.raw.network;

import android.os.AsyncTask;
import android.util.Pair;

import java.util.HashMap;
import java.util.Map;

import smartloc.driver.Main;
import smartloc.driver.communication.CompositePacket;
import smartloc.driver.communication.raw.RawSender;

class AsyncHttpRequest extends AsyncTask<Void, Void, String> {
    //Data
    private CompositePacket compositePacket;

    //Result
    private String response;
    private int statusCode = -1;

    AsyncHttpRequest(CompositePacket compositePacket) {
        this.compositePacket = compositePacket;
    }

    @Override
    protected String doInBackground(Void... methodParams) {
        Map<String, String> params = new HashMap<>();
        params.put(RawSender.PARAM_KEY_TO_HANDLE, compositePacket.toSendableString());

        Pair<String, Integer> result = Main.getInstance()
                .getSender()
                .getRawSender()
                .getHttpRawSender()
                .rawHttpRequest(params);

        if( result != null ) {
            response = result.first;
            statusCode = result.second;
        }
        else {
            response = null;
            statusCode = -1;
        }

        return null;
    }

    @Override
    protected void onPostExecute(String unused) {
        Main.getInstance()
                .getSender()
                .getRawSender()
                .getHttpRawSender()
                .handleAsyncHttpRequestResponse(response, statusCode, compositePacket);
    }
}
