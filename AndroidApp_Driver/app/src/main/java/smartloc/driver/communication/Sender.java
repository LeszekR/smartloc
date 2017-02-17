package smartloc.driver.communication;

import android.content.Context;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.communication.raw.RawSender;
import smartloc.driver.tracking.Position;

public class Sender {
    //Data
    private RawSender rawSender = new RawSender();
    private SenderScheduler scheduler = new SenderScheduler();

    //Constants
    private static final String LOG_TAG = "Sender";

    //Getters
    public RawSender getRawSender() {
        return rawSender;
    }

    public boolean isNetworkConnected() {
        ConnectivityManager connMan = (ConnectivityManager)Main.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connMan.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }

    public void sendPosition(double longitude, double latitude) {
        CompositePacket compositePacket = new CompositePacket(new Packet(PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(Main.getInstance().getPersistentData().takeNextTextMessageID()),
                String.valueOf(currentTimestamp()),
                String.valueOf(longitude),
                String.valueOf(latitude)));

        scheduler.sendNowOrLater(compositePacket);
    }

    public void sendPositions(Set<Position> positions) {
        List<String> vars = new ArrayList<>();

        for (Position position : positions) {
            vars.add(String.valueOf(millisToSeconds(position.getTime())));
            vars.add(String.valueOf(position.getLongitude()));
            vars.add(String.valueOf(position.getLatitude()));
        }

        CompositePacket compositePacket = new CompositePacket(new Packet(PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                vars));

        scheduler.sendNowOrLater(compositePacket);
    }

    public int sendTextMessage(String text) {
        String longitude;
        String latitude;

        Location location = Main.getInstance().getLocationTracker().getPossiblyStaleLocation();
        if (location != null) {
            longitude = String.valueOf(location.getLongitude());
            latitude = String.valueOf(location.getLatitude());
        } else {
            longitude = "";
            latitude = "";
        }

        int textMessageID = Main.getInstance().getPersistentData().takeNextTextMessageID();

        CompositePacket compositePacket = new CompositePacket(new Packet(PacketTypeToServer.TEXT_MESSAGE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                String.valueOf(currentTimestamp()),
                longitude,
                latitude,
                text));

        scheduler.sendNowOrLater(compositePacket);

        return textMessageID;
    }

    public void receivedCompositePacket(CompositePacket compositePacket) {
        for (Packet packet : compositePacket.getPackets()) {
            receivedPacket(packet);
        }
    }

    private void receivedPacket(Packet packet) {
        List<String> vars = packet.getVars();

        switch (packet.getPacketTypeFromServer()) {
            case CONFIRMED_TEXT_MESSAGE_RECEPTION:
                ReceivedPacketWorker.receivedConfirmedTextMessageReception(Long.valueOf(vars.get(0)), Integer.valueOf(vars.get(1))); // TODO: sequence
                break;

            case CONFIRMED_TEXT_MESSAGE_VIEW:
                ReceivedPacketWorker.receivedConfirmedTextMessageView(Long.valueOf(vars.get(0)), Integer.valueOf(vars.get(1))); // TODO: sequence
                break;

            case TEXT_MESSAGE:
                ReceivedPacketWorker.receivedTextMessage(Integer.valueOf(vars.get(0)), Long.valueOf(vars.get(1)), vars.get(2), vars.get(3));
                break;
        }
    }

    private long millisToSeconds(long millis) {
        return millis / 1000;
    }

    private long currentTimestamp() {
        return millisToSeconds(System.currentTimeMillis());
    }
}
