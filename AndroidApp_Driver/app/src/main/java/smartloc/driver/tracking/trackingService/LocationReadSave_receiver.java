package smartloc.driver.tracking.trackingService;

import android.location.Location;

import smartloc.driver.communication.compression.CompressorTools;
import smartloc.driver.config.Config;
import smartloc.driver.main.Main;
import smartloc.driver.tracking.trackingTools.Position;
import smartloc.driver.tracking.trackingTools.LocationTracker;
import smartloc.driver.utils.Util;


/**
 * Reads the last known location from {@link LocationTracker} and records it in SharedPreferences.
 */
//==================================================================================================
//public class LocationReadSave_receiver extends BroadcastReceiver {
public class LocationReadSave_receiver {

    public static final String ACTION_PULSE_SERVER_ALARM = "smartloc.driver.ACTION_PULSE_SERVER_ALARM";
    private static final String LOG_TAG = "LocationReadSave_REC";

    // TODO: usunąć po testach
    //Data
    private int msToLocationReadSave;


//    // BROADCAST RECEIVER
//    //==============================================================================================
//    @Override
//    public void onReceive(Context context, Intent intent) {
////        MyLog.d(LOG_TAG, "LocationReadSave_REC");
//        saveCurrentLocation();
//    }


    // PUBLIC
    //==============================================================================================
    public void update() {
        msToLocationReadSave -= Config.UPDATE_DELTA_MS;
        if (msToLocationReadSave <= 0) {
            saveCurrentLocation();
            msToLocationReadSave = Config.MIN_MS_BETWEEN_LOCATION_READSAVE;
        }
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Records freshly received location in {@link 'Sender} for it to be later:
     * 1. appended to locations previously recorded there
     * 2. and later still - sent in one packet to SmartLoc server by {@link .tracking.LocationMonitorService.LocationSendService}.
     */
    public static void saveCurrentLocation() {
        Position position = getLocationForTracking();
//        MyLog.d(LOG_TAG, "NEW LOCATION: time: " + position.getTime() + ", lat: " + position.getLatitude() + ", lng: " + position.getLongitude());
        if (position != null)
            Main.getInstance().getScheduler().savePosition(position);
    }

    //----------------------------------------------------------------------------------------------
    public static Position getLocationForTracking() {
        return getLocation(true);
    }

    //----------------------------------------------------------------------------------------------
    public static Position getLocationForMessage() {

        Position position = getLocation(false);

        if (position != null)
            return position;

        else {
            String time = CompressorTools.prepareTimestamp(String.valueOf(Util.getCurrentTimestamp()));
            return new Position(time, "", "");
        }
    }



    // PRIVATE
    //==============================================================================================
    private static Position getLocation(boolean fullTimestamp) {

        Main main = Main.getInstance();

        // null if disabled, even if we could get the position
        if (!main.getPersistentData().isTrackingEnabled())
            return null;

        Location location = main.getLocationTracker().getLocation();
        return new Position(location, fullTimestamp);
    }
}

