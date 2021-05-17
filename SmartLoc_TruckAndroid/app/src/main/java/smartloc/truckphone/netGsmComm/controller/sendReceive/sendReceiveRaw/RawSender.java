package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSenderSms;
import smartloc.truckphone.netGsmComm.model.packet.CompositePacketToServer;
import smartloc.truckphone.utils.debugTools.MyLog;


/**
 * Sends messages to SmartLoc server.
 */
@Singleton
public class RawSender {

    private static final String LOG_TAG = "RawSender";

    private final RawSenderHttp rawSenderHttp;
    private final RawSenderSms rawSenderSms;


    // CONSTRUCTOR
    // ==============================================================================================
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
    public void trySend(@NonNull CompositePacketToServer compositePacketToServer, @NonNull ERawSendMethod method) {
//        MyLog.v(LOG_TAG, "Sending composite packet to server: " + compositePacketToServer.toSendableString());
        MyLog.v(LOG_TAG, "Sending composite packet to server");

        switch (method) {
            case NETWORK:
                rawSenderHttp.trySend(compositePacketToServer);
                break;

            case SMS:
                rawSenderSms.trySend(compositePacketToServer);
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
