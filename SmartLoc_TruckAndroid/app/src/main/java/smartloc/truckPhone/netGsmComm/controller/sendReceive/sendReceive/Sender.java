package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.exceptions.EProdException;
import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.ERawSendMethod;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawSender;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSenderSms;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacketFactory;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;


/**
 * Sends recorded messages and locations to the server.
 */
//==================================================================================================
@Singleton
public class Sender implements ILoopTaskSuccessChecker {

    private static final String TAG = "Sender";

    private Config config;
    private AppState appState;
    private RawSender rawSender;
    private RawSenderHttp rawSenderHttp;
    private RawSenderSms rawSenderSms;
    private SendStorage sendStorage;
    private ReqsStorage reqsStorage;
    private CompositePacketFactory compositePacketFactory;
//    private AuthenticationChecker authenticationChecker;

    private int msUntilTrySend;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public Sender(
            @NonNull Config config,
            @NonNull AppState appState,
            @NonNull RawSender rawSender,
            @NonNull RawSenderHttp rawSenderHttp,
            @NonNull RawSenderSms rawSenderSms,
            @NonNull SendStorage sendStorage,
            @NonNull ReqsStorage reqsStorage,
            @NonNull CompositePacketFactory compositePacketFactory) {
//            @NonNull AuthenticationChecker authenticationChecker) {

        this.config = config;
        this.appState = appState;
        this.rawSender = rawSender;
        this.rawSenderHttp = rawSenderHttp;
        this.rawSenderSms = rawSenderSms;
        this.sendStorage = sendStorage;
        this.reqsStorage = reqsStorage;
        this.compositePacketFactory = compositePacketFactory;
//        this.authenticationChecker = authenticationChecker;
    }

    
    // ILocTaskSuccessDependent
    // ============================================================================================
    @Override
    public boolean shouldRun(Enum id) {
        // TODO return true if SEND_OLC_PACKETS was successfull - all old packets have been sent
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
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

    //----------------------------------------------------------------------------------------------
    /**
     * Tries to send all packets recorded in SharedPreferences, which ar not yet being sent.
     * First will try to send them via locProviderNet, if that fails - via sms.
     */
    public void trySendScheduledPackets() {

        Set<Packet> packetsToSend = sendStorage.getPacketsToSend();
        if (packetsToSend.isEmpty())
            return;

        // If password request is pending - there is no use trying to sent anything else -
        // only send the request.
        Packet passwordRequestPacket = appState.passwordRequestPacketQueued();
        if (passwordRequestPacket != null) {
            Set<Packet> packets = new HashSet<Packet>();
            packets.add(passwordRequestPacket);
            sendPackets(packets, false);
        }

        // If password has been successfully received from server - try send everything else.
        if (reqsStorage.getPassword() != null)
            sendPackets(packetsToSend, true);
    }


    // PRIVATE
    //==============================================================================================
    private void sendPackets(@NonNull Set<Packet> packetsToSend, boolean trySmsToo) {

        // ---HTTP---
        // Before sending via http check if the app has its authentication password - it is necessary
        // for the server to accept any http package other than request for the password itself.
        trySendScheduledPackets_network(packetsToSend);


        // ---SMS---
        // Sending via locProviderNet will have removed all successfully sent packets,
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

    //----------------------------------------------------------------------------------------------
    private void trySendScheduledPackets_network(@NonNull Set<Packet> packetsToSend) {

        if (!appState.isNetworkConnected())
            return;

        // leave only those which are not being sent by the http schedulerMailbox right now
        List<Packet> allPacketsNotBeingSent = new ArrayList<>();
        for (Packet packet : packetsToSend)
            if (!rawSenderHttp.isBeingSent(packet))
                allPacketsNotBeingSent.add(packet);

        if (allPacketsNotBeingSent.isEmpty())
            return;

//        // TODO usunąć logi po testach
//        MyLog.d(TAG, "******************************");
//        DebugSettings.logAllPacketsInList(packetsToSend, true);
//        DebugSettings.logAllPacketsInList(allPacketsNotBeingSent, true);
//        MyLog.d(TAG, "******************************");

        List<CompositePacket> compositePackets = mergeIntoCompositePackets(allPacketsNotBeingSent);

        for (CompositePacket compositePacket : compositePackets)
            rawSender.trySend(compositePacket, ERawSendMethod.NETWORK);
    }

    //----------------------------------------------------------------------------------------------
    private void trySendScheduledPackets_sms(@NonNull Set<Packet> packetsToSend) {

        if (!rawSenderSms.canSendSmsNow())
            return;

        List<Packet> packetsToSendAllowedForSms = new ArrayList<>();
        for (Packet packet : packetsToSend)
            if (packet.getEPacketToServer().isCanBeSentViaSms())
                packetsToSendAllowedForSms.add(packet);

        if (packetsToSendAllowedForSms.isEmpty())
            return;


        List<CompositePacket> compositePackets = mergeIntoCompositePackets(packetsToSendAllowedForSms);

        for (CompositePacket compositePacket : compositePackets)
            rawSender.trySend(compositePacket, ERawSendMethod.SMS);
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
            if (packet.getEPacketToServer().isCanBeSentViaSms())
                if (timeNow - packet.getTimestampWhenFirstScheduled() >= config.WAIT_BEFORE_TRY_SEND_VIA_SMS_MS)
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
//        List<Packet> locations = new ArrayList<>();
        List<Packet> remainingPackets = new ArrayList<>();

        for (Packet packet : packets) {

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

    //Getters
    //==============================================================================================
    @NonNull
    public RawSender getRawSender() {
        return rawSender;
    }
}
