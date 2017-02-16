package smartloc.driver.communication.raw;

import android.util.Log;

import smartloc.driver.Main;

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

    void handleRawDataFromServer(String data) {
        Log.v(LOG_TAG, "Received data from server: " + data);

        Main.getInstance().getSender().receivedCompositePacket(data);
    }

    public void trySendData(String data) {
        Log.v(LOG_TAG, "Sending data to server: " + data);

        http.sendHttpRequest(data);
    }
}
