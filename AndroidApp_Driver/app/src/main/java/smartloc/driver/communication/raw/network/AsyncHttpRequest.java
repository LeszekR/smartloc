package smartloc.driver.communication.raw.network;

import android.os.AsyncTask;
import android.util.Log;
import android.util.Pair;

import java.util.HashMap;
import java.util.Map;

import smartloc.driver.Main;
import smartloc.driver.Util;
import smartloc.driver.communication.CompositePacket;
import smartloc.driver.communication.Packet;
import smartloc.driver.communication.PacketTypeToServer;
import smartloc.driver.communication.raw.BinaryDataWrapper;
import smartloc.driver.communication.raw.RawSender;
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
        for(Packet packet: compositePacket.getPackets()){
            if (packet.getBinaryData() != null) {
                if (data == null) {
                    data = packet.getBinaryData();
                }
                else {
                    Log.e(LOG_TAG, "Cannot send many files at once");
                }
            }
        }

        Pair<String, Integer> result = Main.getInstance()
                .getSender()
                .getRawSender()
                .getHttpRawSender()
                .rawHttpRequest(params, data);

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
