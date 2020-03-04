package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckPhone.utils.debugTools.DebugSettings;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class RawReceiverSms extends BroadcastReceiver {

    private static final String LOG_TAG = "RawReceiver_SMS";

    private static final String SMS_RECEIVED = "android.provider.Telephony.SMS_RECEIVED";

    private Config config;
    private RawReceiver rawReceiver;
    private DebugSettings debugSettings;


//    // CONSTRUCTOR
//    // =============================================================================================
//    // TODO - THIS CONSTRUCTOR WILL NOT WORK! It is manifest-declared - DI will not work there - fix it!
//    @Inject
//    public RawReceiverSms(
//            @NonNull Config config,
//            @NonNull RawReceiver rawReceiver,
//            @NonNull DebugSettings debugSettings) {
//
//        this.config = config;
//        this.rawReceiver = rawReceiver;
//        this.debugSettings = debugSettings;
//
//    }


    // BROADCAST RECEIVER
    //==============================================================================================
    @Override
    public void onReceive(Context context, @NonNull Intent intent) {

        this.rawReceiver = ((Main) context).appGraph.rawReceiver();
        this.debugSettings = ((Main) context).appGraph.debugSettings();

        if (!debugSettings.USE_SMS)
            return;

        String action = intent.getAction();
        if (action == null)
            return;

        if (!intent.getAction().equals(SMS_RECEIVED))
            return;

        Bundle bundle = intent.getExtras();
        if (bundle == null)
            return;

        receiveSms(bundle);
    }

    // ---------------------------------------------------------------------------------------------
    private void receiveSms(Bundle bundle) {
        // Get message objects.
        Object[] pdus = (Object[]) bundle.get("pdus");

        if (pdus == null || pdus.length == 0)
            return;

        SmsMessage sms = SmsMessage.createFromPdu((byte[]) pdus[0]);
        if (!config.SERVER_PHONE.equals(sms.getOriginatingAddress()))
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
