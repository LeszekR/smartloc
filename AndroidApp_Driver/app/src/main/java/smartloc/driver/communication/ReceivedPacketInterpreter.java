package smartloc.driver.communication;

import android.util.Log;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.activities.AllOrdersActivity;
import smartloc.driver.activities.CurrentOrderActivity;
import smartloc.driver.activities.TextMessagesActivity;
import smartloc.driver.activities.WebViewActivity;
import smartloc.driver.order.Order;
import smartloc.driver.order.OrderUtility;
import smartloc.driver.order.Status;
import smartloc.driver.order.entries.BorderCustoms;
import smartloc.driver.order.entries.Entry;
import smartloc.driver.order.entries.FinalCustoms;
import smartloc.driver.order.entries.Loading;
import smartloc.driver.order.entries.Unloading;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.textMessages.TextMessage;
import smartloc.driver.textMessages.TextMessageUtility;

class ReceivedPacketInterpreter {
    //Constants
    private static final String LOG_TAG = "ReceivedPacketInterpret";

    static void receivedConfirmedTextMessageReception(long timestamp, int textMessageID) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        for (TextMessage message : messages) {
            if (message.getTextMessageIDAssignedByMe() == textMessageID) {
                message.setReceivedTimestampSeconds(timestamp);

                data.setTextMessages(messages);
                WebViewActivity.rebuildWebViewInActiveActivity(TextMessagesActivity.class);

                return;
            }
        }

