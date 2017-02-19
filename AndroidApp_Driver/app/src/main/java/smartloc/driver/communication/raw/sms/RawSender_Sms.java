package smartloc.driver.communication.raw.sms;

import android.telephony.SmsManager;
import android.util.Log;

import smartloc.driver.communication.CompositePacket;

import static smartloc.driver.communication.raw.RawSender.SERVER_PHONE;

public class RawSender_Sms {
    private static final String LOG_TAG = "RawSender_Sms";

    private void send(CompositePacket compositePacket) {
        SmsManager smsManager = SmsManager.getDefault();
        smsManager.sendTextMessage(SERVER_PHONE, null, compositePacket.toSendableString(), null, null);
    }

    public void trySend(CompositePacket compositePacket) {
        Log.v(LOG_TAG, "Sending composite packet via sms: " + compositePacket.toSendableString());
        send(compositePacket);
    }
}
