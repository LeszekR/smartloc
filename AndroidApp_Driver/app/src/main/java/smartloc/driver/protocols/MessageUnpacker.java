package smartloc.driver.protocols;

import android.util.Pair;

import java.util.Vector;

public class MessageUnpacker {
    public static Vector<Pair<MessageTypeFromServer, Vector<String>>> unpack(String message) {
        Vector<Pair<MessageTypeFromServer, Vector<String>>> unpacked = new Vector<>();

        for(String singleMessage : message.split(String.valueOf(MessageFormat.MessageSeparator))) {
            if(singleMessage.isEmpty())
                continue;

            MessageTypeFromServer messageType = MessageTypeFromServer.ofID(singleMessage.charAt(0));
            Vector<String> params = new Vector<>();

            for(String param : singleMessage.substring(1).split(String.valueOf(MessageFormat.EntrySeparator))) {
                params.add(param);
            }

            unpacked.add(new Pair<>(messageType, params));
        }

        return unpacked;
    }
}
