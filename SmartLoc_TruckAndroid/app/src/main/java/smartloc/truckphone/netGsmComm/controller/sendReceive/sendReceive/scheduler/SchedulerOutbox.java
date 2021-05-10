package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.netGsmComm.controller.compression.PositionsCompressor;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSenderSms;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlerBox;
import smartloc.truckphone.utils.debugTools.MyLog;


/**
 * Schedules (records) every new location and message in {@link MainStorage}, to be retrieved
 * later and sent to the server by {@link Sender}.
 * <p>
 * {@link Sender} will try to send them immediately or later, depending on requirement.
 */
@Singleton
public class SchedulerOutbox {

    //Constants
    private static final String LOG_TAG = "SchedulerOutbox";

    private final UtilsTime utilsTime;
    private final Sender sender;
    private final RawSenderHttp rawSenderHttp;
    private final SendStorage sendStorage;
    private final PacketToServerHandlerBox packetToServerHandlerBox;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    protected SchedulerOutbox(
            @NonNull  UtilsTime utilsTime,
            @NonNull Sender sender,
            @NonNull RawSenderHttp rawSenderHttp,
            @NonNull SendStorage sendStorage,
            @NonNull PacketToServerHandlerBox packetToServerHandlerBox) {

        this.utilsTime = utilsTime;
        this.sender = sender;
        this.rawSenderHttp = rawSenderHttp;
        this.sendStorage = sendStorage;
        this.packetToServerHandlerBox = packetToServerHandlerBox;

        // This creates circular dependency.
        // It is necessary for RawSenderHttp on sending failure to return unsent packets to
        // SchedulerOutbox to be scheduled for sending again.
        rawSenderHttp.setSchedulerOutbox(this);
    }


    // PUBLIC
    //==============================================================================================
    public boolean tryMergeWithExistingPacket(@NonNull PacketToServer packet) {

        List<PacketToServer> packetsBeingSent = rawSenderHttp.packetsBeingSent;
        Set<PacketToServer> packetsToSend = sendStorage.getPacketsToSend();


        for (PacketToServer packetToSend : packetsToSend) {

            // no merging with myself
            if (packet == packetToSend)
                continue;

            // this packet has to be sent separately from others
            if (packet.getEPacketToServer().isHasToBeSentIndividually())
//            if (packet.getEPacketTypeToServer().getHasToBeSentIndividually())
                continue;

            // we can't merge it with packets of different type
            if (packetToSend.getEPacketToServer() != packet.getEPacketToServer())
                continue;

            // if this packet is already being sent, then we can't modify it
            if (packetsBeingSent.contains(packetToSend)) {
                MyLog.d(LOG_TAG, "!!! packet ==> " + packetToSend.hashCode() + " is being sent NOW - it mustn't absorb another at the moment");
                continue;
            }

            // successfully merged!
            if (packetToServerHandlerBox.getHandlerToServer(packetToSend).tryAbsorb(packetToSend, packet)) {
//                if (packet != null)
//                    packet.setAbsorbedByOtherPacket(true);
                packet.setAbsorbedByOtherPacket(true);
                sendStorage.setPacketsToSend(packetsToSend); // set again, because packetsToSend have changed
                return true;
            }
        }
        return false;
    }


    // PRIVATE
    //==============================================================================================

    /**
     * Schedules (records) every new location and message in {@link MainStorage}, to be retrieved
     * later and sent to the server by {@link Sender}.
     * <p>With each new packet (location, message, etc.) it looks for packets of the same type
     * in {@link MainStorage} and if it finds another packet of the type - merges them into one,
     * containing multiple messages. With positions in particular this results in just one <b>'p'</b> packet
     * (packet with positions) waiting to be sent to server. That makes it possible for the
     * {@link PositionsCompressor} to sort by time
     * all waiting positions (stored together in the one packet) and compress them in a single
     * string trimmed from all redundant characters in orders to reduce transfer.
     * <p>(It may happen that during scheduling a new message or position the packet holding all
     * previously gathered msgs of this type is being sent by {@link RawSenderHttp} or {@link RawSenderSms}.
     * In such a case new packet will be created and stored in {@link MainStorage}to be merged with
     * the one being sent immediately if the sending fails and the busy packet returns to queue.)</p>
     * {@link Sender} will try to send them immediately or later, depending on requirement.
     *
     * @param packet               {@link PacketToServer} to be scheduled (and maybe sent right away)
     * @param tryToSendImmediately if true - Sheduler will call {@link Sender} will try to send immediately
     */
    public void schedule(@NonNull PacketToServer packet, boolean tryToSendImmediately) {

        if (rawSenderHttp.isSendingNow(packet)) {
            MyLog.e(LOG_TAG, "Tried to schedule a packet which is already being sent.");
            return;
        }

        Set<PacketToServer> packetsToSend = sendStorage.getPacketsToSend();
        if (packetsToSend.contains(packet)) {
            MyLog.e(LOG_TAG, "Tried to schedule the same packet twice.");
            return;
        }

        packet.setTimestampWhenFirstScheduled(utilsTime.nowMillis());
        boolean absorbed = tryMergeWithExistingPacket(packet);

        // if couldn't merge with any existing packet, add as a new one
        if (!absorbed) {
            MyLog.d(LOG_TAG, "SAVING-> time: " + packet.getVars().get(0)
                    + ", lng: " + packet.getVars().get(1)
                    + ", lat: " + packet.getVars().get(2));
            packetsToSend.add(packet);
            sendStorage.setPacketsToSend(packetsToSend);
        }

        if (tryToSendImmediately)
            sender.trySendScheduledPackets();
    }
}
