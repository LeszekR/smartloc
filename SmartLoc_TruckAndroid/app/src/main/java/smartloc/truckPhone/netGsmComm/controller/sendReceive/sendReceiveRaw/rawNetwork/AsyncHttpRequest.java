package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork;

import android.os.AsyncTask;
import android.util.Pair;

import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;
import smartloc.truckPhone.utils.BinaryDataWrapper;
import smartloc.truckPhone.utils.debugTools.MyLog;

import static smartloc.truckPhone.globals.configuration.StringConstants.COMPOSITE_PACKET_KEY;
import static smartloc.truckPhone.globals.configuration.StringConstants.PASSWORD_KEY;
import static smartloc.truckPhone.globals.configuration.StringConstants.PHONE_NUMBER_KEY;


//==================================================================================================
public class AsyncHttpRequest extends AsyncTask<Void, Void, String> {

    private static final String LOG_TAG = "AsyncHttpRequest";

    @Nullable private String usedPassword;
    @Nullable private String response;
    private int statusCode = -1;


    @Setter private CompositePacket compositePacket;
    @Setter protected RawSenderHttp rawSenderHttp;

    private ReqsStorage reqsStorage;
    private PacketUtil packetUtil;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    AsyncHttpRequest(
            @NonNull ReqsStorage reqsStorage,
            @NonNull PacketUtil packetUtil) {

        this.reqsStorage = reqsStorage;
        this.packetUtil = packetUtil;
    }


    // ASYNC TASK
    //==============================================================================================
    @Nullable
    @Override
    protected String doInBackground(Void... methodParams) {

        Map<String, String> params = new HashMap<>();


        // phone number
        params.put(PHONE_NUMBER_KEY, reqsStorage.getPhoneNo());

        // password, if we have one
        // TODO : Sprawdzić czy obsłużono przypadek braku hasła tutaj. Jesli nie - obsłuzyć.
        String password = reqsStorage.getPassword();
        usedPassword = password;
        if (password != null)
            params.put(PASSWORD_KEY, password);

        // payload - packets we want to send to the server
        params.put(COMPOSITE_PACKET_KEY, packetUtil.toSendableString(compositePacket));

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
        Pair<String, Integer> result = rawSenderHttp.rawHttpRequest(params, data);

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
        rawSenderHttp.handleAsyncHttpRequestResponse(
                response,
                statusCode,
                usedPassword,
                compositePacket);
    }
}
