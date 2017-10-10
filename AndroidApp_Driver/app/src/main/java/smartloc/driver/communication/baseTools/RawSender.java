package smartloc.driver.communication.baseTools;

import android.util.Log;

import smartloc.driver.communication.packet.CompositePacket;
import smartloc.driver.communication.rawSendReceive.network.RawSender_Http;


/**
 * Sends messages to SmartLoc server.
 */
//==================================================================================================
public class RawSender {

    //Data
    private RawSender_Http http = new RawSender_Http();
    private smartloc.driver.communication.rawSendReceive.sms.RawSender_Sms sms = new smartloc.driver.communication.rawSendReceive.sms.RawSender_Sms();

    //Constants
    private static final String LOG_TAG = "RawSender";
//    public static final String SERVER_IP = "31.179.162.230";
    public static final String SERVER_IP = "192.168.2.254";
    public static final String SERVER_PHONE = "123456789";
    public static final String COMPOSITE_PACKET_KEY = "w";
    public static final String PASSWORD_KEY = "p";
    public static final String PHONE_NUMBER_KEY = "t";


    // PUBLIC
    //==============================================================================================
    /**
     * Sends messages to SmartLoc server.
     */
    public void trySend(CompositePacket compositePacket, RawSendMethod method) {
        Log.v(LOG_TAG, "Sending composite packet to server: " + compositePacket.toSendableString());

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
    public RawSender_Http getHttpRawSender() {
        return http;
    }
    public smartloc.driver.communication.rawSendReceive.sms.RawSender_Sms getSmsRawSender() {
        return sms;
    }
}
