package smartloc.truckPhone.main.model.storage;

import android.content.Context;
import android.content.SharedPreferences;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.google.gson.reflect.TypeToken;

import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.packet.Packet;
import smartloc.truckPhone.netGsmComm.sendReceive.sendReceiveRaw.rawNetwork.LastNetworkRequestStatus;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.messages.model.TextMessage;


//==================================================================================================
public class Storage {

    //Constants
    private static final String SHARED_PREFERENCES_NAME = "smartloc.truckPhone";

    private static final String EVER_HAD_PASSWORD = "everHadPassword";
    private static final String FIRST_RUN = "firstRun";
    private static final String FIRST_TIME_ASKING_PERMISSIONS = "firstTimeAskingPermissions";
    private static final String LAST_NETWORK_REQUEST_STATUS = "lastNetworkRequestStatus";
    private static final String NEXT_INTERNAL_PACKET_ID = "nextInternalPacketID";
    private static final String NEXT_TEXT_MESSAGE_ID = "nextTextMessageID";
    private static final String ORDERS = "orders";
    private static final String PACKETS_TO_SEND = "packetsToSend";
    private static final String PASSWORD = "password";
    private static final String PHONE_NUMBER = "phoneNumber";
    private static final String RODO_AGREEMENT = "rodoAgreement";
    private static final String TEXT_MESSAGES = "messages";
    private static final String TEXT_MESSAGES_PHOTOS = "textMessagesPhotos";
    private static final String TRACKING = "tracking";
    private static final String TRACKING_AUTO_ACTIVATOR_DATE = "trackingAutoActivatorDate";
    private static final String FIREBASE_INSTANCE_ID = "firebaseInstanceId";

    //Data
    private SharedPreferences sharedPreferences;
    private StorageJsonEntry<Set<TextMessage>> textMessagesData;
    private StorageJsonEntry<Map<Integer, String>> textMessagesPhotos;
    private StorageJsonEntry<Set<Packet>> packetsToSendData;
    private StorageJsonEntry<Set<Order>> ordersData;
    private StorageJsonEntry<LastNetworkRequestStatus> lastNetworkRequestStatusData;


    // CONSTRUCTOR
    //==============================================================================================
    public Storage() {
        sharedPreferences = Main.getInstance().getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);

        textMessagesData = new StorageJsonEntry<Set<TextMessage>>(TEXT_MESSAGES, sharedPreferences, new HashSet<TextMessage>(), new TypeToken<Set<TextMessage>>() {}.getType());
        textMessagesPhotos = new StorageJsonEntry<Map<Integer, String>>(TEXT_MESSAGES_PHOTOS, sharedPreferences, new HashMap<Integer, String>(), new TypeToken<Map<Integer, String>>() {}.getType());
        packetsToSendData = new StorageJsonEntry<Set<Packet>>(PACKETS_TO_SEND, sharedPreferences, new HashSet<Packet>(), new TypeToken<Set<Packet>>() {}.getType());
        ordersData = new StorageJsonEntry<Set<Order>>(ORDERS, sharedPreferences, new HashSet<Order>(), new TypeToken<Set<Order>>() {}.getType());
        lastNetworkRequestStatusData = new StorageJsonEntry<>(LAST_NETWORK_REQUEST_STATUS, sharedPreferences, null, new TypeToken<LastNetworkRequestStatus>() {}.getType());
    }


    // GETTERS & SETTERS ETC.
    //==============================================================================================
    public String getFirebaseInstanceId() {
        return sharedPreferences.getString(FIREBASE_INSTANCE_ID, null);
    }
    //----------------------------------------------------------------------------------------------
    public void setFirebaseInstanceId(String firebaseInstanceId) {
        sharedPreferences.edit().putString(FIREBASE_INSTANCE_ID, firebaseInstanceId).apply();
    }


    //----------------------------------------------------------------------------------------------
    public boolean isTrackingEnabled() {
        return sharedPreferences.getBoolean(TRACKING, false);
    }
    //----------------------------------------------------------------------------------------------
    public void setTrackingEnabled(boolean value) {
        sharedPreferences.edit().putBoolean(TRACKING, value).apply();
    }


    //----------------------------------------------------------------------------------------------
    @Nullable
    public Date getTrackingAutoActivatorDate() {
        long value = sharedPreferences.getLong(TRACKING_AUTO_ACTIVATOR_DATE, Long.MIN_VALUE);
        return value != Long.MIN_VALUE ? new Date(value) : null;
    }
    //----------------------------------------------------------------------------------------------
    public void setTrackingAutoActivatorDate(@Nullable Date date) {
        long value = date != null ? date.getTime() : Long.MIN_VALUE;
        sharedPreferences.edit().putLong(TRACKING_AUTO_ACTIVATOR_DATE, value).apply();
    }


