package smartloc.driver.protocols;

import android.util.Log;

import smartloc.driver.Main;
import smartloc.driver.Util;

public class Protocols {
    //Constants
    private static final String LogTag = "Protocols";

    public void sendPosition(float longitude, float latitude) {
        String message = MessageBuilder.buildSingle(MessageTypeToServer.ReportPosition,
                String.valueOf(Util.getTimeEpoch()),
                String.valueOf(longitude),
                String.valueOf(latitude));

        Main.getInstance().getTalker().sendMessage(message);
    }
}
