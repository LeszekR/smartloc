package smartloc.driver.tracking.trackingService;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.util.Log;

import smartloc.driver.Main;
import smartloc.driver.tracking.trackingTools.LocationTracker;


/**
 * Reads the last known location from {@link LocationTracker} and records it in SharedPreferences.
 */
//==================================================================================================
public class LocationReadSave_receiver extends BroadcastReceiver {

    public static final String ACTION_PULSE_SERVER_ALARM = "smartloc.driver.ACTION_PULSE_SERVER_ALARM";
    private static final String LOG_TAG = "MyLocationSender";


    // BROADCAST RECEIVER
    //==============================================================================================
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(LOG_TAG, "onReceive: Received alarm.");
        scheduleCurrentLocationSending();
    }


    // PUBLIC
    //==============================================================================================
    /**
     * Records freshly received location in {@link 'SenderScheduler} for it to be later:
     * 1. appended to locations previously recorded there
     * 2. and later still - sent in one packet to SmartLoc server by {@link .tracking.LocationMonitorService.LocationSendService}.
     */
    public static void scheduleCurrentLocationSending() {
        Location location = getLocationToSend();
        if (location != null)
            Main.getInstance().getSender().schedulePosition(location);
    }

    //----------------------------------------------------------------------------------------------
    public static Location getLocationToSend() {
        Main main = Main.getInstance();

        // null if disabled, even if we could get the position
        if (!main.getPersistentData().trackingEnabled())
            return null;

        return main.getLocationTracker().getLocation();
    }
}
