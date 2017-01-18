package smartloc.driver.protocols;

import android.util.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MessageUnpacker {
    public static List<Pair<MessageTypeFromServer, List<String>>> unpack(String message) {
        List<Pair<MessageTypeFromServer, List<String>>> unpacked = new ArrayList<>();

        for (String singleMessage : message.split(String.valueOf(MessageFormat.MESSAGE_SEPARATOR))) {
            if (singleMessage.isEmpty())
                continue;

            MessageTypeFromServer messageType = MessageTypeFromServer.ofID(singleMessage.charAt(0));
            List<String> params = new ArrayList<>();

            Collections.addAll(params, singleMessage.substring(1).split(String.valueOf(MessageFormat.ENTRY_SEPARATOR)));

            unpacked.add(new Pair<>(messageType, params));
        }

        return unpacked;
    }
}
