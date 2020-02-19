package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSenderSms;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.utils.debugTools.MyLog;


/**
 * Sends messages to SmartLoc server.
 */
//==================================================================================================
@Singleton
public class RawSender {

    private static final String LOG_TAG = "RawSender";

    private RawSenderHttp rawSenderHttp;
    private RawSenderSms rawSenderSms;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public RawSender(
            @NonNull RawSenderHttp rawSenderHttp,
            @NonNull RawSenderSms rawSenderSms) {

        this.rawSenderHttp = rawSenderHttp;
        this.rawSenderSms = rawSenderSms;
    }


    // PUBLIC
    //==============================================================================================
    /**
     * Sends messages to SmartLoc server.
     */
    public void trySend(@NonNull CompositePacket compositePacket, @NonNull ERawSendMethod method) {
//        MyLog.v(LOG_TAG, "Sending composite packet to server: " + compositePacket.toSendableString());
        MyLog.v(LOG_TAG, "Sending composite packet to server");

        switch (method) {
            case NETWORK:
                rawSenderHttp.trySend(compositePacket);
                break;

            case SMS:
                rawSenderSms.trySend(compositePacket);
                break;

            default:
                throw new RuntimeException("Unhandled ERawSendMethod: " + method);
        }
    }


    //Getters
    //==============================================================================================
    @NonNull
    public RawSenderHttp getHttpRawSender() {
        return rawSenderHttp;
    }
    @NonNull
    public RawSenderSms getSmsRawSender() {
        return rawSenderSms;
    }
}
