package smartloc.driver.communication;

import android.location.Location;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.communication.raw.RawSender;
import smartloc.driver.tracking.LocationSender;
import smartloc.driver.tracking.Position;

public class Sender {
    //Constants
    private static final String LOG_TAG = "Sender";
    //Data
    private RawSender rawSender = new RawSender();
    private SenderScheduler scheduler = new SenderScheduler();

    //Getters
    public RawSender getRawSender() {
        return rawSender;
    }

    public void update() {
        scheduler.update();
    }

    public void sendPosition(Location location) {
        sendPosition(location.getLongitude(),
                location.getLatitude(),
                millisToSeconds(location.getTime()));
    }

    public void sendPosition(double longitude, double latitude, long timestamp) {
        Packet packet = new Packet(PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(timestamp),
                String.valueOf(longitude),
                String.valueOf(latitude));

        scheduler.schedule(packet, true);
    }

    public void sendPositions(Set<Position> positions) {
        List<String> vars = new ArrayList<>();

        for (Position position : positions) {
            if( position == null ) {
                Log.e(LOG_TAG, "One of the positions we tried to send was null.");
                continue;
            }

            vars.add(String.valueOf(millisToSeconds(position.getTime())));
            vars.add(String.valueOf(position.getLongitude()));
            vars.add(String.valueOf(position.getLatitude()));
        }

        Packet packet = new Packet(PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                vars);

        scheduler.schedule(packet, true);
    }

    public int sendTextMessage(String text, int textMessageID) {
        Location location = LocationSender.getLocationToSend();

        Packet packet = new Packet(PacketTypeToServer.TEXT_MESSAGE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                String.valueOf(currentTimestamp()),
                location != null ? String.valueOf(location.getLongitude()) : "",
                location != null ? String.valueOf(location.getLatitude()) : "",
                text);

        scheduler.schedule(packet, true);

        return textMessageID;
    }

    public void sendPasswordRequest(String firebaseId) {
        Location location = LocationSender.getLocationToSend();

        Packet packet = new Packet(PacketTypeToServer.ACTIVATE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                location != null ? String.valueOf(millisToSeconds(location.getTime())) : "",
                location != null ? String.valueOf(location.getLongitude()): "",
                location != null ? String.valueOf(location.getLatitude()): "",
                firebaseId);

        scheduler.schedule(packet, true);
    }

    public int sendConfirmedTextMessageReception(int textMessageID) {
        Location location = LocationSender.getLocationToSend();

        Packet packet = new Packet(PacketTypeToServer.CONFIRMED_TEXT_MESSAGE_RECEPTION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(currentTimestamp()),
                location != null ? String.valueOf(location.getLongitude()) : "",
                location != null ? String.valueOf(location.getLatitude()) : "",
                String.valueOf(textMessageID));

        scheduler.schedule(packet, true);

        return textMessageID;
    }

    public int sendConfirmedTextMessageView(int textMessageID) {
        Location location = LocationSender.getLocationToSend();

        Packet packet = new Packet(PacketTypeToServer.CONFIRMED_TEXT_MESSAGE_VIEW,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(currentTimestamp()),
                location != null ? String.valueOf(location.getLongitude()) : "",
                location != null ? String.valueOf(location.getLatitude()) : "",
                String.valueOf(textMessageID));

        scheduler.schedule(packet, true);

        return textMessageID;
    }

    private long millisToSeconds(long millis) {
        return millis / 1000;
    }

    public long currentTimestamp() {
        return millisToSeconds(System.currentTimeMillis());
    }
}
