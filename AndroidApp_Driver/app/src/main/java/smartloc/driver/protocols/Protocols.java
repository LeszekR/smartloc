package smartloc.driver.protocols;

import android.location.Location;
import android.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.Util;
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

    public void sendTextMessage(String text) {
        Location location = Main.getInstance().getLocationTracker().getLocation();

        if( location == null ) // TODO: remove
        {
            String message = MessageBuilder.buildSingle(MessageTypeToServer.TEXT_MESSAGE,
                    String.valueOf(Main.getInstance().getPersistentData().takeNextMessageID()),
                    String.valueOf(currentTimestamp()),
                    "0",
                    "0",
                    text);

            Main.getInstance().getTalker().sendMessage(message);
        }
        else
        {
            String message = MessageBuilder.buildSingle(MessageTypeToServer.TEXT_MESSAGE,
                    String.valueOf(Main.getInstance().getPersistentData().takeNextMessageID()),
                    String.valueOf(millisToSeconds(location.getTime())),
                    String.valueOf(location.getLongitude()),
                    String.valueOf(location.getLatitude()),
                    text);

            Main.getInstance().getTalker().sendMessage(message);
        }
    }

    public void receivedMessage(String message) {
        List<Pair<MessageTypeFromServer, List<String>>> unpacked = MessageUnpacker.unpack(message);

        for(Pair<MessageTypeFromServer, List<String>> singleMessage : unpacked) {
            receivedMessage(singleMessage.first, singleMessage.second);
        }
    }

    private void receivedMessage(MessageTypeFromServer messageType, List<String> params) {
        // TODO
    }

    private long millisToSeconds(long millis) {
        return millis / 1000;
    }

    private long currentTimestamp() {
        return millisToSeconds(System.currentTimeMillis());
    }
}
