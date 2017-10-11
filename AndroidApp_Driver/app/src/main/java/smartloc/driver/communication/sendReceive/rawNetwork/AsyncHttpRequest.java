package smartloc.driver.communication.sendReceive.rawNetwork;

import android.os.AsyncTask;
import android.util.Pair;

import java.util.HashMap;
import java.util.Map;

import smartloc.driver.main.Main;
import smartloc.driver.utils.MyLog;
import smartloc.driver.utils.Util;
import smartloc.driver.communication.packet.CompositePacket;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.utils.BinaryDataWrapper;
import smartloc.driver.communication.sendReceive.raw.RawSender;
import smartloc.driver.persistentData.PersistentData;


//==================================================================================================
class AsyncHttpRequest extends AsyncTask<Void, Void, String> {

    //Data
    private CompositePacket compositePacket;
    private String usedPassword;

    //Result
    private String response;
    private int statusCode = -1;

    //Constants
    private static final String LOG_TAG = "AsyncHttpRequest";


    //----------------------------------------------------------------------------------------------
    AsyncHttpRequest(CompositePacket compositePacket) {
        this.compositePacket = compositePacket;
    }


    // ASYNC TASK
    //----------------------------------------------------------------------------------------------
    @Override
    protected String doInBackground(Void... methodParams) {

        PersistentData persistentData = Main.getInstance().getPersistentData();

        Map<String, String> params = new HashMap<>();
        params.put(RawSender.COMPOSITE_PACKET_KEY, compositePacket.toSendableString());

        // TODO : Sprawdzić czy obsłużono przypadek braku hasła tutaj. Jesli nie - obsłuzyć.
        String password = persistentData.getPassword();
        if (password != null)
            params.put(RawSender.PASSWORD_KEY, password);
        usedPassword = password;

        params.put(RawSender.PHONE_NUMBER_KEY, Util.getPhoneNumber());

        BinaryDataWrapper data = null;
        for (Packet packet : compositePacket.getPackets()) {
            if (packet.getBinaryData() != null) {
                if (data == null) {
                    data = packet.getBinaryData();
                }
                else {
                    MyLog.e(LOG_TAG, "Cannot send many files at once");
                }
            }
        }

        Pair<String, Integer> result = Main.getInstance()
                                           .getScheduler()
                                           .getRawSender()
                                           .getHttpRawSender()
                                           .rawHttpRequest(params, data);

        if (result != null) {
            response = result.first;
            statusCode = result.second;
        }
        else {
            response = null;
            statusCode = -1;
        }

        return null;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onPostExecute(String unused) {
        Main.getInstance()
            .getScheduler()
            .getRawSender()
            .getHttpRawSender()
            .handleAsyncHttpRequestResponse(response, statusCode, usedPassword, compositePacket);
    }
}
