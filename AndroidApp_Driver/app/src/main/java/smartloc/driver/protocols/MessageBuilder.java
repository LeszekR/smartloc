package smartloc.driver.protocols;

import android.util.Pair;

import java.util.Vector;

import smartloc.driver.talk.MessageTypeToServer;

public class MessageBuilder {
    public static String BuildSingle(MessageTypeToServer messageType, Vector<String> params) {
        return ""; // TODO
    }

    public static String BuildMany(Vector<Pair<MessageTypeToServer, Vector<String>>> messages) {
        return ""; // TODO
    }
}
