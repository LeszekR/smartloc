package smartloc.driver.protocols;

import android.util.Log;

import smartloc.driver.Main;

public class Protocols {
    //Constants
    private static final String LogTag = "Protocols";

    public void sendCurrentPosition() {
        Log.v(LogTag, "Sending current position.");

        String message = MessageBuilder.buildSingle(MessageTypeToServer.ReportPosition, null); // TODO
        Main.getInstance().getTalker().sendMessage(message);
    }
}
