package smartloc.driver.communication.sendReceive.rawNetwork;

import android.os.AsyncTask;
import android.util.Pair;

import java.util.HashMap;
import java.util.Map;

import smartloc.driver.config.Config;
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

    private static final String LOG_TAG = "AsyncHttpRequest";

    //Data
    private CompositePacket compositePacket;
    private String usedPassword;

    //Result
    private String response;
    private int statusCode = -1;


    // CONSTRUCTOR
    //==============================================================================================
    AsyncHttpRequest(CompositePacket compositePacket) {
        this.compositePacket = compositePacket;
    }


    // ASYNC TASK
    //==============================================================================================
    @Override
    protected String doInBackground(Void... methodParams) {

        PersistentData persistentData = Main.getInstance().getPersistentData();

        Map<String, String> params = new HashMap<>();
        params.put(Config.COMPOSITE_PACKET_KEY, compositePacket.toSendableString());

        String password = persistentData.getPassword();
        usedPassword = password;

        // TODO : Sprawdzić czy obsłużono przypadek braku hasła tutaj. Jesli nie - obsłuzyć.
        if (password != null)
            params.put(Config.PASSWORD_KEY, password);

        params.put(Config.PHONE_NUMBER_KEY, Util.getPhoneNumber());

        BinaryDataWrapper data = null;
        for (Packet packet : compositePacket.getPackets()) {
            if (packet.getBinaryData() != null) {
                if (data == null)
                    data = packet.getBinaryData();
                else
                    MyLog.e(LOG_TAG, "Cannot send many files at once");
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
