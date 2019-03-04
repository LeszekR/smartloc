package smartloc.truckPhone.persistentData;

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

import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.communication.packet.Packet;
import smartloc.truckPhone.communication.sendReceive.rawNetwork.LastNetworkRequestStatus;
import smartloc.truckPhone.order.Order;
import smartloc.truckPhone.textMessages.TextMessage;


//==================================================================================================
public class PersistentData {

    //Constants
//    private static final String SHARED_PREFERENCES_NAME = "smartloc.truckPhone";
//    private static final String TRACKING = "tracking";
//    private static final String FIRST_RUN = "firstRun";
//    private static final String RODO_AGREEMENT = "rodoAgreement";
//    private static final String FIRST_TIME_ASKING_PERMISSIONS = "firstTimeAskingPermissions";
//    private static final String NEXT_INTERNAL_PACKET_ID = "nextInternalPacketID";
//    private static final String NEXT_TEXT_MESSAGE_ID = "nextTextMessageID";
//    private static final String TEXT_MESSAGES = "textMessages";
//    private static final String TEXT_MESSAGES_PHOTOS = "textMessagesPhotos";
//    private static final String PASSWORD = "password";
//    private static final String PACKETS_TO_SEND = "packetsToSend";
//    private static final String ORDERS = "orders";
//    private static final String LAST_NETWORK_REQUEST_STATUS = "lastNetworkRequestStatus";
//    private static final String PHONE_NUMBER = "phoneNumber";
//    private static final String EVER_HAD_PASSWORD = "everHadPassword";
//    private static final String TRACKING_AUTO_ACTIVATOR_DATE = "trackingAutoActivatorDate";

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
    private static final String SHARED_PREFERENCES_NAME = "smartloc.truckPhone";
    private static final String TEXT_MESSAGES = "textMessages";
    private static final String TEXT_MESSAGES_PHOTOS = "textMessagesPhotos";
    private static final String TRACKING = "tracking";
    private static final String TRACKING_AUTO_ACTIVATOR_DATE = "trackingAutoActivatorDate";

    //Data
    private SharedPreferences sharedPreferences;
    private PersistentDataJsonEntry<Set<TextMessage>> textMessagesData;
    private PersistentDataJsonEntry<Map<Integer, String>> textMessagesPhotos;
    private PersistentDataJsonEntry<Set<Packet>> packetsToSendData;
    private PersistentDataJsonEntry<Set<Order>> ordersData;
    private PersistentDataJsonEntry<LastNetworkRequestStatus> lastNetworkRequestStatusData;


    // CONSTRUCTOR
    //==============================================================================================
    public PersistentData() {
        sharedPreferences = Main.getInstance().getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);

        textMessagesData = new PersistentDataJsonEntry<Set<TextMessage>>(TEXT_MESSAGES, sharedPreferences, new HashSet<TextMessage>(), new TypeToken<Set<TextMessage>>() {}.getType());
        textMessagesPhotos = new PersistentDataJsonEntry<Map<Integer, String>>(TEXT_MESSAGES_PHOTOS, sharedPreferences, new HashMap<Integer, String>(), new TypeToken<Map<Integer, String>>() {}.getType());
        packetsToSendData = new PersistentDataJsonEntry<Set<Packet>>(PACKETS_TO_SEND, sharedPreferences, new HashSet<Packet>(), new TypeToken<Set<Packet>>() {}.getType());
        ordersData = new PersistentDataJsonEntry<Set<Order>>(ORDERS, sharedPreferences, new HashSet<Order>(), new TypeToken<Set<Order>>() {}.getType());
        lastNetworkRequestStatusData = new PersistentDataJsonEntry<>(LAST_NETWORK_REQUEST_STATUS, sharedPreferences, null, new TypeToken<LastNetworkRequestStatus>() {}.getType());
    }


    // GETTERS & SETTERS ETC.
    //==============================================================================================
    public boolean isTrackingEnabled() {
        return sharedPreferences.getBoolean(TRACKING, false);
    }
    //----------------------------------------------------------------------------------------------
    public void setTrackingEnabled(boolean value) {
        sharedPreferences.edit().putBoolean(TRACKING, value).apply();
    }


    //----------------------------------------------------------------------------------------------
    public boolean isFirstRun() {
        return sharedPreferences.getBoolean(FIRST_RUN, true);
    }
    //----------------------------------------------------------------------------------------------
    public void setFirstRun(boolean value) {
        sharedPreferences.edit().putBoolean(FIRST_RUN, value).apply();
    }

    public boolean isRodoAccepted() {
        return sharedPreferences.getBoolean(RODO_AGREEMENT, false);
    }

    public void setRodoAccepted(boolean value) {
        sharedPreferences.edit().putBoolean(RODO_AGREEMENT, value).apply();
    }

    public boolean isFirsTimeAskingPermissions() {
        return sharedPreferences.getBoolean(FIRST_TIME_ASKING_PERMISSIONS, true);
    }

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
}
