package smartloc.driver.communication;

import android.util.Log;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.PersistentData;
import smartloc.driver.activities.TextMessagesActivity;
import smartloc.driver.textMessages.TextMessage;
import smartloc.driver.textMessages.TextMessageUtility;

class ReceivedPacketWorker {
    //Constants
    private static final String LOG_TAG = "ReceivedPacketWorker";

    static void receivedConfirmedReception(long timestamp, int messageID) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        for(TextMessage message : messages) {
            if( message.getPacketIDAssignedByMe() == messageID ) {
                message.setReceivedTimestampSeconds(timestamp);

                data.setTextMessages(messages);
                TextMessagesActivity.rebuildMessagesViewInActiveActivity();

                return;
            }
        }

        Log.e(LOG_TAG, "Could not find message of ID " + messageID);
    }

    static void receivedConfirmedView(long timestamp, int messageID) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        for(TextMessage message : messages) {
            if( message.getPacketIDAssignedByMe() == messageID ) {
                message.setViewedTimestampSeconds(timestamp);

                data.setTextMessages(messages);
                TextMessagesActivity.rebuildMessagesViewInActiveActivity();

                return;
            }
        }

        Log.e(LOG_TAG, "Could not find message of ID " + messageID);
    }

    static void receivedTextMessage(int messageID, long timestamp, String sender, String text) {
        if( TextMessageUtility.messageExistsSentFromServer(messageID) )
            return; // just don't do anything if we already have it

        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        TextMessage newMessage = new TextMessage(text, true);
        newMessage.setPacketID(messageID);
        newMessage.setSentTimestampSeconds(timestamp);
        newMessage.setReceivedTimestampSeconds(System.currentTimeMillis() / 1000);

        messages.add(newMessage);
        data.setTextMessages(messages);

        TextMessagesActivity.rebuildMessagesViewInActiveActivity();
    }
}
