package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.main.model.MainStorage;
import smartloc.truckPhone.netGsmComm.controller.compression.PositionsCompressor;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSenderSms;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlers;
import smartloc.truckPhone.utils.debugTools.MyLog;


/**
 * Schedules (records) every new location and message in {@link MainStorage}, to be retrieved
 * later and sent to the server by {@link Sender}.
 * <p>
 * {@link Sender} will try to send them immediately or later, depending on requirement.
 */
//==================================================================================================
@Singleton
public class SchedulerOutbox {

    //Constants
    private static final String LOG_TAG = "SchedulerOutbox";

    private Sender sender;
    private RawSenderHttp rawSenderHttp;
    private SendStorage sendStorage;
    private PacketToServerHandlers packetToServerHandlers;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    protected SchedulerOutbox(
            @NonNull Sender sender,
            @NonNull RawSenderHttp rawSenderHttp,
            @NonNull SendStorage sendStorage,
            @NonNull PacketToServerHandlers packetToServerHandlers) {

        this.sender = sender;
        this.rawSenderHttp = rawSenderHttp;
        this.sendStorage = sendStorage;
        this.packetToServerHandlers = packetToServerHandlers;

        // This creates circular dependency.
        // It is necessary for RawSenderHttp on sending failure to return unsent packets to
        // SchedulerOutbox to be scheduled for sending again.
        rawSenderHttp.setSchedulerOutbox(this);
    }


    // PUBLIC
    //==============================================================================================
    public boolean tryMergeWithExistingPacket(@NonNull Packet packet) {

        List<Packet> packetsBeingSent = rawSenderHttp.packetsBeingSent;
        Set<Packet> packetsToSend = sendStorage.getPacketsToSend();


        for (Packet packetToSend : packetsToSend) {

            // no merging with myself
            if (packet == packetToSend)
                continue;

            // this packet has to be sent separately from others
            if (packet.getEPacketTypeToServer().isHasToBeSentIndividually())
//            if (packet.getEPacketTypeToServer().getHasToBeSentIndividually())
                continue;

            // we can't merge it with packets of different type
            if (packetToSend.getEPacketTypeToServer() != packet.getEPacketTypeToServer())
                continue;

            // if this packet is already being sent, then we can't modify it
            if (packetsBeingSent.contains(packetToSend)) {
                MyLog.d(LOG_TAG, "!!! packet ==> " + packetToSend.hashCode() + " is being sent NOW - it mustn't absorb another at the moment");
                continue;
            }

            // successfully merged!
            if (packetToServerHandlers.get(packetToSend.getEPacketTypeToServer()).tryAbsorb(packetToSend, packet)) {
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
     * @param packet               {@link Packet} to be scheduled (and maybe sent right away)
     * @param tryToSendImmediately if true - Sheduler will call {@link Sender} will try to send immediately
     */
    public void schedule(@NonNull Packet packet, boolean tryToSendImmediately) {

        if (rawSenderHttp.packetsBeingSent.contains(packet)) {
            MyLog.e(LOG_TAG, "Tried to schedule a packet which is already being sent.");
            return;
        }

        Set<Packet> packetsToSend = sendStorage.getPacketsToSend();

        if (packetsToSend.contains(packet)) {
            MyLog.e(LOG_TAG, "Tried to schedule the same packet twice.");
            return;
        }

        packet.setTimestampWhenFirstScheduled(System.currentTimeMillis());


        // if couldn't merge with any existing packet, add as a new one
        if (!tryMergeWithExistingPacket(packet)) {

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
