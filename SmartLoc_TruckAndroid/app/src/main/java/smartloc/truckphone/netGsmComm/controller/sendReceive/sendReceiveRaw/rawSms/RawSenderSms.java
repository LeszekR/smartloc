package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms;

import android.telephony.SmsManager;
import android.telephony.TelephonyManager;

import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.CompositePacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerUtil;
import smartloc.truckphone.utils.debugTools.DebugSettings;
import smartloc.truckphone.utils.debugTools.MyLog;

//import static smartloc.truckphone.netGsmComm.controller.sendReceive.raw.RawSender.SERVER_PHONE;


@Singleton
public class RawSenderSms {

    private static final String LOG_TAG = "RawSender_SMS";

    private final Config config;
    private final SendStorage sendStorage;
    private final TelephonyManager telephonyManager;
    private final PacketToServerUtil packetToServerUtil;
    private final Util util;
    private final DebugSettings debugSettings;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public RawSenderSms(
            @NonNull Config config,
            @NonNull SendStorage sendStorage,
            @NonNull TelephonyManager telephonyManager,
            @NonNull PacketToServerUtil packetToServerUtil,
            @NonNull Util util,
            @NonNull DebugSettings debugSettings) {

        this.config = config;
        this.sendStorage = sendStorage;
        this.telephonyManager = telephonyManager;
        this.packetToServerUtil = packetToServerUtil;
        this.util = util;
        this.debugSettings = debugSettings;
    }


    // PUBLIC
    // ==============================================================================================
    public void trySend(@NonNull CompositePacketToServer compositePacket) {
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
                    packetToServerUtil.toSendableString(compositePacket),
                    null,
                    null);

            // we assume that it always succeeds if there was no exception,
            // so we can remove these packets from the packets to send
            Set<PacketToServer> packetsToSend = sendStorage.getPacketsToSend();
            packetsToSend.removeAll(compositePacket.getPackets());
            sendStorage.setPacketsToSend(packetsToSend);

        } catch (Exception e) {
            MyLog.e(LOG_TAG, "Could not send sms: " + util.exceptionToString(e));
        }
    }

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
