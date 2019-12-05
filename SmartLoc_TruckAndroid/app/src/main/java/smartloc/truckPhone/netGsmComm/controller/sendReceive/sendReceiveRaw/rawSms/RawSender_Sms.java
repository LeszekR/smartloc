package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms;

import android.content.Context;
import android.support.annotation.NonNull;
import android.telephony.SmsManager;
import android.telephony.TelephonyManager;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.model.StorageSend;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.DebugSettings;
import smartloc.truckPhone.utils.debugTools.MyLog;

import java.util.Set;

//import static smartloc.truckPhone.netGsmComm.controller.sendReceive.raw.RawSender.SERVER_PHONE;


//==================================================================================================
public class RawSender_Sms {

    private static final String LOG_TAG = "RawSender_SMS";

    //----------------------------------------------------------------------------------------------
    public void trySend(@NonNull CompositePacket compositePacket) {
//        MyLog.v(LOG_TAG, "Sending composite packet via sms: " + compositePacket.toSendableString());
        MyLog.v(LOG_TAG, "Sending composite packet via sms: ");

        if( !DebugSettings.USE_SMS ) {
            MyLog.v(LOG_TAG, "Not sending because sms functionality disabled via debug settings.");
            return;
        }

        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(Config.SERVER_PHONE, null, compositePacket.toSendableString(), null, null);

            // we assume that it always succeeds if there was no exception,
            // so we can remove these packets from the packets to send
            StorageSend storageSend = Main.getInstance().getStorageSend();
            Set<Packet> packetsToSend = storageSend.getPacketsToSend();
            packetsToSend.removeAll(compositePacket.getPackets());
            storageSend.setPacketsToSend(packetsToSend);
        }
        catch(Exception e) {
            MyLog.e(LOG_TAG, "Could not send sms: " + Util.exceptionToString(e));
        }
    }

    //----------------------------------------------------------------------------------------------
    public boolean canSendSmsNow() {

        if( !DebugSettings.USE_SMS )
            return false;

        TelephonyManager manager = (TelephonyManager)Main.getInstance().getSystemService(Context.TELEPHONY_SERVICE);

        // can't send sms at all
        if ( manager.getPhoneType() == TelephonyManager.PHONE_TYPE_NONE )
            return false;

        int simState = manager.getSimState();

        // sim not ready
        return simState == TelephonyManager.SIM_STATE_READY;
    }
}
