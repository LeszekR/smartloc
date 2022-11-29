package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import lombok.Getter;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.ERawSendMethod;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawSender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSenderSms;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.CompositePacketFactory;
import smartloc.truckphone.netGsmComm.model.packet.CompositePacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;


/**
 * Sends recorded messages and locations to the server.
 */
@Singleton
public class Sender implements ILoopTaskSuccessChecker {

    private static final String TAG = "Sender";

    private final Config config;
    private final AppState appState;
    private final UtilsTime utilsTime;
    @Getter private final RawSender rawSender;
    private final RawSenderHttp rawSenderHttp;
    private final RawSenderSms rawSenderSms;
    private final SendStorage sendStorage;
    private final ReqsStorage reqsStorage;
    private final CompositePacketFactory compositePacketFactory;

    private int msUntilTrySend;

    // TODO 0: presentation - finish, test Sender

    @Inject
    public Sender(
            @NonNull Config config,
            @NonNull AppState appState,
            @NonNull UtilsTime utilsTime,
            @NonNull RawSender rawSender,
            @NonNull RawSenderHttp rawSenderHttp,
            @NonNull RawSenderSms rawSenderSms,
            @NonNull SendStorage sendStorage,
            @NonNull ReqsStorage reqsStorage,
            @NonNull CompositePacketFactory compositePacketFactory) {

        this.config = config;
        this.appState = appState;
        this.utilsTime = utilsTime;
        this.rawSender = rawSender;
        this.rawSenderHttp = rawSenderHttp;
        this.rawSenderSms = rawSenderSms;
        this.sendStorage = sendStorage;
        this.reqsStorage = reqsStorage;
        this.compositePacketFactory = compositePacketFactory;
//        this.authenticationChecker = authenticationChecker;
    }


    // ILocTaskSuccessDependent
    // =============================================================================================
    @Override
    public boolean hasSuccess(IELoopTask id) {
        // TODO 9: return true if SEND_OLD_PACKETS was successful - all old packets have been sent
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
        // TODO 9: remove temp stub!
        return false;
    }


    // PUBLIC
    //==============================================================================================
    public void update() {
        msUntilTrySend -= config.UPDATE_INTERVAL_MS;
        if (msUntilTrySend <= 0) {
            trySendScheduledPackets();
            msUntilTrySend = config.TRY_SEND_INTERVAL_MS;
        }
    }

    /**
     * Tries to send all packets recorded in SharedPreferences, which ar not yet being sent.
     * First will try to send them via locReceiverNet, if that fails - via sms.
     */
    public void trySendScheduledPackets() {

        // TODO 9: move sending Packets with Positions to other thread ?

        // TODO 2:
        //  1. Sender - nie usuwać ze Storage wysłanych packets, tylko oflagować do czasu
        //     potwierdzenia, że poszły - dopóki sa oflagowane wyłączyć z kolejnych transmisji; jeśli
        //     sukces - usunąć, jesli nie udało się - usunąć flagę (na wypadek np zamknięcia aplikacji
        //     po którym wraca http response failure i trafia w próżnię bo aplikacja nie działa -> teraz
        //     takie packets zostają zgubione)
        //  2. Sender - wysyłać pilne packets co 5 s

        Set<PacketToServer> packetsToSend = sendStorage.getPacketsToSend();
        if (packetsToSend.isEmpty())
            return;

        // If password request is pending - there is no use trying to sent anything else -
        // only send the request.
        PacketToServer passwordRequestPacket = sendStorage.getPasswordRequestPacket();
        if (passwordRequestPacket != null) {
            Set<PacketToServer> packets = new HashSet<>();
            packets.add(passwordRequestPacket);
            sendPackets(packets, false);
        }

        // If password has been successfully received from server - try send everything else.
        if (reqsStorage.getPassword() != null)
            sendPackets(packetsToSend, true);
    }


