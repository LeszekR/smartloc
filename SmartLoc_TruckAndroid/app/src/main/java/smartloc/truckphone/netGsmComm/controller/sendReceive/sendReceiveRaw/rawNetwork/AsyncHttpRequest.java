package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork;

import android.os.AsyncTask;
import android.util.Pair;

import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.model.BinaryDataWrapper;
import smartloc.truckphone.netGsmComm.model.packet.CompositePacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerUtil;
import smartloc.truckphone.utils.debugTools.MyLog;

import static smartloc.truckphone.globals.configuration.StringConstants.COMPOSITE_PACKET_KEY;
import static smartloc.truckphone.globals.configuration.StringConstants.PASSWORD_KEY;
import static smartloc.truckphone.globals.configuration.StringConstants.PHONE_NUMBER_KEY;


public class AsyncHttpRequest extends AsyncTask<Void, Void, String> {

    private static final String LOG_TAG = "AsyncHttpRequest";

    @Nullable private String usedPassword;
    @Nullable private String response;
    private int statusCode = -1;


    @Setter private CompositePacketToServer compositePacketToServer;
    @Setter protected RawSenderHttp rawSenderHttp;

    private final ReqsStorage reqsStorage;
    private final PacketToServerUtil packetToServerUtil;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    AsyncHttpRequest(
            @NonNull ReqsStorage reqsStorage,
            @NonNull PacketToServerUtil packetToServerUtil) {

        this.reqsStorage = reqsStorage;
        this.packetToServerUtil = packetToServerUtil;
    }


    // ASYNC TASK
    //==============================================================================================
    @Nullable
    @Override
    protected String doInBackground(Void... methodParams) {

        Map<String, String> params = new HashMap<>();

        // phone number
        // TODO 9: what if getPhoneNo() returns null ?? - solve it or ignore if this check is done prior to this
        params.put(PHONE_NUMBER_KEY, reqsStorage.getPhoneNo());

        // password, if we have one
        // TODO 9: : Sprawdzić czy obsłużono przypadek braku hasła tutaj. Jesli nie - obsłuzyć.
        String password = reqsStorage.getPassword();
        usedPassword = password;
        if (password != null)
            params.put(PASSWORD_KEY, password);

        // payload - packets we want to send to the server
        params.put(COMPOSITE_PACKET_KEY, packetToServerUtil.toSendableString(compositePacketToServer));

        // picture, if found it in a packet - but only one per one transmission
        BinaryDataWrapper data = null;
        for (PacketToServer packet : compositePacketToServer.getPackets()) {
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

    @Override
    protected void onPostExecute(String unused) {
        rawSenderHttp.handleAsyncHttpRequestResponse(
                response,
                statusCode,
                usedPassword,
                compositePacketToServer);
    }
}
