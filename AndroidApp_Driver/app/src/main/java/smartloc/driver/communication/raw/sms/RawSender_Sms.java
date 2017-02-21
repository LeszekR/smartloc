package smartloc.driver.communication.raw.sms;

import android.telephony.SmsManager;
import android.util.Log;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.PersistentData;
import smartloc.driver.communication.CompositePacket;
import smartloc.driver.communication.Packet;

import static smartloc.driver.communication.raw.RawSender.SERVER_PHONE;

public class RawSender_Sms {
    private static final String LOG_TAG = "RawSender_Sms";

    public void trySend(CompositePacket compositePacket) {
        Log.v(LOG_TAG, "Sending composite packet via sms: " + compositePacket.toSendableString());

        SmsManager smsManager = SmsManager.getDefault();
        smsManager.sendTextMessage(SERVER_PHONE, null, compositePacket.toSendableString(), null, null);

        // we assume that it always succedes, so we can remove these packets
        // from the packets to send
        PersistentData data = Main.getInstance().getPersistentData();
        Set<Packet> packetsToSend = data.getPacketsToSend();
        packetsToSend.removeAll(compositePacket.getPackets());
        data.setPacketsToSend(packetsToSend);
    }
}
