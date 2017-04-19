package smartloc.driver.communication;

import android.util.Log;
import android.webkit.WebView;

import java.util.ArrayList;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.activities.WebViewActivity;
import smartloc.driver.order.entries.Entry;
import smartloc.driver.order.entries.Loading;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.activities.TextMessagesActivity;
import smartloc.driver.order.Order;
import smartloc.driver.order.OrderUtility;
import smartloc.driver.order.Status;
import smartloc.driver.textMessages.TextMessage;
import smartloc.driver.textMessages.TextMessageUtility;

class ReceivedPacketInterpreter {
    //Constants
    private static final String LOG_TAG = "ReceivedPacketInterpreter";

    static void receivedConfirmedTextMessageReception(long timestamp, int textMessageID) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        for(TextMessage message : messages) {
            if( message.getTextMessageIDAssignedByMe() == textMessageID ) {
                message.setReceivedTimestampSeconds(timestamp);

                data.setTextMessages(messages);
                WebViewActivity.rebuildMessagesViewInActiveActivity(TextMessagesActivity.class);

                return;
            }
        }

        Log.e(LOG_TAG, "Could not find text message of ID " + textMessageID);
    }

    static void receivedConfirmedTextMessageView(long timestamp, int textMessageID) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        for(TextMessage message : messages) {
            if( message.getTextMessageIDAssignedByMe() == textMessageID ) {
                message.setViewedTimestampSeconds(timestamp);

                data.setTextMessages(messages);
                WebViewActivity.rebuildMessagesViewInActiveActivity(TextMessagesActivity.class);

                return;
            }
        }

        Log.e(LOG_TAG, "Could not find text message of ID " + textMessageID);
    }

    static void receivedTextMessage(int textMessageID, long timestamp, String sender, String text) {
        if( TextMessageUtility.textMessageExistsSentFromServer(textMessageID) )
            return; // just don't do anything if we already have it

        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        TextMessage newMessage = new TextMessage(text, true);
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(timestamp);
        newMessage.setReceivedTimestampSeconds(System.currentTimeMillis() / 1000);

        messages.add(newMessage);
        data.setTextMessages(messages);

        WebViewActivity.rebuildMessagesViewInActiveActivity(TextMessagesActivity.class);
    }

    static void receivedOrder(int revision, String orderID, String trailorType, String cargo, String loadingRefNo, String extraInfo) {
        if( OrderUtility.orderExists(revision) )
            return; // just don't do anything if we already have it

        PersistentData data = Main.getInstance().getPersistentData();
        Set<Order> orders = data.getOrders();

        Order newOrder = new Order(revision, orderID, Status.CURRENT, trailorType, cargo, loadingRefNo, extraInfo, new ArrayList<Loading>());

        orders.add(newOrder);
        data.setOrders(orders);
    }
}
