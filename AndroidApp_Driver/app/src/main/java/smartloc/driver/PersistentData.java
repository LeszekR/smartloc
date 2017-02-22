package smartloc.driver;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

import smartloc.driver.communication.Packet;
import smartloc.driver.order.Order;
import smartloc.driver.textMessages.TextMessage;
import smartloc.driver.tracking.Position;

public class PersistentData {
    //Data
    private SharedPreferences sharedPreferences;

    //Constants
    private static final String SHARED_PREFERENCES_NAME = "smartloc.driver";
    private static final String TRACKING = "tracking";
    private static final String FIRST_RUN = "firstRun";
    private static final String POSITIONS = "positions";
    private static final String NEXT_INTERNAL_PACKET_ID = "nextInternalPacketID";
    private static final String NEXT_TEXT_MESSAGE_ID = "nextTextMessageID";
    private static final String TEXT_MESSAGES = "textMessages";
    private static final String PASSWORD = "password";
    private static final String PACKETS_TO_SEND = "packetsToSend";
    private static final String ORDERS = "orders";

    public PersistentData() {
        sharedPreferences = Main.getInstance().getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public boolean trackingEnabled() {
        return sharedPreferences.getBoolean(TRACKING, false);
    }

    public void setTrackingEnabled(boolean value) {
        sharedPreferences.edit().putBoolean(TRACKING, value).apply();
    }

    public boolean isFirstRun() {
        return sharedPreferences.getBoolean(FIRST_RUN, true);
    }

    public void setFirstRun(boolean value) {
        sharedPreferences.edit().putBoolean(FIRST_RUN, value).apply();
    }

    public Set<Position> getPositions() {
        Gson gson = new Gson();
        String json = sharedPreferences.getString(POSITIONS, "");

        if (json.isEmpty())
            return new HashSet<>();
        else {
            Type setType = new TypeToken<Set<Position>>() {}.getType();
            return gson.fromJson(json, setType);
        }
    }

    public void setPositions(Set<Position> positions) {
        Gson gson = new Gson();
        Type setType = new TypeToken<Set<Position>>() {}.getType();
        String json = gson.toJson(positions, setType);

        sharedPreferences.edit().putString(POSITIONS, json).apply();
    }

    public String getPassword() {
        return sharedPreferences.getString(PASSWORD, null);
    }

    public void setPassword(String password) {
        sharedPreferences.edit().putString(PASSWORD, password).apply();
    }

    public int takeNextTextMessageID() {
        int ID = peekAtNextTextMessageID();

        // increment only if this was a valid ID (not -1)
        if (ID >= 0)
            sharedPreferences.edit().putInt(NEXT_TEXT_MESSAGE_ID, ID + 1).apply();

        return ID;
    }

    public int peekAtNextTextMessageID() {
        return sharedPreferences.getInt(NEXT_TEXT_MESSAGE_ID, 0); //TODO: change default to -1
    }

    public void setNextTextMessageID(int ID) {
        sharedPreferences.edit().putInt(NEXT_TEXT_MESSAGE_ID, ID).apply();
    }

    public int takeNextInternalPacketID() {
        int ID = peekAtNextInternalPacketID();
        sharedPreferences.edit().putInt(NEXT_INTERNAL_PACKET_ID, ID + 1).apply();
        return ID;
    }

    public int peekAtNextInternalPacketID() {
        return sharedPreferences.getInt(NEXT_INTERNAL_PACKET_ID, 0);
    }

    public boolean accountConfirmed() {
        return getPassword() != null && peekAtNextTextMessageID() >= 0;
    }

    public Set<TextMessage> getTextMessages() {
        Gson gson = new Gson();
        String json = sharedPreferences.getString(TEXT_MESSAGES, "");

        if (json.isEmpty())
            return new HashSet<>();
        else {
            Type setType = new TypeToken<Set<TextMessage>>() {}.getType();
            return gson.fromJson(json, setType);
        }
    }

    public void setTextMessages(Set<TextMessage> messages) {
        Gson gson = new Gson();
        Type setType = new TypeToken<Set<TextMessage>>() {}.getType();
        String json = gson.toJson(messages, setType);

        sharedPreferences.edit().putString(TEXT_MESSAGES, json).apply();
    }

    public Set<Packet> getPacketsToSend() {
        Gson gson = new Gson();
        String json = sharedPreferences.getString(PACKETS_TO_SEND, "");

        if (json.isEmpty())
            return new HashSet<>();
        else {
            Type setType = new TypeToken<Set<Packet>>() {}.getType();
            return gson.fromJson(json, setType);
        }
    }

    public void setPacketsToSend(Set<Packet> packets) {
        Gson gson = new Gson();
        Type setType = new TypeToken<Set<Packet>>() {}.getType();
        String json = gson.toJson(packets, setType);

        sharedPreferences.edit().putString(PACKETS_TO_SEND, json).apply();
    }

    public Set<Order> getOrders() {
        Gson gson = new Gson();
        String json = sharedPreferences.getString(ORDERS, "");

        if (json.isEmpty())
            return new HashSet<>();
        else {
            Type setType = new TypeToken<Set<Order>>() {}.getType();
            return gson.fromJson(json, setType);
        }
    }

    public void setOrders(Set<Order> orders) {
        Gson gson = new Gson();
        Type setType = new TypeToken<Set<Order>>() {}.getType();
        String json = gson.toJson(orders, setType);

        sharedPreferences.edit().putString(ORDERS, json).apply();
    }
}