    // PRIVATE
    //==============================================================================================
    private void sendPackets(@NonNull Set<PacketToServer> packetsToSend, boolean trySmsToo) {

        // ---HTTP---
        // Before sending via http check if the app has its authentication password - it is necessary
        // for the server to accept any http package other than request for the password itself.
        trySendScheduledPackets_network(packetsToSend);


        // ---SMS---
        // Sending via locReceiverNet will have removed all successfully sent packets,
        // hence we need to get new packetsToSend and check if there are any left.
        // See : RawSenderHttp.handleAsyncHttpRequestResponse()
        packetsToSend = sendStorage.getPacketsToSend();
        if (packetsToSend.isEmpty())
            return;

        // check if any of the unsent packets have waited long enough to be sent via sms
        if (!isTimeForSms(packetsToSend) || !trySmsToo)
            return;

        trySendScheduledPackets_sms(packetsToSend);
    }

    private void trySendScheduledPackets_network(@NonNull Set<PacketToServer> packetsToSend) {

        if (!appState.isNetworkConnected())
            return;

        // leave only those which are not being sent by the http schedulerMailbox right now
        List<PacketToServer> allPacketsNotBeingSent = new ArrayList<>();
        for (PacketToServer packet : packetsToSend)
            if (!rawSenderHttp.isBeingSent(packet))
                allPacketsNotBeingSent.add(packet);

        if (allPacketsNotBeingSent.isEmpty())
            return;

//        // TODO 9: usunąć logi po testach
//        MyLog.d(TAG, "******************************");
//        DebugSettings.logAllPacketsInList(packetsToSend, true);
//        DebugSettings.logAllPacketsInList(allPacketsNotBeingSent, true);
//        MyLog.d(TAG, "******************************");

        List<CompositePacketToServer> compositePackets = mergeIntoCompositePackets(allPacketsNotBeingSent);

        for (CompositePacketToServer compositePacket : compositePackets)
            rawSender.trySend(compositePacket, ERawSendMethod.NETWORK);
    }

    private void trySendScheduledPackets_sms(@NonNull Set<PacketToServer> packetsToSend) {

        if (!rawSenderSms.canSendSmsNow())
            return;

        List<PacketToServer> packetsToSendAllowedForSms = new ArrayList<>();
        for (PacketToServer packet : packetsToSend)
            if (packet.getEPacketToServer().isCanBeSentViaSms())
                packetsToSendAllowedForSms.add(packet);

        if (packetsToSendAllowedForSms.isEmpty())
            return;


        List<CompositePacketToServer> compositePackets = mergeIntoCompositePackets(packetsToSendAllowedForSms);

        for (CompositePacketToServer compositePacket : compositePackets)
            rawSender.trySend(compositePacket, ERawSendMethod.SMS);
    }

    /**
     * Checks if there's at least 1 packet which can be sent via sms
     * and which we first tried to send a long enough time ago.
     *
     * @param packetsToSend
     * @return
     */
    private boolean isTimeForSms(Set<PacketToServer> packetsToSend) {

        long timeNow = utilsTime.nowMillis();

        for (PacketToServer packet : packetsToSend) {
            if (packet.getEPacketToServer().isCanBeSentViaSms())
                if (timeNow - packet.getTimestampWhenFirstScheduled() >= config.WAIT_BEFORE_TRY_SEND_VIA_SMS_MS)
                    return true;
        }
        return false;
    }

    // note that normally we could just merge them into a single CompositePacket which would be trivial,
    // however some packets have to be sent individually like the authorization packet
    //
    @NonNull
    private List<CompositePacketToServer> mergeIntoCompositePackets(List<PacketToServer> packets) {

        List<CompositePacketToServer> compositePackets = new ArrayList<>();
//        List<Packet> locations = new ArrayList<>();
        List<PacketToServer> remainingPackets = new ArrayList<>();

        for (PacketToServer packet : packets) {

            // ... first, get all the packets which have to be sent individually
            if (packet.getEPacketToServer().isHasToBeSentIndividually())
                compositePackets.add(compositePacketFactory.get(packet));

                // ... then, merge the rest into one single composite packet
            else
                remainingPackets.add(packet);
        }


        if (!remainingPackets.isEmpty())
            compositePackets.add(compositePacketFactory.get(remainingPackets));

        return compositePackets;
    }
}
