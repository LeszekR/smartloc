//package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses;
//
//import android.location.Location;
//
//import androidx.annotation.NonNull;
//import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
//import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
//import smartloc.truckphone.globals.configuration.Config;
//import smartloc.truckphone.globals.utils.UtilsTime;
//import smartloc.truckphone.main.controller.main.Main;
//import smartloc.truckphone.main.controller.requirements.Permissions;
//import smartloc.truckphone.testTools.DebugSettings;
//import smartloc.truckphone.testTools.MyLog;
//
//import static smartloc.truckphone.testTools.MyLog.shortHash;
//
//public class InstrTestLocReceiverGps extends LocReceiverGps {
//
//    private final String TAG = getClass().getSimpleName() + "@" + shortHash(this);
//
//    private final InstrTestLocationManager mockLocationManager;
//
//    public InstrTestLocReceiverGps(@NonNull Main main,
//                                   @NonNull Config config,
//                                   @NonNull UtilsTime utilsTime,
//                                   @NonNull Permissions permissions,
//                                   @NonNull ILocationManagerWrapper locationManager,
//                                   @NonNull DebugSettings debugSettings) {
//        super(main, config, utilsTime, permissions, locationManager, debugSettings);
//        this.mockLocationManager = InstrTestLocationManager.getInstance();
//    }
//
//    @Override
//    public void startTracking(long interval) {
////        MyLog.d(TAG, "*** LOCATING_GPS_START startTracking() - interval = " + interval + " ***");
//        super.startTracking(interval);
//
//        // In tests we DO NOT use native LocationManager - reason:
//        // AndroidStudio/emulator or God - prevents mocking location on my computer - LocationManager
//        // never calls onLocationChanged(). This issue haunts many devs what is discussed on forums.
//        // We use the same workaround as suggested by the ones affected - we replace native
//        // LocationManager with our own class simulating stream of locations.
//        locationManager.removeUpdates(this);
//
//        mockLocationManager.tRequestLocationUpdates(interval, this);
//    }
//
//    @Override
//    public void stopTracking() {
////        MyLog.d(TAG, "*** LOCATING_GPS_STOP stopTracking() ***");
//        super.stopTracking();
//        mockLocationManager.tRemoveUpdates(this);
//    }
//
//    @Override
//    public void onLocationChanged(Location location) {
//        MyLog.d(TAG, "*** LOCATING_GPS onLocationChanged() ***");
//        super.onLocationChanged(location);
//    }
//}
