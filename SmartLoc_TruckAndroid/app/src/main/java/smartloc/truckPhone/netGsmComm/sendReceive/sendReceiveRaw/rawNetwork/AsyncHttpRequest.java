package smartloc.truckPhone.netGsmComm.sendReceive.sendReceiveRaw.rawNetwork;

import android.os.AsyncTask;
import android.support.annotation.Nullable;
import android.util.Pair;

import java.util.HashMap;
import java.util.Map;

import smartloc.truckPhone.netGsmComm.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.packet.Packet;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.storage.Storage;
import smartloc.truckPhone.utils.BinaryDataWrapper;
import smartloc.truckPhone.utils.debugTools.MyLog;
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

        Storage storage = Main.getInstance().getStorage();
        Map<String, String> params = new HashMap<>();


        // phone number
        params.put(Config.PHONE_NUMBER_KEY, Util.getPhoneNumber());

        // password, if we have one
        // TODO : Sprawdzić czy obsłużono przypadek braku hasła tutaj. Jesli nie - obsłuzyć.
        String password = storage.getPassword();
        usedPassword = password;
        if (password != null)
            params.put(Config.PASSWORD_KEY, password);

        // payload - packets we want to send to the server
        params.put(Config.COMPOSITE_PACKET_KEY, compositePacket.toSendableString());

        // picture, if found it in a packet - but only one per one transmission
        BinaryDataWrapper data = null;
        for (Packet packet : compositePacket.getPackets()) {
            if (packet.getBinaryData() != null) {
                if (data == null)
                    data = packet.getBinaryData();
                else
                    MyLog.e(LOG_TAG, "Cannot send many files at once");
            }
        }

        // send request to the server
        Pair<String, Integer> result = Main.getInstance()
                                           .getSender()
                                           .getRawSender()
                                           .getHttpRawSender().rawHttpRequest(params, data);

        // process the response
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
