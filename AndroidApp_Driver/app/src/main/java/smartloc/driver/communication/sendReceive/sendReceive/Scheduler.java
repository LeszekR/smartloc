package smartloc.driver.communication.sendReceive.sendReceive;

import android.graphics.Bitmap;

import java.util.List;
import java.util.Set;

import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.sendReceive.rawNetwork.RawSender_Http;
import smartloc.driver.main.Main;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.tracking.trackingTools.Position;
import smartloc.driver.communication.packetToServerHandlers.*;
import smartloc.driver.communication.sendReceive.raw.RawSender;
import smartloc.driver.utils.DebugSettings;
import smartloc.driver.utils.MyLog;


/**
 * Schedules (records) every new location and message in {@link PersistentData}, to be retrieved
 * later and sent to the server by {@link Sender}.
 * <p>
 * {@link Sender} will try to send them immediately or later, depending on requirement.
 */
//==================================================================================================
public class Scheduler {

    //Constants
    private static final String LOG_TAG = "Scheduler";

    //Data
    private RawSender rawSender = new RawSender();


    // PUBLIC
    //==============================================================================================
//    public void update() {
//        Main.getInstance().getSender().update();
//    }
//
//    //----------------------------------------------------------------------------------------------
    public void savePosition(Position position) {

        Packet packet = PacketToServerHandler_ReportPosition.build(
                position.getTime(),
                position.getLongitude(),
                position.getLatitude());

        MyLog.d(LOG_TAG, "SAVING-> time: " + position.getTime()
                + ", lng: " + position.getLongitude()
                + ", lat: " + position.getLatitude());

        schedule(packet, false);
    }

//    //----------------------------------------------------------------------------------------------
//    public void schedulePositions(Set<Position> positions) {
//        Packet packet = PacketToServerHandler_ReportPosition.build(positions);
//        schedule(packet, true);
//    }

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
        Packet packet = PacketToServerHandler_ConfirmedTextMessageReception.build(textMessageID);
        schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void schedConfirmedTextMessageView(int textMessageID) {
        Packet packet = PacketToServerHandler_ConfirmedTextMessageView.build(textMessageID);
        schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public boolean tryMergeWithExistingPacket(Packet packet) {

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
            if (packetsBeingSent.contains(packetToSend)) {
                MyLog.d(LOG_TAG, "this packet is being sent NOW");
                continue;
            }

            // successfully merged!
            if (packetToSend.getPacketTypeToServer().getHandler().tryAbsorb(packetToSend, packet.getVars())) {
                if (packet != null)
                    packet.setAbsorbedByAnotherPacket(true);

                data.setPacketsToSend(packetsToSend); // set again, because packetToSend has changed
                return true;
            }
        }

        return false;
    }


    // PRIVATE
    //==============================================================================================
    /**
     * Schedules (records) every new location and message in {@link PersistentData}, to be retrieved
     * later and sent to the server by {@link Sender}.
     * <p>
     * {@link Sender} will try to send them immediately or later, depending on requirement.
     *
     * @param packet               {@link Packet} to be scheduled (and maybe sent right away)
     * @param tryToSendImmediately if true - Sheduler will call {@link Sender} will try to send immediately
     */
    private void schedule(Packet packet, boolean tryToSendImmediately) {

        Main main = Main.getInstance();

        if (rawSender.getHttpRawSender().packetsBeingSent.contains(packet)) {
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

            MyLog.d(LOG_TAG, "SAVING-> time: " + packet.getVars().get(0)
                    + ", lng: " + packet.getVars().get(1)
                    + ", lat: " + packet.getVars().get(2));

            packetsToSend.add(packet);
            data.setPacketsToSend(packetsToSend);

            DebugSettings.logAllPacketsInList(Main.getInstance().getPersistentData().getPacketsToSend(), true);
        }

        if (tryToSendImmediately)
            main.getSender().trySendScheduledPackets();
    }

    //Getters
    //==============================================================================================
    public RawSender getRawSender() {
        return rawSender;
    }
}
