package smartloc.driver.communication.raw;

import android.util.Log;

import smartloc.driver.Main;
import smartloc.driver.communication.CompositePacket;
import smartloc.driver.communication.raw.internet.RawSender_Http;
import smartloc.driver.communication.raw.sms.RawSender_Sms;

public class RawSender {
    //Data
    private RawSender_Http http = new RawSender_Http();
    private RawSender_Sms sms = new RawSender_Sms();

    //Constants
    private static final String LOG_TAG = "RawSender";
    public static final String SERVER_IP = "31.179.162.230";
    public static final String SERVER_PHONE = "123456789";
    public static final String PARAM_KEY_TO_HANDLE = "w";

    //Getters
    public RawSender_Http getHttpRawSender() {
        return http;
    }

    RawSender_Sms getSmsRawSender() {
        return sms;
    }

    public void handleMessageFromServer(String message) {
        Log.v(LOG_TAG, "Received message from server: " + message);

        CompositePacket compositePacket = new CompositePacket(message, true);
        Main.getInstance().getSender().received(compositePacket);
    }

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
}