        Log.e(LOG_TAG, "Could not find text message of ID " + textMessageID);
    }

    static void receivedConfirmedTextMessageView(long timestamp, int textMessageID) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        for (TextMessage message : messages) {
            if (message.getTextMessageIDAssignedByMe() == textMessageID) {
                message.setViewedTimestampSeconds(timestamp);

                data.setTextMessages(messages);
                WebViewActivity.rebuildWebViewInActiveActivity(TextMessagesActivity.class);

                return;
            }
        }

        Log.e(LOG_TAG, "Could not find text message of ID " + textMessageID);
    }

    static void receivedTextMessage(int textMessageID, long timestamp, String sender, String text) {
        if (TextMessageUtility.textMessageExistsSentFromServer(textMessageID))
            return; // just don't do anything if we already have it

        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        TextMessage newMessage = new TextMessage(text, true);
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(timestamp);
        newMessage.setReceivedTimestampSeconds(System.currentTimeMillis() / 1000);

        messages.add(newMessage);
        data.setTextMessages(messages);

        // send confirmation
        Main.getInstance().getSender().sendConfirmedTextMessageReception(textMessageID);

        WebViewActivity.rebuildWebViewInActiveActivity(TextMessagesActivity.class);
    }

    static void receivedOrder(List<String> vars) {
        int revision = Integer.valueOf(vars.get(0));

        if (OrderUtility.orderExists(revision))
            return; // just don't do anything if we already have it

        String orderID = vars.get(1);
        String trailorType = vars.get(2);
        String cargo = vars.get(3);
        String loadingRefNo = vars.get(4);
        String extraInfo = vars.get(5);

        List<Entry> entries = new ArrayList<>();

        int loadingsCount = Integer.valueOf(vars.get(6));
        int curIndex = 7;

        DateFormat dateFormat = new SimpleDateFormat("yyyy-mm-dd HH:MM:SS");

        for (int i = 0; i < loadingsCount; i++) {
            Date startDate = null;
            try {
                startDate = dateFormat.parse(vars.get(curIndex));
            } catch (ParseException e) {
                startDate = null;
                e.printStackTrace();
            }
            curIndex++;

            Date endDate = null;
            try {
                endDate = dateFormat.parse(vars.get(curIndex));
            } catch (ParseException e) {
                endDate = null;
                e.printStackTrace();
            }
            curIndex++;

            String company = vars.get(curIndex);
            curIndex++;
            String city = vars.get(curIndex);
            curIndex++;
            String code1 = vars.get(curIndex);
            curIndex++;
            String code2 = vars.get(curIndex);
            curIndex++;
            String street = vars.get(curIndex);
            curIndex++;
            String houseNumber = vars.get(curIndex);
            curIndex++;
            String apartmentNumber = vars.get(curIndex);
            curIndex++;
            float longitude = Float.valueOf(vars.get(curIndex));
            curIndex++;
            float latitude = Float.valueOf(vars.get(curIndex));
            curIndex++;

            entries.add(new Loading(startDate,
                    true,
                    endDate,
                    true,
                    company,
                    city,
                    code1,
                    code2,
                    street,
                    houseNumber,
                    apartmentNumber,
                    latitude,
                    longitude));
        }

        int unloadingsCount = Integer.valueOf(vars.get(curIndex));
        curIndex++;

        for (int i = 0; i < unloadingsCount; i++) {
            Date startDate = null;
            try {
                startDate = dateFormat.parse(vars.get(curIndex));
            } catch (ParseException e) {
                startDate = null;
                e.printStackTrace();
            }
            curIndex++;

            Date endDate = null;
            try {
                endDate = dateFormat.parse(vars.get(curIndex));
            } catch (ParseException e) {
                endDate = null;
                e.printStackTrace();
            }
            curIndex++;

            String company = vars.get(curIndex);
            curIndex++;
            String city = vars.get(curIndex);
            curIndex++;
            String code1 = vars.get(curIndex);
            curIndex++;
            String code2 = vars.get(curIndex);
            curIndex++;
            String street = vars.get(curIndex);
            curIndex++;
            String houseNumber = vars.get(curIndex);
            curIndex++;
            String apartmentNumber = vars.get(curIndex);
            curIndex++;
            float longitude = Float.valueOf(vars.get(curIndex));
            curIndex++;
            float latitude = Float.valueOf(vars.get(curIndex));
            curIndex++;

            // TODO: Not all fields are sent

            /*int ferryCount = Integer.valueOf(vars.get(curIndex));
            curIndex++;
            String port = vars.get(curIndex);
            curIndex++;
            String targetPort = vars.get(curIndex);
            curIndex++;
            String shipowner = vars.get(curIndex);
            curIndex++;
            long departureDate = Long.valueOf(curIndex);
            curIndex++;*/

            entries.add(new Unloading(startDate,
                    true,
                    endDate,
                    true,
                    company,
                    city,
                    code1,
                    code2,
                    street,
                    houseNumber,
                    apartmentNumber,
                    latitude,
                    longitude,
                    0,//ferryCount,
                    "",//port,
                    "",//targetPort,
                    "",//shipowner,
                    null//new Date(departureDate)
                    ));
        }

        int borderCustomsCount = 0;//Integer.valueOf(vars.get(curIndex)); TODO: not sent
        curIndex++;

        for (int i = 0; i < borderCustomsCount; i++) {
            long startDate = Long.valueOf(vars.get(curIndex));
            curIndex++;
            long endDate = Long.valueOf(vars.get(curIndex));
            curIndex++;
            String company = vars.get(curIndex);
            curIndex++;
            String city = vars.get(curIndex);
            curIndex++;
            String code1 = vars.get(curIndex);
            curIndex++;
            String code2 = vars.get(curIndex);
            curIndex++;
            String street = vars.get(curIndex);
            curIndex++;
            String houseNumber = vars.get(curIndex);
            curIndex++;
            String apartmentNumber = vars.get(curIndex);
            curIndex++;
            float longitude = Float.valueOf(vars.get(curIndex));
            curIndex++;
            float latitude = Float.valueOf(vars.get(curIndex));
            curIndex++;

            entries.add(new BorderCustoms(new Date(startDate),
                    true,
                    new Date(endDate),
                    true,
                    company,
                    city,
                    code1,
                    code2,
                    street,
                    houseNumber,
                    apartmentNumber,
                    latitude,
                    longitude));
        }

        int finalCustomsCount = 0;// Integer.valueOf(vars.get(curIndex)); Not sent
        curIndex++;

        for (int i = 0; i < finalCustomsCount; i++) {
            long startDate = Long.valueOf(vars.get(curIndex));
            curIndex++;
            long endDate = Long.valueOf(vars.get(curIndex));
            curIndex++;
            String company = vars.get(curIndex);
            curIndex++;
            String city = vars.get(curIndex);
            curIndex++;
            String code1 = vars.get(curIndex);
            curIndex++;
            String code2 = vars.get(curIndex);
            curIndex++;
            String street = vars.get(curIndex);
            curIndex++;
            String houseNumber = vars.get(curIndex);
            curIndex++;
            String apartmentNumber = vars.get(curIndex);
            curIndex++;
            float longitude = Float.valueOf(vars.get(curIndex));
            curIndex++;
            float latitude = Float.valueOf(vars.get(curIndex));
            curIndex++;

            entries.add(new FinalCustoms(new Date(startDate),
                    true,
                    new Date(endDate),
                    true,
                    company,
                    city,
                    code1,
                    code2,
                    street,
                    houseNumber,
                    apartmentNumber,
                    latitude,
                    longitude));
        }

        //Add
        {
            PersistentData data = Main.getInstance().getPersistentData();
            Set<Order> orders = data.getOrders();

            Order newOrder = new Order(revision,
                    orderID,
                    Status.CURRENT,
                    trailorType,
                    cargo,
                    loadingRefNo,
                    extraInfo,
                    entries);

            orders.add(newOrder);
            data.setOrders(orders);

            WebViewActivity.rebuildWebViewInActiveActivity(AllOrdersActivity.class);
            WebViewActivity.rebuildWebViewInActiveActivity(CurrentOrderActivity.class);
        }
    }

    static void receivedActivation(String password, String lastMessageID) {
        PersistentData persistentData = Main.getInstance().getPersistentData();

        // already active, we can't set lastMessageID because it can be outdated
        if( persistentData.getPassword() != null )
            return;

        persistentData.setPassword(password);
        persistentData.setEverHadPassword(true);
        persistentData.setNextTextMessageID(Integer.valueOf(lastMessageID) + 1);
    }
}
