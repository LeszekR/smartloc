package smartloc.driver.communication.raw;

import android.util.Log;

import smartloc.driver.Main;
import smartloc.driver.communication.CompositePacket;

public class RawSender {
    //Data
    private RawSender_Http http = new RawSender_Http();
    private RawSender_Sms sms = new RawSender_Sms();

    //Constants
    private static final String LOG_TAG = "RawSender";
    static final String SERVER_IP = "31.179.162.230";
    static final String PARAM_KEY_TO_HANDLE = "w";

    //Getters
    RawSender_Http getHttpRawSender() {
        return http;
    }

    RawSender_Sms getSmsRawSender() {
        return sms;
    }

    void handleMessageFromServer(String message) {
        Log.v(LOG_TAG, "Received message from server: " + message);

        CompositePacket compositePacket = new CompositePacket(message, true);
        Main.getInstance().getSender().receivedCompositePacket(compositePacket);
    }

    public void trySendCompositePacket(CompositePacket compositePacket) {
        Log.v(LOG_TAG, "Sending composite packet to server: " + compositePacket.toSendableString());

        http.trySendCompositePacket(compositePacket);
    }
}
