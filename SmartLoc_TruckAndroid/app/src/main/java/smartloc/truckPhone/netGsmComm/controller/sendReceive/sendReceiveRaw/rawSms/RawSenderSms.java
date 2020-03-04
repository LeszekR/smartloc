package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms;

import android.telephony.SmsManager;
import android.telephony.TelephonyManager;

import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.DebugSettings;
import smartloc.truckPhone.utils.debugTools.MyLog;

//import static smartloc.truckPhone.netGsmComm.controller.sendReceive.raw.RawSender.SERVER_PHONE;


//==================================================================================================
@Singleton
public class RawSenderSms {

    private static final String LOG_TAG = "RawSender_SMS";

    private Config config;
    private SendStorage sendStorage;
    private TelephonyManager telephonyManager;
    private PacketUtil packetUtil;
    private Util util;
    private DebugSettings debugSettings;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public RawSenderSms(
            @NonNull Config config,
            @NonNull SendStorage sendStorage,
            @NonNull TelephonyManager telephonyManager,
            @NonNull PacketUtil packetUtil,
            @NonNull Util util,
            @NonNull DebugSettings debugSettings) {

        this.config = config;
        this.sendStorage = sendStorage;
        this.telephonyManager = telephonyManager;
        this.packetUtil = packetUtil;
        this.util = util;
        this.debugSettings = debugSettings;
    }


    // PUBLIC
    // =============================================================================================
    public void trySend(@NonNull CompositePacket compositePacket) {
//        MyLog.v(LOG_TAG, "Sending composite packet via sms: " + compositePacket.toSendableString());
        MyLog.v(LOG_TAG, "Sending composite packet via sms: ");

        if (!debugSettings.USE_SMS) {
            MyLog.v(LOG_TAG, "Not sending because sms functionality disabled via debug settings.");
            return;
        }

        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(
                    config.SERVER_PHONE,
                    null,
                    packetUtil.toSendableString(compositePacket),
                    null,
                    null);

            // we assume that it always succeeds if there was no exception,
            // so we can remove these packets from the packets to send
            Set<Packet> packetsToSend = sendStorage.getPacketsToSend();
            packetsToSend.removeAll(compositePacket.getPackets());
            sendStorage.setPacketsToSend(packetsToSend);

        } catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not send sms: " + util.exceptionToString(e));
        }
    }

    //----------------------------------------------------------------------------------------------
    public boolean canSendSmsNow() {

        if (!debugSettings.USE_SMS)
            return false;

        // can't send sms at all
        if (telephonyManager.getPhoneType() == TelephonyManager.PHONE_TYPE_NONE)
            return false;

        int simState = telephonyManager.getSimState();

        // sim not ready
        return simState == TelephonyManager.SIM_STATE_READY;
    }
}
