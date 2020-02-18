package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.requirements.AuthenticationChecker;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawSendMethod;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawSender;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSender_Http;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;


/**
 * Sends recorded messages and locations to the server.
 */
//==================================================================================================
@Singleton
public class Sender {

    private static final String LOG_TAG = "Sender";

    @NonNull
    private RawSender rawSender = new RawSender();
    private int msUntilTrySend;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public Sender() {}


    // PUBLIC
    //==============================================================================================
    public void update() {
        msUntilTrySend -= Config.UPDATE_INTERVAL_MS;
        if (msUntilTrySend <= 0) {
            trySendScheduledPackets();
            msUntilTrySend = Config.TRY_SEND_INTERVAL_MS;
        }
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Tries to send all packets recorded in SharedPreferences, which ar not yet being sent.
     * First will try to send them via locProviderNet, if that fails - via sms.
     */
    public void trySendScheduledPackets() {

        Set<Packet> packetsToSend = Main.getInstance().getStorageSend().getPacketsToSend();
        if (packetsToSend.isEmpty())
            return;

        // If password request is pending - there is no use trying to sent anything else -
        // only send the request.
        Packet passwordRequestPacket = AuthenticationChecker.passwordRequestPacketQueued();
        if (passwordRequestPacket != null) {
            Set<Packet> packets = new HashSet<Packet>();
            packets.add(passwordRequestPacket);
            SendPackets(packets, false);
        }

        // If password has been successfully received from server - try send everything else.
        if (Main.getInstance().getStorageReqs().getPassword() != null)
            SendPackets(packetsToSend, true);
    }


    // PRIVATE
    //==============================================================================================
    private void SendPackets(@NonNull Set<Packet> packetsToSend, boolean trySmsToo) {

        // ---HTTP---
        // Before sending via http check if the app has its authentication password - it is necessary
        // for the server to accept any http package other than request for the password itself.
        trySendScheduledPackets_network(packetsToSend);


        // ---SMS---
        // Sending via locProviderNet will have removed all successfully sent packets,
        // hence we need to get new packetsToSend and check if there are any left.
        // See : RawSender_Http.handleAsyncHttpRequestResponse()
        packetsToSend = Main.getInstance().getStorageSend().getPacketsToSend();
        if (packetsToSend.isEmpty())
            return;

        // check if any of the unsent packets have waited long enough to be sent via sms
        if (!isTimeForSms(packetsToSend) || !trySmsToo)
            return;

        trySendScheduledPackets_sms(packetsToSend);
    }

    //----------------------------------------------------------------------------------------------
    private void trySendScheduledPackets_network(@NonNull Set<Packet> packetsToSend) {

        if (!AppState.isNetworkConnected())
            return;

        RawSender_Http httpRawSender = rawSender.getHttpRawSender();


        // leave only those which are not being sent by the http sender right now
        List<Packet> allPacketsNotBeingSent = new ArrayList<>();
        for (Packet packet : packetsToSend)
            if (!httpRawSender.isBeingSent(packet))
                allPacketsNotBeingSent.add(packet);

        if (allPacketsNotBeingSent.isEmpty())
            return;

//        // TODO usunąć logi po testach
//        MyLog.d(LOG_TAG, "******************************");
//        DebugSettings.logAllPacketsInList(packetsToSend, true);
//        DebugSettings.logAllPacketsInList(allPacketsNotBeingSent, true);
//        MyLog.d(LOG_TAG, "******************************");

        List<CompositePacket> compositePackets = mergeIntoCompositePackets(allPacketsNotBeingSent);

        for (CompositePacket compositePacket : compositePackets)
            rawSender.trySend(compositePacket, RawSendMethod.NETWORK);
    }

    //----------------------------------------------------------------------------------------------
    private void trySendScheduledPackets_sms(@NonNull Set<Packet> packetsToSend) {

        if (!rawSender.getSmsRawSender().canSendSmsNow())
            return;

        List<Packet> packetsToSendAllowedForSms = new ArrayList<>();
        for (Packet packet : packetsToSend)
            if (packet.getPacketTypeToServer().getCanBeSentViaSms())
                packetsToSendAllowedForSms.add(packet);

        if (packetsToSendAllowedForSms.isEmpty())
            return;


        List<CompositePacket> compositePackets = mergeIntoCompositePackets(packetsToSendAllowedForSms);

        for (CompositePacket compositePacket : compositePackets)
            rawSender.trySend(compositePacket, RawSendMethod.SMS);
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Checks if there's at least 1 packet which can be sent via sms
     * and which we first tried to send a long enough time ago.
     *
     * @param packetsToSend
     * @return
     */
    private boolean isTimeForSms(Set<Packet> packetsToSend) {

        long timeNow = System.currentTimeMillis();

        for (Packet packet : packetsToSend) {
            if (packet.getPacketTypeToServer().getCanBeSentViaSms())
                if (timeNow - packet.getTimeWhenFirstScheduledToSend() >= Config.WAIT_BEFORE_TRY_SEND_VIA_SMS_MS)
                    return true;
        }
        return false;
    }

    //----------------------------------------------------------------------------------------------
    // note that normally we could just merge them into a single CompositePacket which would be trivial,
    // however some packets have to be sent individually like the authorization packet
    //
    @NonNull
    private List<CompositePacket> mergeIntoCompositePackets(List<Packet> packets) {

        List<CompositePacket> compositePackets = new ArrayList<>();
        List<Packet> locations = new ArrayList<>();
        List<Packet> remainingPackets = new ArrayList<>();

        for (Packet packet : packets) {

            // ... first, get all the packets which have to be sent individually
            if (packet.getPacketTypeToServer().getHasToBeSentIndividually())
                compositePackets.add(new CompositePacket(packet));

                // ... then, merge the rest into one single composite packet
            else
                remainingPackets.add(packet);
        }


        if (!remainingPackets.isEmpty())
            compositePackets.add(new CompositePacket(remainingPackets));

        return compositePackets;
    }

    //Getters
    //==============================================================================================
    @NonNull
    public RawSender getRawSender() {
        return rawSender;
    }
}
