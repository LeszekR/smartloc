package smartloc.driver.protocols;

import android.location.Location;
import android.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.tracking.LocationTrackerImpl;
import smartloc.driver.tracking.Position;

public class Protocols {
    //Constants
    private static final String LOG_TAG = "Protocols";

    public void sendPosition(double longitude, double latitude) {
        String message = MessageBuilder.buildSingle(MessageTypeToServer.REPORT_POSITION,
                String.valueOf(Main.getInstance().getPersistentData().takeNextMessageID()),
                String.valueOf(currentTimestamp()),
                String.valueOf(longitude),
                String.valueOf(latitude));

        Main.getInstance().getTalker().sendMessage(message);
    }

    public void sendPositions(Set<Position> positions) {
        List<String> params = new ArrayList<>();

        params.add(String.valueOf(Main.getInstance().getPersistentData().takeNextMessageID()));

        for (Position position : positions) {
            params.add(String.valueOf(millisToSeconds(position.getTime())));
            params.add(String.valueOf(position.getLongitude()));
            params.add(String.valueOf(position.getLatitude()));
        }

        String message = MessageBuilder.buildSingle(MessageTypeToServer.REPORT_POSITION, params);
        Main.getInstance().getTalker().sendMessage(message);
    }

    public int sendTextMessage(String text) {
        String longitude;
        String latitude;

        Location location = LocationTrackerImpl.getInstance(Main.getInstance().getApplicationContext()).getPossiblyStaleLocation();
        if (location != null) {
            longitude = String.valueOf(location.getLongitude());
            latitude = String.valueOf(location.getLatitude());
        } else {
            longitude = "";
            latitude = "";
        }

        int ID = Main.getInstance().getPersistentData().takeNextMessageID();

        String message = MessageBuilder.buildSingle(MessageTypeToServer.TEXT_MESSAGE,
                String.valueOf(ID),
                String.valueOf(currentTimestamp()),
                longitude,
                latitude,
                text);

        Main.getInstance().getTalker().sendMessage(message);

        return ID;
    }

    public void receivedMessage(String message) {
        List<Pair<MessageTypeFromServer, List<String>>> unpacked = MessageUnpacker.unpack(message);

        for (Pair<MessageTypeFromServer, List<String>> singleMessage : unpacked) {
            receivedMessage(singleMessage.first, singleMessage.second);
        }
    }

    private void receivedMessage(MessageTypeFromServer messageType, List<String> params) {
        switch (messageType) {
            case CONFIRMED_RECEPTION:
                ReceivedMessageWorker.receivedConfirmedReception(Long.valueOf(params.get(0)), Integer.valueOf(params.get(1))); // TODO: sequence
                break;

            case CONFIRMED_VIEW:
                ReceivedMessageWorker.receivedConfirmedView(Long.valueOf(params.get(0)), Integer.valueOf(params.get(1))); // TODO: sequence
                break;

            case TEXT_MESSAGE:
                ReceivedMessageWorker.receivedTextMessage(Integer.valueOf(params.get(0)), Long.valueOf(params.get(1)), params.get(2), params.get(3));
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