//    //----------------------------------------------------------------------------------------------
//    public boolean isFirstRun() {
//        return sharedPreferences.getBoolean(FIRST_RUN, true);
//    }
//    //----------------------------------------------------------------------------------------------
//    public void setFirstRun(boolean value) {
//        sharedPreferences.edit().putBoolean(FIRST_RUN, value).apply();
//    }


    //----------------------------------------------------------------------------------------------
    public boolean isRodoAccepted() {
        return sharedPreferences.getBoolean(RODO_AGREEMENT, false);
    }
    //----------------------------------------------------------------------------------------------
    public void setRodoAccepted(boolean value) {
        sharedPreferences.edit().putBoolean(RODO_AGREEMENT, value).apply();
    }


    //----------------------------------------------------------------------------------------------
    public boolean isFirsTimeAskingPermissions() {
        return sharedPreferences.getBoolean(FIRST_TIME_ASKING_PERMISSIONS, true);
    }
    //----------------------------------------------------------------------------------------------
    public void setFirstTimeAskingPermissions(boolean value) {
        sharedPreferences.edit().putBoolean(FIRST_TIME_ASKING_PERMISSIONS, value).apply();
    }


    //----------------------------------------------------------------------------------------------
    @Nullable
    public String getPassword() {
        return sharedPreferences.getString(PASSWORD, null);
    }
    //----------------------------------------------------------------------------------------------
    public void setPassword(String password) {
        sharedPreferences.edit().putString(PASSWORD, password).apply();
    }


    //----------------------------------------------------------------------------------------------
    public int takeNextTextMessageID() {
        int ID = peekAtNextTextMessageID();

        // increment only if this was a valid ID (not -1)
        if (ID >= 0)
            sharedPreferences.edit().putInt(NEXT_TEXT_MESSAGE_ID, ID + 1).apply();

        return ID;
    }
    //----------------------------------------------------------------------------------------------
    public int peekAtNextTextMessageID() {
        return sharedPreferences.getInt(NEXT_TEXT_MESSAGE_ID, -1);
    }
    //----------------------------------------------------------------------------------------------
    public void setNextTextMessageID(int ID) {
        sharedPreferences.edit().putInt(NEXT_TEXT_MESSAGE_ID, ID).apply();
    }


    //----------------------------------------------------------------------------------------------
    public int takeNextInternalPacketID() {
        int ID = peekAtNextInternalPacketID();
        sharedPreferences.edit().putInt(NEXT_INTERNAL_PACKET_ID, ID + 1).apply();
        return ID;
    }
    //----------------------------------------------------------------------------------------------
    private int peekAtNextInternalPacketID() {
        return sharedPreferences.getInt(NEXT_INTERNAL_PACKET_ID, 0);
    }


    //----------------------------------------------------------------------------------------------
    public Set<TextMessage> getTextMessages() {
        return textMessagesData.get();
    }
    //----------------------------------------------------------------------------------------------
    public void setTextMessages(Set<TextMessage> messages) {
        textMessagesData.set(messages);
    }


    //----------------------------------------------------------------------------------------------
    @Nullable
    public String getTextMessagePhoto(@NonNull TextMessage message) {
        return textMessagesPhotos.get().get(message.getUniqueTextMessageId());
    }
    //----------------------------------------------------------------------------------------------
    public void setTextMessagePhoto(@NonNull TextMessage message, @NonNull String photo){
        Map<Integer, String> textMessagesPhotosMap = textMessagesPhotos.get();

        textMessagesPhotosMap.put(message.getUniqueTextMessageId(), photo);

        textMessagesPhotos.set(textMessagesPhotosMap);
    }


    //----------------------------------------------------------------------------------------------
    public Set<Packet> getPacketsToSend() {
        return packetsToSendData.get();
    }
    //----------------------------------------------------------------------------------------------
    public void setPacketsToSend(Set<Packet> packets) {
        packetsToSendData.set(packets);
    }


    //----------------------------------------------------------------------------------------------
    public Set<Order> getOrders() {
        return ordersData.get();
    }
    //----------------------------------------------------------------------------------------------
    public void setOrders(Set<Order> orders) {
        ordersData.set(orders);
    }


    //----------------------------------------------------------------------------------------------
    public LastNetworkRequestStatus getLastNetworkRequestStatus() {
        return lastNetworkRequestStatusData.get();
    }
    //----------------------------------------------------------------------------------------------
    public void setLastNetworkRequestStatus(LastNetworkRequestStatus lastNetworkRequestStatus) {
        lastNetworkRequestStatusData.set(lastNetworkRequestStatus);
    }


    //----------------------------------------------------------------------------------------------
    @Nullable
    public String getPhoneNumber() {
        return sharedPreferences.getString(PHONE_NUMBER, null);
    }
    //----------------------------------------------------------------------------------------------
    public void setPhoneNumber(String phoneNumber) {
        sharedPreferences.edit().putString(PHONE_NUMBER, phoneNumber).apply();
    }


    //----------------------------------------------------------------------------------------------
    public boolean hasEverHadPassword() {
        return sharedPreferences.getBoolean(EVER_HAD_PASSWORD, false);
    }
    //----------------------------------------------------------------------------------------------
    public void setEverHadPassword(boolean value) {
        sharedPreferences.edit().putBoolean(EVER_HAD_PASSWORD, value).apply();
    }


    // ==============================================================================================

    // GEOFENCING
    // ----------------------------------------------------------------------------------------------
    // addGeofencing (geof) {
    // }

    // updGeofencing (geof) {
    // }

    // delGeofencing (geof) {
    // }

    // getGeofencingAll () {
    // }

    // setGeofencInside (geof, true | false) {
    // }

    // isGeofencInside (geof) {
    // }

    // setGeofencClose (true | false) {
    // }

    // getGeofencClose () {
    // }


    // ENABLING TRACKING
    // ----------------------------------------------------------------------------------------------
    // setTrackingEnabled (true | false) {
    // }

    // getTrackingEnabled () {
    // }


    // MESSAGES
    // ----------------------------------------------------------------------------------------------
    // addMsgToConversation (id) {
    // }

    // setMsgTimeRead (id) {
    // }

    // setMsgTimeReceived (id) {
    // }

    // getMessages (timeFrom, timeTo) {
    // }

    // delMsg (id) {
    // }


    // ORDERS
    // ----------------------------------------------------------------------------------------------
    // addOrder (orderData) {
    // }

    // updateOrder (orderData) {
    //     (model cancel = update only not change but cancel);
    // }

    // setOrderHasBeenRead (ord,  false | true) {
    // }

    // getOrderHasBeenRead (ord) {
    // }

    // setOrderFinished (ord) {
    // }

    // setOrdersTimeSpan () {
    // }

    // getOrdersTimeSpan () {
    // }

    // getOrdersAll (from, till) {
    //     return orders_found within date limits;
    // }

    // ----------------------------------------------------------------------------------------------
    // getCurrentOrders () {
    //     orders[] = THIS.getOrdersAll (now, 1 year back);
    //     currOrders [] = … pick only current ones …;
    //     return currOrders;
    // }


    // SERVER CONNECTION
    // ----------------------------------------------------------------------------------------------
    // setTimeServerLost (time) {
    // }

    // getTimeServerLost () {
    // }

    // setTimeServerSmsOnly (time) {
    // }

    // getTimeServerSmsOnly () {
    // }


    // REQUIREMENTS
    // ----------------------------------------------------------------------------------------------
    // getDontAskAgain (permission) {
    // }

    // setFirebaseId (id) {
    // }

    // getFirebaseId () {
    // }

    // setPassword (password) {
    // }

    // getPassword () {
    // }

    // setPhoneNo (phone) {
    // }

    // getPhoneNo () {
    // }

    // setRodoAccepted (true | false) {
    // }

    // getRodoAccepted () {
    // }


    // PACKETS TO SEND
    // ----------------------------------------------------------------------------------------------
    // addPacket () {
    // }

    // setSendNowMode (mode) {
    // }

    // getSendNowMode () {
    // }

    // …_delete_delivered_packets () {
    //     … already implemented;
    // }


    // MAIN-LOOP TASK TIMES
    // ----------------------------------------------------------------------------------------------
    // (… task Times init …) {
    //     HashMap <String,LocalDateTime> taskTimes;
    //     THIS.taskTimes.put(autostartTracking, 0);
    //     THIS.taskTimes.put(slowDownTracking, 0);
    //     THIS.taskTimes.put(trySendRouteViaNetwork, 0);
    //     THIS.taskTimes.put(sendOldPacketsNow, 0);
    //     THIS.taskTimes.put(reminder, 0);
    //     THIS.taskTimes.put(deleteOldMsgs, 0);
    //     THIS.taskTimes.put(geofencing, 0);
    // }

    // getTaskTime (taskName) {
    //     return THIS.taskTimes[taskName];
    // }

    // setTaskTime (taskName, tNext) {
    //     THIS.taskTimes[taskName] = tNext;
    // }


    // FAST TRACKING
    // ----------------------------------------------------------------------------------------------
    // setTimeFastTracking (time) {
    // }

    // getTimeFastTracking () {
    // }


    // GETTING FRESH-LOCATION
    // ----------------------------------------------------------------------------------------------
    // setWaitingForFreshLoc (true | false) {
    // }

    // getWaitingForFreshLoc () {
    // }
}
