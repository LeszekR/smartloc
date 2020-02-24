//package smartloc.truckPhone.features.tracking.controller;
//
//import android.location.Location;
//
//import javax.inject.Inject;
//import javax.inject.Singleton;
//
//import androidx.annotation.NonNull;
//import smartloc.truckPhone.features.tracking.model.Position;
//import smartloc.truckPhone.main.controller.main.Config;
//import smartloc.truckPhone.main.model.AppState;
//import smartloc.truckPhone.netGsmComm.controller.compression.CompressorTools;
//import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
//import smartloc.truckPhone.utils.Util;
//import smartloc.truckPhone.utils.debugTools.MyLog;
//
//
///**
// * Reads the last known location from {@link LocTracker} and records it in SharedPreferences.
// */
////==================================================================================================
//@Singleton
////public class LocationReadSave_receiver extends BroadcastReceiver {
//public class LocReadSave {
//
////    public static final String ACTION_PULSE_SERVER_ALARM = "smartloc.truckPhone.ACTION_PULSE_SERVER_ALARM";
//    private static final String LOG_TAG = "LocationReadSave_REC";
//
//    private int msToLocationReadSave;
//
//    private AppState appState;
//    private LocTracker locTracker;
//    private SchedulerMailbox schedulerMailbox;
//    private Util util;
//
//
//    // CONSTRUCTOR
//    // =============================================================================================
//    @Inject
//    public LocReadSave(
//            @NonNull AppState appState,
//            @NonNull LocTracker locTracker,
//            @NonNull SchedulerMailbox schedulerMailbox,
//            @NonNull Util util) {
//
//        this.appState = appState;
//        this.locTracker = locTracker;
//        this.schedulerMailbox = schedulerMailbox;
//        this.util = util;
//    }
//
//
//    // PUBLIC
//    //==============================================================================================
//    public void update() {
//        msToLocationReadSave -= Config.UPDATE_INTERVAL_MS;
//        if (msToLocationReadSave <= 0) {
//            saveCurrentLocation();
//            msToLocationReadSave = Config.LOCATION_READSAVE_INTERVAL_MS;
//        }
//    }
//
//    //----------------------------------------------------------------------------------------------
//
//    /**
//     * Records freshly received location for it to be later:
//     * 1. appended to locations previously recorded there
//     * 2. and later still - sent in one packet to SmartLoc server by {@link .tracking.LocationMonitorService.LocationSendService}.
//     */
//    public void saveCurrentLocation() {
//        Location location = getLocation();
//
//        // We only schedule existing proper locations, if location is null we schedule nothing
//        if (location != null) {
//            Position position = new Position(location, true);
//            schedulerMailbox.savePosition(position);
//
//            MyLog.d(LOG_TAG, "NEW LOCATION: time: " + position.getTime() + ", lat: " + position.getLatitude() + ", lng: " + position.getLongitude());
//        }
//    }
//
////    //----------------------------------------------------------------------------------------------
////    public static Position getLocationForTracking() {
////        Location location = getLastGoodLocation();
////
////        if (location != null)
////            return new Position(location, true);
////        else
////            return null;
////    }
//
//    //----------------------------------------------------------------------------------------------
//    public Position getLocationForMessage() {
//        Location location = getLocation();
//
//        if (location != null)
//            return new Position(location, false);
//        else {
//            // TODO Zagwarantować osobną metodą natychmiastowe pobranie pozycji, jesli akutalna == null
//            // We have no position therefore we only record time
//            String time = CompressorTools.shortenTimestampStr(String.valueOf(util.getCurrentTimestamp()));
//            return new Position(time, "", "");
//        }
//    }
//
//
//    // PRIVATE
//    //==============================================================================================
//    private Location getLocation() {
//
//        // null if disabled, even if we could get the position
//        if (!appState.isTrackingOn())
//            return null;
//
//        return locTracker.getLastLocation();
//    }
//}
//
