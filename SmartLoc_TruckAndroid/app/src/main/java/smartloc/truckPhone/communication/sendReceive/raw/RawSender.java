package smartloc.truckPhone.communication.sendReceive.raw;

import android.support.annotation.NonNull;

import smartloc.truckPhone.communication.packet.CompositePacket;
import smartloc.truckPhone.communication.sendReceive.rawNetwork.RawSender_Http;
import smartloc.truckPhone.utils.MyLog;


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
    private smartloc.truckPhone.communication.sendReceive.rawSms.RawSender_Sms sms = new smartloc.truckPhone.communication.sendReceive.rawSms.RawSender_Sms();

    //Constants
    //public static final String SERVER_IP_WEB = "31.179.162.230";
    //public static final String SERVER_IP_WEB = "192.168.2.254";
    //public static final String SERVER_PHONE = "123456789";
    //public static final String COMPOSITE_PACKET_KEY = "w";
    //public static final String PASSWORD_KEY = "p";
    //public static final String PHONE_NUMBER_KEY = "t";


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
    public smartloc.truckPhone.communication.sendReceive.rawSms.RawSender_Sms getSmsRawSender() {
        return sms;
    }
}
