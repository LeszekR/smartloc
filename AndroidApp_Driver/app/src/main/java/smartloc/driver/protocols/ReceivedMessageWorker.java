package smartloc.driver.protocols;

import android.util.Log;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.PersistentData;
import smartloc.driver.messages.Message;
import smartloc.driver.messages.MessageUtility;

public class ReceivedMessageWorker {
    //Constants
    private static final String LOG_TAG = "ReceivedMessageWorker";

    public static void receivedConfirmedReception(long timestamp, int messageID) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<Message> messages = data.getMessages();

        for(Message message : messages) {
            if( message.getIDAssignedByMe() == messageID ) {
                message.setReceivedTimestampSeconds(timestamp);

                data.setMessages(messages);
                MessageUtility.rebuildMessagesActivityMessagesView();

                return;
            }
        }

        Log.e(LOG_TAG, "Could not find message of ID " + messageID);
    }

    public static void receivedConfirmedView(long timestamp, int messageID) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<Message> messages = data.getMessages();

        for(Message message : messages) {
            if( message.getIDAssignedByMe() == messageID ) {
                message.setViewedTimestampSeconds(timestamp);

                data.setMessages(messages);
                MessageUtility.rebuildMessagesActivityMessagesView();

                return;
            }
        }

        Log.e(LOG_TAG, "Could not find message of ID " + messageID);
    }

    public static void receivedTextMessage(int messageID, long timestamp, String sender, String text) {
        if( MessageUtility.messageExistsSentFromServer(messageID) )
            return; // just don't do anything if we already have it

        PersistentData data = Main.getInstance().getPersistentData();
        Set<Message> messages = data.getMessages();

        Message newMessage = new Message(text, true);
        newMessage.setID(messageID);
        newMessage.setSentTimestampSeconds(timestamp);
        newMessage.setReceivedTimestampSeconds(System.currentTimeMillis() / 1000);

        messages.add(newMessage);
        data.setMessages(messages);

        MessageUtility.rebuildMessagesActivityMessagesView();
    }
}
