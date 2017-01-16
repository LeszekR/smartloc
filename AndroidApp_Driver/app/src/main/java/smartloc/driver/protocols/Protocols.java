package smartloc.driver.protocols;

import android.util.Log;

import smartloc.driver.Main;
import smartloc.driver.talk.MessageTypeToServer;

public class Protocols {
    //Constants
    private static final String LogTag = "Protocols";

    public void sendCurrentPosition() {
        Log.v(LogTag, "Sending current position.");

        String message = MessageBuilder.BuildSingle(MessageTypeToServer.ReportPosition, null); // TODO
        Main.getInstance().getTalker().sendMessage(message);
    }
}
