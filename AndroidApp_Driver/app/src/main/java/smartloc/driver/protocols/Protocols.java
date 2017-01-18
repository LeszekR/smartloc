package smartloc.driver.protocols;

import android.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.Util;
import smartloc.driver.tracking.Position;

public class Protocols {
    //Constants
    private static final String LogTag = "Protocols";

    public static void sendPosition(double longitude, double latitude) {
        String message = MessageBuilder.buildSingle(MessageTypeToServer.ReportPosition,
                String.valueOf(Util.getTimeEpoch()),
                String.valueOf(longitude),
                String.valueOf(latitude));

        Main.getInstance().getTalker().sendMessage(message);
    }

    public static void sendPositions(Set<Position> positions) {
        List<Pair<MessageTypeToServer, List<String>>> messages = new ArrayList<>();
        for (Position position : positions) {
            List<String> paramsList = new ArrayList<>();
            paramsList.add(String.valueOf(position.getTime()));
            paramsList.add(String.valueOf(position.getLongitude()));
            paramsList.add(String.valueOf(position.getLatitude()));

            messages.add(new Pair<>(MessageTypeToServer.ReportPosition, paramsList));
        }
        String message = MessageBuilder.buildMany(messages);
        Main.getInstance().getTalker().sendMessage(message);
    }
}
