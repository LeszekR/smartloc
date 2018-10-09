package smartloc.truckPhone.communication.sendReceive.rawNetwork;

import android.os.AsyncTask;
import android.support.annotation.Nullable;
import android.util.Pair;

import java.util.HashMap;
import java.util.Map;

import smartloc.truckPhone.communication.packet.CompositePacket;
import smartloc.truckPhone.communication.packet.Packet;
import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.utils.BinaryDataWrapper;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
class AsyncHttpRequest extends AsyncTask<Void, Void, String> {

    private static final String LOG_TAG = "AsyncHttpRequest";

    //Data
    private final CompositePacket compositePacket;
    @Nullable
    private String usedPassword;

    //Result
    @Nullable
    private String response;
    private int statusCode = -1;


    // CONSTRUCTOR
    //==============================================================================================
    AsyncHttpRequest(CompositePacket compositePacket) {
        this.compositePacket = compositePacket;
    }


    // ASYNC TASK
    //==============================================================================================
    @Nullable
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
                                           .getSender()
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
            .getSender()
            .getRawSender()
            .getHttpRawSender()
            .handleAsyncHttpRequestResponse(response, statusCode, usedPassword, compositePacket);
    }
}
