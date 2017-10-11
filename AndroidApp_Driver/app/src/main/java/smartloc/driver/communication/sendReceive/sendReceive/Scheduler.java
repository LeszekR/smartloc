package smartloc.driver.communication.sendReceive.sendReceive;

import android.graphics.Bitmap;
import android.location.Location;

import java.util.Set;

import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.Position;
import smartloc.driver.communication.packetToServerHandlers.*;
import smartloc.driver.communication.sendReceive.raw.RawSender;


/**
 * Schedules locations and messages for sending by {@link Sender}.
 * {@link Sender} will try to send them immediately or later, depending on requirement.
 */
//==================================================================================================
public class Scheduler {

    //Constants
    private static final String LOG_TAG = "Scheduler";

    //Data
    private RawSender rawSender = new RawSender();
    private Sender sender = new Sender();


    // PUBLIC
    //==============================================================================================
    public void update() {
        sender.update();
    }

    //----------------------------------------------------------------------------------------------
    public void savePosition(Location location) {
        savePosition(location.getLongitude(),
                location.getLatitude(),
                location.getTime());
    }

    //----------------------------------------------------------------------------------------------
    public void savePosition(double longitude, double latitude, long timestamp) {
        Packet packet = PacketToServerHandler_ReportPosition.build(timestamp, longitude, latitude);
        sender.schedule(packet, false);
    }

    //----------------------------------------------------------------------------------------------
    public void schedulePositions(Set<Position> positions) {
        Packet packet = PacketToServerHandler_ReportPosition.build(positions);
        sender.schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleTextMessage(String text, int textMessageID) {
        Packet packet = PacketToServerHandler_TextMessage.build(text, textMessageID);
        sender.schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleTextMessage(String text, Bitmap photo, int textMessageID) {
        Packet packet = PacketToServerHandler_TextMessageWithImage.build(text, photo, textMessageID);
        sender.schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void schedPasswordRequest(String firebaseId) {
        Packet packet = PacketToServerHandler_Activate.build(firebaseId);
        sender.schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void schedConfirmedTextMessageReception(int textMessageID) {
        Packet packet = PacketToServerHandler_ConfirmedTextMessageReception.build(textMessageID);
        sender.schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void schedConfirmedTextMessageView(int textMessageID) {
        Packet packet = PacketToServerHandler_ConfirmedTextMessageView.build(textMessageID);
        sender.schedule(packet, true);
    }


    //Getters
    //==============================================================================================
    public RawSender getRawSender() {
        return rawSender;
    }
}
