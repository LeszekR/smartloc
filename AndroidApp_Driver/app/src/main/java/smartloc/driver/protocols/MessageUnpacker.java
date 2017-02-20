package smartloc.driver.protocols;

import android.util.Log;
import android.util.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

class MessageUnpacker {
    //Constants
    private static final String LOG_TAG = "MessageUnpacker";

    static List<Pair<MessageTypeFromServer, List<String>>> unpack(String message) {
        List<Pair<MessageTypeFromServer, List<String>>> unpacked = new ArrayList<>();

        for (String singleMessage : message.split(Pattern.quote(String.valueOf(MessageFormat.MESSAGE_SEPARATOR)))) {
            if (singleMessage.isEmpty())
                continue;

            char firstChar = singleMessage.charAt(0);
            MessageTypeFromServer messageType = MessageTypeFromServer.ofSymbol(firstChar);

            if(messageType == MessageTypeFromServer.UNKNOWN) {
                Log.e(LOG_TAG, "Could not parse message from server. Unknown message type: " + firstChar);
                continue;
            }

            List<String> params = new ArrayList<>();

            Collections.addAll(params, singleMessage.substring(1).split(Pattern.quote(String.valueOf(MessageFormat.ENTRY_SEPARATOR))));

            unpacked.add(new Pair<>(messageType, params));
        }

        return unpacked;
    }
}
