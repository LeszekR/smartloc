package smartloc.driver.textMessages;

import android.util.Log;
import android.webkit.WebView;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.activities.TextMessagesActivity;
import smartloc.driver.activities.WebViewActivity;
import smartloc.driver.persistentData.PersistentData;

public class TextMessageUtility {
    //Constants
    private static final String LOG_TAG = "TextMessageUtility";

    public static boolean textMessageExistsSentFromServer(int textMessageID) {
        Set<TextMessage> messages = Main.getInstance().getPersistentData().getTextMessages();

        for (TextMessage message : messages) {
            if (message.getTextMessageIDAssignedByServer() == textMessageID)
                return true;
        }

        return false;
    }

    public static boolean textMessageExistsSentToServer(int textMessageID) {
        Set<TextMessage> messages = Main.getInstance().getPersistentData().getTextMessages();

        for (TextMessage message : messages) {
            if (message.getTextMessageIDAssignedByMe() == textMessageID)
                return true;
        }

        return false;
    }

    public static void sendAndRegister(String message) {
        int textMessageID = Main.getInstance().getPersistentData().takeNextTextMessageID();

        if (textMessageID < 0) {
            Log.e(LOG_TAG, "Can't send text message because next textMessageID is unknown.");
            return;
        }

        Main.getInstance().getSender().sendTextMessage(message, textMessageID);

        PersistentData data = Main.getInstance().getPersistentData();

        TextMessage newMessage = new TextMessage(message, false);
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(System.currentTimeMillis() / 1000);

        Set<TextMessage> messages = data.getTextMessages();
        messages.add(newMessage);
        data.setTextMessages(messages);

        WebViewActivity.rebuildWebViewInCurrentActivity(TextMessagesActivity.class);
    }
}
