package smartloc.driver.communication.baseTools;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.main.Main;
import smartloc.driver.utils.MyLog;
import smartloc.driver.utils.Util;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.communication.packet.CompositePacket;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.rawSendReceive.network.RawSender_Http;


/**
 * Records every new location and message in PersistentData, to be retrieved later and
 * sent to the SmartLoc server.
 * <p>
 * Sends recorded messages and locations to the SmartLoc server.
 */
//==================================================================================================
public class Sender {

    //Constants
    private static final String LOG_TAG = "Sender";
    private static final int MS_BETWEEN_TRY_SEND = 1000 * 5;
    private static final long MS_UNTIL_TRY_TO_SEND_VIA_SMS = 1000L * 60L * 60L * 24L * 3L; // 3 days

    //Data
    private int msUntilTrySend;


    // PUBLIC
    //==============================================================================================
    void update() {
        msUntilTrySend -= Main.UPDATE_DELTA_MS;

        if (msUntilTrySend <= 0)
            trySendScheduledPackets();
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Records every new location and message in PersistentData, to be retrieved later and
     * sent to the SmartLoc server.
     * <p>
     * Sends recorded messages and locations to the SmartLoc server.
     *
     * @param compositePacket      - {@link CompositePacket} to be sent
     * @param tryToSendImmediately if true - Sender will try to send immediately
     */
    void schedule(CompositePacket compositePacket, boolean tryToSendImmediately) {

        // we need to split them anyway, because we may want to send all other scheduled
        // packets in one composite packet
        for (Packet packet : compositePacket.getPackets())
            schedule(packet, false);

        if (tryToSendImmediately)
            trySendScheduledPackets();
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Records every new location and message in PersistentData, to be retrieved later and
     * sent to the SmartLoc server.
     * <p>
     * Sends recorded messages and locations to the SmartLoc server.
     *
     * @param packet               - {@link Packet} to be sent
     * @param tryToSendImmediately if true - Sender will try to send immediately
     */
    void schedule(Packet packet, boolean tryToSendImmediately) {

        Main main = Main.getInstance();

        if (main.getScheduler().getRawSender().getHttpRawSender().packetsBeingSent.contains(packet)) {
            MyLog.e(LOG_TAG, "Tried to schedule a packet which is already being sent.");
            return;
        }

        PersistentData data = main.getPersistentData();
        Set<Packet> packetsToSend = data.getPacketsToSend();

        if (packetsToSend.contains(packet)) {
            MyLog.e(LOG_TAG, "Tried to schedule the same packet twice.");
            return;
        }

        packet.setTimestampWhenFirstScheduledToSend(System.currentTimeMillis());

        // if couldn't merge with any existing packet, add as a new one
        if (!tryMergeWithExistingPacket(packet)) {
            packetsToSend.add(packet);
            data.setPacketsToSend(packetsToSend);
        }

        if (tryToSendImmediately)
            trySendScheduledPackets();
    }

    //----------------------------------------------------------------------------------------------
    /** Tries to send all packets recorded in SharedPreferences, which ar not yet being sent.
     * First will try to send them via network, if that fails - via sms.
     */
    public void trySendScheduledPackets() {
        msUntilTrySend = MS_BETWEEN_TRY_SEND;

        trySendScheduledPackets_network();
        trySendScheduledPackets_sms();
    }

    // PRIVATE
    //==============================================================================================
    private void trySendScheduledPackets_network() {
        if (!Util.isNetworkConnected())
            return;

        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        // if there are any packets...
        if (!packetsToSend.isEmpty()) {
            RawSender rawSender = Main.getInstance().getScheduler().getRawSender();
            RawSender_Http httpRawSender = rawSender.getHttpRawSender();

            // leave only those which are not being sent by the http sender right now
            List<Packet> packetsWaitingForSending = new ArrayList<>();
            for (Packet packet : packetsToSend) {
                if (!httpRawSender.isBeingSent(packet))
                    packetsWaitingForSending.add(packet);
            }

            // try send if there are any
            if (!packetsWaitingForSending.isEmpty()) {
                List<CompositePacket> compositePackets = mergeIntoCompositePackets(packetsWaitingForSending);

                for (CompositePacket compositePacket : compositePackets) {
                    rawSender.trySend(compositePacket, RawSendMethod.NETWORK);
                }
            }
        }
    }

    //----------------------------------------------------------------------------------------------
    private void trySendScheduledPackets_sms() {
        RawSender rawSender = Main.getInstance().getScheduler().getRawSender();

        if (!rawSender.getSmsRawSender().canSendSmsNow())
            return;

        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        // if there are any packets...
        if (!packetsToSend.isEmpty()) {
            // let's see if there's at least 1 packet which can be sent via sms
            // and which we first tried to send a long time ago
            boolean anyLongTimeAgo = false;
            for (Packet packet : packetsToSend) {
                if (packet.getPacketTypeToServer().getCanBeSentViaSms()
                        && System.currentTimeMillis() - packet.getTimestampWhenFirstScheduledToSend() >= MS_UNTIL_TRY_TO_SEND_VIA_SMS) {
                    anyLongTimeAgo = true;
                    break;
                }
            }

            // no need to send sms
            if (!anyLongTimeAgo)
                return;

            List<Packet> filteredPacketsToSend = new ArrayList<>();
            for (Packet packet : packetsToSend) {
                if (packet.getPacketTypeToServer().getCanBeSentViaSms())
                    filteredPacketsToSend.add(packet);
            }

            // try send if there are any
            if (!filteredPacketsToSend.isEmpty()) {
                List<CompositePacket> compositePackets = mergeIntoCompositePackets(filteredPacketsToSend);

                for (CompositePacket compositePacket : compositePackets) {
                    rawSender.trySend(compositePacket, RawSendMethod.SMS);
                }
            }
        }
    }

    //----------------------------------------------------------------------------------------------
    // note that normally we could just merge them into a single CompositePacket which would be trivial,
    // however some packets have to be sent individually like the authorization packet
    //
    private List<CompositePacket> mergeIntoCompositePackets(List<Packet> packets) {

        List<CompositePacket> compositePackets = new ArrayList<>();

        // first, get all the packets which have to be sent individually
        for (Packet packet : packets) {
            if (packet.getPacketTypeToServer().getHasToBeSentIndividually())
                compositePackets.add(new CompositePacket(packet));
        }

        // then, merge the rest into
        // - one single composite packet,
        // - separating locations into second composite packet
        List<Packet> remainingPackets = new ArrayList<>();
        List<Packet> locations = new ArrayList<>();

        for (Packet packet : packets) {
//            if (!packet.getPacketTypeToServer().getHasToBeSentIndividually())

            if (packet.getPacketTypeToServer().getSymbol() == 'p')
                locations.add(packet);
            else
                remainingPackets.add(packet);
        }


        // TODO: przetestować czy to rozdzielenie prawidłowo separuje pakiety z pozycjami
        if (!locations.isEmpty())
            compositePackets.add(new CompositePacket(locations));

        if (!remainingPackets.isEmpty())
            compositePackets.add(new CompositePacket(remainingPackets));

        return compositePackets;
    }

    //----------------------------------------------------------------------------------------------
    private boolean tryMergeWithExistingPacket(Packet packet) {
        Main main = Main.getInstance();
        PersistentData data = main.getPersistentData();
        RawSender_Http httpRawSender = main.getScheduler().getRawSender().getHttpRawSender();
        List<Packet> packetsBeingSent = httpRawSender.packetsBeingSent;
        Set<Packet> packetsToSend = data.getPacketsToSend();

        for (Packet packetToSend : packetsToSend) {
            // we can't merge it with packets of different type
            if (packetToSend.getPacketTypeToServer() != packet.getPacketTypeToServer())
                continue;

            // if this packet is already being sent, then we can't modify it
            if (packetsBeingSent.contains(packetToSend))
                continue;

            if (packetToSend.getPacketTypeToServer().getHandler().tryAbsorb(packetToSend, packet.getVars())) {
                // successfully merged!
                packet.setAbsorbedByAnotherPacket(true);
                data.setPacketsToSend(packetsToSend); // set again, because packetToSend has changed
                return true;
            }
        }

        return false;
    }
}
