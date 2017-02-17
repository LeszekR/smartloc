package smartloc.driver;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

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
    private static final String NEXT_PACKET_ID = "nextPacketID";
    private static final String TEXT_MESSAGES = "textMessages";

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
            Type myLocationSetType = new TypeToken<Set<Position>>() { }.getType();
            return gson.fromJson(json, myLocationSetType);
        }
    }

    public void setPositions(Set<Position> positions) {
        Gson gson = new Gson();
        Type myLocationSetType = new TypeToken<Set<Position>>() {}.getType();
        String json = gson.toJson(positions, myLocationSetType);

        sharedPreferences.edit().putString(POSITIONS, json).apply();
    }

    public boolean canTakeNextPacketID() {
        int ID = sharedPreferences.getInt(NEXT_PACKET_ID, -1);
        return ID >= 0;
    }

    public int takeNextPacketID() {
        int ID = sharedPreferences.getInt(NEXT_PACKET_ID, -1);

        //TODO: uncomment
        //if(ID == -1)
            //throw new RuntimeException("Can't take next packet ID because we don't know which one to use yet.");

        sharedPreferences.edit().putInt(NEXT_PACKET_ID, ID + 1);
        return ID;
    }

    public Set<TextMessage> getTextMessages() {
        Gson gson = new Gson();
        String json = sharedPreferences.getString(TEXT_MESSAGES, "");

        if (json.isEmpty())
            return new HashSet<>();
        else {
            Type myLocationSetType = new TypeToken<Set<TextMessage>>() { }.getType();
            return gson.fromJson(json, myLocationSetType);
        }
    }

    public void setTextMessages(Set<TextMessage> messages) {
        Gson gson = new Gson();
        Type myLocationSetType = new TypeToken<Set<TextMessage>>() {}.getType();
        String json = gson.toJson(messages, myLocationSetType);

        sharedPreferences.edit().putString(TEXT_MESSAGES, json).apply();
    }
}
