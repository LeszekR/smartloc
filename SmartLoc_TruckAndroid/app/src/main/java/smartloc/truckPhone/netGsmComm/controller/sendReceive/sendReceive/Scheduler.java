package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive;

import android.graphics.Bitmap;

import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.StorageMain;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawSender;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSender_Http;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSender_Sms;
import smartloc.truckPhone.netGsmComm.model.StorageSend;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmTextMessageReception;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmTextMessageView;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_TextMessage;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_TextMessageWithImage;
import smartloc.truckPhone.utils.debugTools.MyLog;


/**
 * Schedules (records) every new location and message in {@link StorageMain}, to be retrieved
 * later and sent to the server by {@link Sender}.
 * <p>
 * {@link Sender} will try to send them immediately or later, depending on requirement.
 */
//==================================================================================================
@Singleton
public class Scheduler {

    //Constants
    private static final String LOG_TAG = "Scheduler";


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    protected Scheduler() {}


    // PUBLIC
    //==============================================================================================
    public void savePosition(@NonNull Position position) {

        Packet packet = PacketToServerHandler_PositionReport.build(
                position.getTime(),
                position.getLongitude(),
                position.getLatitude());

        schedule(packet, false);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleTextMessage(String text, int textMessageID) {
        Packet packet = PacketToServerHandler_TextMessage.build(text, textMessageID);
        schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleTextMessage(String text, Bitmap photo, int textMessageID) {
        Packet packet = PacketToServerHandler_TextMessageWithImage.build(text, photo, textMessageID);
        schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void schedPasswordRequest(String firebaseId) {
        Packet packet = PacketToServerHandler_Activate.build(firebaseId);
        schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void schedConfirmedTextMessageReception(int textMessageID) {
        Packet packet = PacketToServerHandler_ConfirmTextMessageReception.build(textMessageID);
        schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void schedConfirmedTextMessageView(int textMessageID) {
        Packet packet = PacketToServerHandler_ConfirmTextMessageView.build(textMessageID);
        schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public boolean tryMergeWithExistingPacket(@NonNull Packet packet) {

        Main main = Main.getInstance();
        StorageSend storageSend = main.getStorageSend();
        RawSender_Http httpRawSender = main.getSender().getRawSender().getHttpRawSender();
        List<Packet> packetsBeingSent = httpRawSender.packetsBeingSent;
        Set<Packet> packetsToSend = storageSend.getPacketsToSend();


        for (Packet packetToSend : packetsToSend) {

            // no merging with myself
            if (packet == packetToSend)
                continue;

            // this packet has to be sent separately from others
            if (packet.getPacketTypeToServer().getHasToBeSentIndividually())
                continue;

            // we can't merge it with packets of different type
            if (packetToSend.getPacketTypeToServer() != packet.getPacketTypeToServer())
                continue;

            // if this packet is already being sent, then we can't modify it
            if (packetsBeingSent.contains(packetToSend)) {
                MyLog.d(LOG_TAG, "!!! packet ==> " + packetToSend.hashCode() + " is being sent NOW - it mustn't absorb another at the moment");
                continue;
            }

            // successfully merged!
            if (packetToSend.getPacketTypeToServer().getHandler().tryAbsorb(packetToSend, packet)) {
                if (packet != null)
                    packet.setAbsorbedByAnotherPacket(true);

                storageSend.setPacketsToSend(packetsToSend); // set again, because packetsToSend have changed
                return true;
            }
        }
        return false;
    }


    // PRIVATE
    //==============================================================================================
    /**
     * Schedules (records) every new location and message in {@link StorageMain}, to be retrieved
     * later and sent to the server by {@link Sender}.
     * <p>With each new packet (location, message, etc.) it looks for packets of the same type
     * in {@link StorageMain} and if it finds another packet of the type - merges them into one,
     * containing multiple messages. With positions in particular this results in just one <b>'p'</b> packet
     * (packet with positions) waiting to be sent to server. That makes it possible for the
     * {@link smartloc.truckPhone.netGsmComm.controller.compression.Compressor} to sort by time
     * all waiting positions (stored together in the one packet) and compress them in a single
     * string trimmed from all redundant characters in orders to reduce transfer.
     * <p>(It may happen that during scheduling a new message or position the packet holding all
     * previously gathered msgs of this type is being sent by {@link RawSender_Http} or {@link RawSender_Sms}.
     * In such a case new packet will be created and stored in {@link StorageMain}to be merged with
     * the one being sent immediately if the sending fails and the busy packet returns to queue.)</p>
     * {@link Sender} will try to send them immediately or later, depending on requirement.
     *
     * @param packet               {@link Packet} to be scheduled (and maybe sent right away)
     * @param tryToSendImmediately if true - Sheduler will call {@link Sender} will try to send immediately
     */
    public void schedule(@NonNull Packet packet, boolean tryToSendImmediately) {

        Main M = Main.getInstance();
        RawSender rawSender = M.getSender().getRawSender();

        if (rawSender.getHttpRawSender().packetsBeingSent.contains(packet)) {
            MyLog.e(LOG_TAG, "Tried to schedule a packet which is already being sent.");
            return;
        }

        StorageSend storageSend = M.getStorageSend();
        Set<Packet> packetsToSend = storageSend.getPacketsToSend();

        if (packetsToSend.contains(packet)) {
            MyLog.e(LOG_TAG, "Tried to schedule the same packet twice.");
            return;
        }

        packet.setTimestampWhenFirstScheduledToSend(System.currentTimeMillis());


        // if couldn't merge with any existing packet, add as a new one
        if (!tryMergeWithExistingPacket(packet)) {

            MyLog.d(LOG_TAG, "SAVING-> time: " + packet.getVars().get(0)
                    + ", lng: " + packet.getVars().get(1)
                    + ", lat: " + packet.getVars().get(2));

            packetsToSend.add(packet);
            storageSend.setPacketsToSend(packetsToSend);
        }

        if (tryToSendImmediately)
            M.getSender().trySendScheduledPackets();
    }
}
