package smartloc.driver.communication;

import android.location.Location;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.communication.raw.RawSender;
import smartloc.driver.tracking.Position;

import static smartloc.driver.tracking.LocationSender.getLocation;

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

    public void sendPosition(double longitude, double latitude) {
        Packet packet = new Packet(PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(currentTimestamp()),
                String.valueOf(longitude),
                String.valueOf(latitude));

        scheduler.schedule(packet, true);
    }

    public void sendPositions(Set<Position> positions) {
        List<String> vars = new ArrayList<>();

        for (Position position : positions) {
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
        String longitude = "";
        String latitude = "";

        Location location = Main.getInstance().getLocationTracker().getPossiblyStaleLocation();
        if (location != null) {
            longitude = String.valueOf(location.getLongitude());
            latitude = String.valueOf(location.getLatitude());
        }

        Packet packet = new Packet(PacketTypeToServer.TEXT_MESSAGE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                String.valueOf(currentTimestamp()),
                longitude,
                latitude,
                text);

        scheduler.schedule(packet, true);

        return textMessageID;
    }

    public void sendPasswordRequest(String firebaseId) {
        Location location = null;

        if (Main.getInstance().getPersistentData().trackingEnabled())
            location = getLocation();

        Packet packet = new Packet(PacketTypeToServer.ACTIVATE,
                0,
                location != null ? String.valueOf(location.getTime()) : "",
                location != null ? String.valueOf(location.getLongitude()): "",
                location != null ? String.valueOf(location.getLatitude()): "",
                firebaseId);
        Log.d(LOG_TAG, "Password request: " + packet.toSendableString());
        scheduler.schedule(packet, true);
    }

    public int sendConfirmedTextMessageReception(int textMessageID) {
        String longitude = "";
        String latitude = "";

        Location location = Main.getInstance().getLocationTracker().getPossiblyStaleLocation();
        if (location != null) {
            longitude = String.valueOf(location.getLongitude());
            latitude = String.valueOf(location.getLatitude());
        }

        Packet packet = new Packet(PacketTypeToServer.CONFIRMED_TEXT_MESSAGE_RECEPTION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(currentTimestamp()),
                longitude,
                latitude,
                String.valueOf(textMessageID));

        scheduler.schedule(packet, true);

        return textMessageID;
    }

    public int sendConfirmedTextMessageView(int textMessageID) {
        String longitude = "";
        String latitude = "";

        Location location = Main.getInstance().getLocationTracker().getPossiblyStaleLocation();
        if (location != null) {
            longitude = String.valueOf(location.getLongitude());
            latitude = String.valueOf(location.getLatitude());
        }

        Packet packet = new Packet(PacketTypeToServer.CONFIRMED_TEXT_MESSAGE_VIEW,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(currentTimestamp()),
                longitude,
                latitude,
                String.valueOf(textMessageID));

        scheduler.schedule(packet, true);

        return textMessageID;
    }

    private long millisToSeconds(long millis) {
        return millis / 1000;
    }

    private long currentTimestamp() {
        return millisToSeconds(System.currentTimeMillis());
    }
}
