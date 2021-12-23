package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.location.Location;
import android.location.LocationManager;
import android.os.Looper;
import android.os.SystemClock;

import com.google.android.gms.location.LocationServices;

import org.junit.Before;

import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestConfig;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocationManager;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;

import static smartloc.truckphone.globals.utils.UtilStatic.minVersion_JELLY_BEAN;
import static smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils.enablePhoneGps;
import static smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils.prepTask;


public class InstrTestBase_LocTracker extends InstrTestBase {

    /**
     * LEGEND
     */
    // T - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => time to closest task
    // S - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
    // c - engine restarts once with interval = time to closest task
    // i - engine restarts once with interval = shortest task interval
    //
    // 0 - task is enabled but does not run
    // 1 - task is enabled and runs immediately
    // 2 - task runs sooner than its interval
    // 3 - task runs its last rep and gets disabled
    // x - task is disabled

    protected LocationManager locationManager;
    protected InstrTestLocationManager instrTestLocationManagerSpy;

    protected InstrTestConfig fConfig;
    protected InstrTestLocTracker locTrackerSpy;
    protected Info infoSpy;
    protected InstrTestMainLoop mainLoopSpy;
    protected LocReceiver locReceiverSpy;
    protected LocReceiverNet locReceiverNetSpy;
    protected LocReceiverGps locReceiverGpsSpy;
    protected SchedulerMailbox schedulerMailboxSpy;
    protected SchedulerPositionedWaitingRoom waitingRoomSpy;

    protected LoopTask savePositions;
    protected LoopTask releasePackets;

    protected int delayInstant;
    protected int intervalSavePosFast, intervalSavePosSlow, intervalReleasePack, intervalTrackingImmed;
    protected int timeRestartLocManager, /*timeRestartEngine,*/timeRunTasks;

    protected WaitingThread waitingThread_A, waitingThread_B, waitingThread_C, waitingThread_D;
    protected int timeoutMs_A, timeoutMs_B, timeoutMs_C, timeoutMs_D, waitInterval;

    protected int nSavePos, nReleasePack;


    @Override
    @Before
    public void setUp() {
        super.setUp();

        locationManager = appGraph.locationManager();
        instrTestLocationManagerSpy = InstrTestLocationManager.getInstance();

        fConfig = (InstrTestConfig) appGraph.config();
        infoSpy = appGraph.info();
        mainLoopSpy = (InstrTestMainLoop) appGraph.mainLoop();
        locTrackerSpy = (InstrTestLocTracker) appGraph.locTracker();
        locReceiverSpy = appGraph.locReceiver();
        locReceiverGpsSpy = appGraph.locReceiverGps();
        locReceiverNetSpy = appGraph.locReceiverNet();
        schedulerMailboxSpy = appGraph.schedulerMailbox();
        waitingRoomSpy = appGraph.schedulerPositionWaitingRoom();

        savePositions = locTrackerSpy.getTask(ELocTask.SAVE_POSITION);
        releasePackets = locTrackerSpy.getTask(ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION);

//        appGraph.permissions().grantPermissions(appGraph.main(), Permissions.TEST_PERMISSIONS_ALL);
        prepTask(fConfig, false, 0, savePositions);
        prepTask(fConfig, false, 0, releasePackets);

        intervalSavePosSlow = (int) fConfig.INTERVAL_TRACKING_SLOW;
        intervalSavePosFast = (int) fConfig.INTERVAL_TRACKING_FAST;
        intervalReleasePack = (int) fConfig.INTERVAL_TIMEOUT_WAIT_FOR_LOCATION;
        intervalTrackingImmed = (int) fConfig.INTERVAL_TRACKING_IMMEDIATE;

        delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        timeRestartLocManager = 50;  // IMPORTANT - log the time in test, correct the value
        timeRunTasks = 3;
        waitInterval = timeRestartLocManager / 2;

        nSavePos = nReleasePack = 0;

        Looper.prepare();
        enablePhoneGps();

//        locationManager.addTestProvider(
//                LocationManager.GPS_PROVIDER,
//                false, true, false,
//                false, false, false, false,
//                0, 5);
//        locationManager.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true);
//
//        locationManager.addTestProvider(
//                LocationManager.NETWORK_PROVIDER,
//                true, false, true,
//                false, false, false, false,
//                0, 5);
//        locationManager.setTestProviderEnabled(LocationManager.NETWORK_PROVIDER, true);

        // simpler but not explored:
        // https://stackoverflow.com/questions/57557046/how-to-send-mock-location-coordinates-when-androidtest-is-running
//        LocationServices.getFusedLocationProviderClient(mainSpy).setMockMode(true);
    }

    protected Location makeLocationGps(double lat, double lon, long time) {
        Location location = new Location(LocationManager.GPS_PROVIDER);
        location.setLatitude(lat);
        location.setLongitude(lon);
        location.setTime(time);
        location.setAccuracy(5.0f);
//        location.setAltitude(0.0);
//        location.setSpeed(50.0f);
//        location.setBearing(0.0f);

        // https://stackoverflow.com/questions/29927799/settestproviderlocation-error-location-not-being-set-despite-all-parameters
        if (minVersion_JELLY_BEAN())
            location.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());

        return location;
    }

    protected Location setMockLocationGps(double lat, double lon, long time) {
        final Location location = makeLocationGps(lat, lon, time);
        location.setProvider(LocationManager.GPS_PROVIDER);

        LocationServices.getFusedLocationProviderClient(mainSpy).setMockMode(true);
        LocationServices.getFusedLocationProviderClient(mainSpy).setMockLocation(location);

//        try {
//            locationManager.setTestProviderStatus(
//                    LocationManager.GPS_PROVIDER,
//                    LocationProvider.AVAILABLE,
//                    null,
//                    System.currentTimeMillis());
//            locationManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, location);
//            // TODO 0: test-cleanup REMOVE
//            System.out.println(">>>>>>>>>>>>> SUCCESS setMockLocationGps");
//        } catch (Exception e) {
//            // TODO 0: test-cleanup REMOVE
//            System.out.println(">>>>>>>>>>>>> FAILED setMockLocationGps");
//            e.printStackTrace();
//        }
//
//
//        try {
//            Thread.sleep(1500);
//        } catch(InterruptedException e) {
//            e.printStackTrace();
//        }
        return location;
    }
}
