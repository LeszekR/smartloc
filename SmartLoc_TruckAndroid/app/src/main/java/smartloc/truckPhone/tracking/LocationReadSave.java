package smartloc.truckPhone.tracking;

import android.location.Location;

import smartloc.truckPhone.communication.compression.CompressorTools;
import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;


/**
 * Reads the last known location from {@link LocationTracker} and records it in SharedPreferences.
 */
//==================================================================================================
//public class LocationReadSave_receiver extends BroadcastReceiver {
public class LocationReadSave {

    public static final String ACTION_PULSE_SERVER_ALARM = "smartloc.truckPhone.ACTION_PULSE_SERVER_ALARM";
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
    // TODO: usunąć po testach
    public void update() {
        msToLocationReadSave -= Config.UPDATE_INTERVAL_MS;
        if (msToLocationReadSave <= 0) {
            saveCurrentLocation();
            msToLocationReadSave = Config.LOCATION_READSAVE_INTERVAL_MS;
        }
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Records freshly received location in {@link 'Sender} for it to be later:
     * 1. appended to locations previously recorded there
     * 2. and later still - sent in one packet to SmartLoc server by {@link .tracking.LocationMonitorService.LocationSendService}.
     */
    public static void saveCurrentLocation() {
//        Position position = getLocationForTracking();
//        if (position != null)
//            Main.getInstance().getScheduler().savePosition(position);

        Location location = getLocation();

        if (location != null) {
            Position position = new Position(location, true);
            Main.getInstance().getScheduler().savePosition(position);

            MyLog.d(LOG_TAG, "NEW LOCATION: time: " + position.getTime() + ", lat: " + position.getLatitude() + ", lng: " + position.getLongitude());
        }
    }

//    //----------------------------------------------------------------------------------------------
//    public static Position getLocationForTracking() {
//        Location location = getLocation();
//
//        if (location != null)
//            return new Position(location, true);
//        else
//            return null;
//    }

    //----------------------------------------------------------------------------------------------
    public static Position getLocationForMessage() {
        Location location = getLocation();

        if (location != null)
            return new Position(location, false);
        else {
            String time = CompressorTools.shortenTimestampStr(String.valueOf(Util.getCurrentTimestamp()));
            return new Position(time, "", "");
        }
    }


    // PRIVATE
    //==============================================================================================
    private static Location getLocation() {

        Main main = Main.getInstance();

        // null if disabled, even if we could get the position
        if (!main.getPersistentData().isTrackingEnabled())
            return null;

        return main.getLocationTracker().getLocation();
    }
}

