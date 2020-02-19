package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckPhone.utils.debugTools.DebugSettings;
import smartloc.truckPhone.utils.debugTools.MyLog;

//import static smartloc.truckPhone.netGsmComm.controller.sendReceive.raw.RawSender.SERVER_PHONE;


//==================================================================================================
public class RawReceiverSms extends BroadcastReceiver {

    private static final String LOG_TAG = "RawReceiver_SMS";

    private static final String SMS_RECEIVED = "android.provider.Telephony.SMS_RECEIVED";
    
    private RawReceiver rawReceiver;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public RawReceiverSms(@NonNull RawReceiver rawReceiver) {
        this.rawReceiver = rawReceiver;
    }
    
    
    // BROADCAST RECEIVER
    //==============================================================================================
    @Override
    public void onReceive(Context context, @NonNull Intent intent) {

        if( !DebugSettings.USE_SMS )
            return;

        if (intent.getAction().equals(SMS_RECEIVED)) {
            Bundle bundle = intent.getExtras();

            if (bundle != null) {

                // Get message objects.
                Object[] pdus = (Object[]) bundle.get("pdus");

                if (pdus == null || pdus.length == 0 )
                    return;

                SmsMessage sms = SmsMessage.createFromPdu((byte[]) pdus[0]);
                if( !Config.SERVER_PHONE.equals(sms.getOriginatingAddress()) )
                    return;

                abortBroadcast(); // Do not show message to user.

                // Merge multiple messages.
                StringBuilder message = new StringBuilder();
                for (Object pdu : pdus) {
                    message.append(SmsMessage.createFromPdu((byte[]) pdu).getMessageBody());
                }

                MyLog.v(LOG_TAG, "Received packet via sms: " + message.toString());

                rawReceiver.received(message.toString());
            }
        }
    }
}
