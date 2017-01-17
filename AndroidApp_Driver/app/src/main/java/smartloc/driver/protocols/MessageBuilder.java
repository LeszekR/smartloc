package smartloc.driver.protocols;

import android.util.Pair;

import java.util.Vector;

import smartloc.driver.Util;

public class MessageBuilder {
    public static String buildSingle(MessageTypeToServer messageType, Vector<String> params) {
        StringBuilder sb = new StringBuilder();

        appendHeader(sb);
        appendRawMessage(sb, messageType, params);

        return sb.toString();
    }

    public static String buildSingle(MessageTypeToServer messageType, String... params) {
        Vector<String> paramsVector = new Vector<String>();

        for(String param : params) {
            paramsVector.add(param);
        }

        return buildSingle(messageType, paramsVector);
    }

    public static String buildMany(Vector<Pair<MessageTypeToServer, Vector<String>>> messages) {
        StringBuilder sb = new StringBuilder();

        appendHeader(sb);

        boolean any = false;

        for(Pair<MessageTypeToServer, Vector<String>> message : messages) {
            if(any)
                sb.append(MessageFormat.MessageSeparator);

            appendRawMessage(sb, message.first, message.second);
            any = true;
        }

        return sb.toString();
    }

    private static void appendHeader(StringBuilder sb) {
        sb.append(Util.getPhoneNumber());
        sb.append(MessageFormat.MessageSeparator);
    }

    private static void appendRawMessage(StringBuilder sb, MessageTypeToServer messageType, Vector<String> params) {
        sb.append(messageType.getID());

        if(params != null) {
            boolean any = false;

            for(String param : params) {
                if(any)
                    sb.append(MessageFormat.EntrySeparator);

                sb.append(param);
                any = true;
            }
        }
    }
}
