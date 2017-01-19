package smartloc.driver;

import android.content.Context;
import android.content.SharedPreferences;

public class PersistentData {
    //Data
    private SharedPreferences sharedPreferences;

    //Constants
    private static final String SHARED_PREFERENCES_NAME = "smartloc.driver";
    private static final String TRACKING = "tracking";
    private static final String FIRST_RUN = "firstRun";
    private static final String POSITIONS = "positions";
    private static final String NEXT_MESSAGE_ID = "nextMessageID";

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

    public String getPositions() {
        return sharedPreferences.getString(POSITIONS, "");
    }

    public void setPositions(String json) {
        sharedPreferences.edit().putString(POSITIONS, json).apply();
    }

    public int takeNextMessageID() {
        int ID = sharedPreferences.getInt(NEXT_MESSAGE_ID, 0);
        sharedPreferences.edit().putInt(NEXT_MESSAGE_ID, ID + 1);
        return ID;
    }
}
