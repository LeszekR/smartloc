package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses;

import org.junit.Before;
import org.junit.Ignore;

import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestConfig;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestLocTracker;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoop;

import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.prepTask;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.roboGrantPermissionsAll;

@Ignore("base class for others to inherit and run tests, ignore here to stop showing red during tests")
public class UnitTestBaseRobo_LocTracker extends UnitTestBaseRobo {

    /** LEGEND */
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

//    protected ShadowLocationManager shadowLocationManager;

    protected UnitTestConfig fConfig;
    protected UnitTestLocTracker locTrackerSpy;
    protected Info infoSpy;
    protected UnitTestMainLoop mainLoopSpy;
//    protected UnitTestLocReceiver locReceiverSpy;
    protected LocReceiverGps locReceiverGpsSpy;
    protected LocReceiverNet locReceiverNetSpy;
    protected SchedulerMailbox schedulerMailboxSpy;
    protected SchedulerPositionedWaitingRoom waitingRoomSpy;

    protected LoopTask savePositions;
    protected LoopTask releasePackets;

    protected int delayInstant;
    protected int intervalSavePosFast, intervalSavePosSlow, intervalReleasePack;
    protected int timeRestartLocManager, /*timeRestartEngine,*/ timeRunTasks;

    protected WaitingThread waitingThread_A, waitingThread_B, waitingThread_C, waitingThread_D;
    protected int timeoutMs_A, timeoutMs_B, timeoutMs_C, timeoutMs_D, waitInterval;

    protected int nSavePos, nReleasePack;


    @Override
    @Before
    public void setUp() {
        super.setUp();

        roboGrantPermissionsAll();

//        shadowLocationManager = Shadows.shadowOf((UnitTestLocationManager)(appGraph.locationManager()));

        fConfig = (UnitTestConfig) appGraph.config();
        infoSpy = appGraph.info();
        mainLoopSpy = (UnitTestMainLoop) appGraph.mainLoop();
        locTrackerSpy = (UnitTestLocTracker) appGraph.locTracker();
//        locReceiverSpy = (UnitTestLocReceiver) appGraph.locReceiver();
        locReceiverGpsSpy = appGraph.locReceiverGps();
        locReceiverNetSpy = appGraph.locReceiverNet();
        schedulerMailboxSpy = appGraph.schedulerMailbox();
        waitingRoomSpy = appGraph.schedulerPositionWaitingRoom();

        savePositions = locTrackerSpy.getTask(ELocTask.LOCTRACK_SAVE_POSITION);
        releasePackets = locTrackerSpy.getTask(ELocTask.LOCTRACK_RELEASE_PACKETS_WITH_LOCATION);

        prepTask(fConfig, false, 0, savePositions);
        prepTask(fConfig, false, 0, releasePackets);

        intervalSavePosSlow = (int) fConfig.INTERVAL_TRACKING_SLOW;
        intervalSavePosFast = (int) fConfig.INTERVAL_TRACKING_FAST;
//        intervalReleasePack = (int) fConfig.TIMEOUT_RELEASE_LOCATION_PACKETS_ON_TIMEOUT;
        intervalReleasePack = (int) (fConfig.INTERVAL_RELEASE_LOCATION_PACKETS_ON_TIMEOUT * fConfig.N_REPS_RELEASE_LOCATION_PACKETS_ON_TIMEOUT);

        waitInterval = intervalSavePosFast / 4;

        delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        timeRestartLocManager = 20;  // IMPORTANT - log the time in test, correct the value
        timeRunTasks = 3;

        nSavePos = nReleasePack = 0;
    }
}
