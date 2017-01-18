package smartloc.driver.protocols;

import android.util.Log;
import android.util.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import smartloc.driver.Util;

class MessageBuilder {
    //Constants
    private static final String LOG_TAG = "MessageBuilder";

    private static String buildSingle(MessageTypeToServer messageType, List<String> params) {
        StringBuilder sb = new StringBuilder();

        appendHeader(sb);
        appendRawMessage(sb, messageType, params);

        return sb.toString();
    }

    static String buildSingle(MessageTypeToServer messageType, String... params) {
        List<String> paramsList = new ArrayList<>();
        Collections.addAll(paramsList, params);

        return buildSingle(messageType, paramsList);
    }

    static String buildMany(List<Pair<MessageTypeToServer, List<String>>> messages) {
        StringBuilder sb = new StringBuilder();

        appendHeader(sb);

        boolean any = false;

        for(Pair<MessageTypeToServer, List<String>> message : messages) {
            if(any)
                sb.append(MessageFormat.MESSAGE_SEPARATOR);

            appendRawMessage(sb, message.first, message.second);
            any = true;
        }

        return sb.toString();
    }

    private static void appendHeader(StringBuilder sb) {
        sb.append(Util.getPhoneNumber());
        sb.append(MessageFormat.MESSAGE_SEPARATOR);
    }

    private static void appendRawMessage(StringBuilder sb, MessageTypeToServer messageType, List<String> params) {
        if(messageType == MessageTypeToServer.UNKNOWN) {
            Log.e(LOG_TAG, "Tried to build a message with unknown message type.");
            return;
        }

        sb.append(messageType.getID());

        if(params != null) {
            boolean any = false;

            for(String param : params) {
                if(any)
                    sb.append(MessageFormat.ENTRY_SEPARATOR);

                sb.append(param);
                any = true;
            }
        }
    }
}
