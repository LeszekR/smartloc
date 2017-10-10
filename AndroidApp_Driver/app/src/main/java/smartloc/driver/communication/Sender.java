package smartloc.driver.communication;

import android.graphics.Bitmap;
import android.location.Location;

import java.util.Set;

import smartloc.driver.communication.packetToServerHandlers.*;
import smartloc.driver.communication.raw.RawSender;
import smartloc.driver.tracking.Position;


/**
 * Schedules locations and messages for sending by {@link SenderScheduler}.
 * {@link SenderScheduler} will try to send them immediately or later, depending on requirement.
 */
//==================================================================================================
public class Sender {

    //Constants
    private static final String LOG_TAG = "Sender";

    //Data
    private RawSender rawSender = new RawSender();
    private SenderScheduler scheduler = new SenderScheduler();

    // TODO usunąć po testach
    static private int fakeTimeIncr = 1;

    // PUBLIC
    //==============================================================================================
    public void update() {
        scheduler.update();
    }

    //----------------------------------------------------------------------------------------------
    public void schedulePosition(Location location) {
        schedulePosition(location.getLongitude(),
                location.getLatitude(),
                location.getTime() / 1000 + fakeTimeIncr);
    }

    //----------------------------------------------------------------------------------------------
    public void schedulePosition(double longitude, double latitude, long timestamp) {
        Packet packet = PacketToServerHandler_ReportPosition.build(timestamp, longitude, latitude);
        scheduler.schedule(packet, false);
    }

    //----------------------------------------------------------------------------------------------
    public void schedulePositions(Set<Position> positions) {
        Packet packet = PacketToServerHandler_ReportPosition.build(positions);
        scheduler.schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleTextMessage(String text, int textMessageID) {
        Packet packet = PacketToServerHandler_TextMessage.build(text, textMessageID);
        scheduler.schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleTextMessage(String text, Bitmap photo, int textMessageID) {
        Packet packet = PacketToServerHandler_TextMessageWithImage.build(text, photo, textMessageID);
        scheduler.schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void schedPasswordRequest(String firebaseId) {
        Packet packet = PacketToServerHandler_Activate.build(firebaseId);
        scheduler.schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void schedConfirmedTextMessageReception(int textMessageID) {
        Packet packet = PacketToServerHandler_ConfirmedTextMessageReception.build(textMessageID);
        scheduler.schedule(packet, true);
    }

    //----------------------------------------------------------------------------------------------
    public void schedConfirmedTextMessageView(int textMessageID) {
        Packet packet = PacketToServerHandler_ConfirmedTextMessageView.build(textMessageID);
        scheduler.schedule(packet, true);
    }


    //Getters
    //==============================================================================================
    public RawSender getRawSender() {
        return rawSender;
    }
}
