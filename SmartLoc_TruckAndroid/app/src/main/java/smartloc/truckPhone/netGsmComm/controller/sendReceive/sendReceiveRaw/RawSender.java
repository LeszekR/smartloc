package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw;

import android.support.annotation.NonNull;

import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSender_Http;
import smartloc.truckPhone.utils.debugTools.MyLog;


/**
 * Sends messages to SmartLoc server.
 */
//==================================================================================================
public class RawSender {

    private static final String LOG_TAG = "RawSender";

    //Data
    @NonNull
    private RawSender_Http http = new RawSender_Http();
    @NonNull
    private smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSender_Sms sms = new smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSender_Sms();


    // PUBLIC
    //==============================================================================================
    /**
     * Sends messages to SmartLoc server.
     */
    public void trySend(@NonNull CompositePacket compositePacket, @NonNull RawSendMethod method) {
//        MyLog.v(LOG_TAG, "Sending composite packet to server: " + compositePacket.toSendableString());
        MyLog.v(LOG_TAG, "Sending composite packet to server");

        switch (method) {
            case NETWORK:
                http.trySend(compositePacket);
                break;

            case SMS:
                sms.trySend(compositePacket);
                break;

            default:
                throw new RuntimeException("Unhandled RawSendMethod: " + method);
        }
    }


    //Getters
    //==============================================================================================
    @NonNull
    public RawSender_Http getHttpRawSender() {
        return http;
    }
    @NonNull
    public smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSender_Sms getSmsRawSender() {
        return sms;
    }
}
