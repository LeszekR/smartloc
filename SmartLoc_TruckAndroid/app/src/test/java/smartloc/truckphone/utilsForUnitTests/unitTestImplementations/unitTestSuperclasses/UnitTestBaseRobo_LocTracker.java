package smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestSuperclasses;

import org.junit.Before;
import org.robolectric.Shadows;
import org.robolectric.shadows.ShadowLocationManager;

import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.controller.locProvider.LocProviderGps;
import smartloc.truckphone.features.tracking.controller.locProvider.LocProviderNet;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestConfig;
import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestLocProvider;
import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestLocTracker;
import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoop;

import static smartloc.truckphone.utilsForUnitTests.unitTestTools.UnitTestUtils.prepTask;
import static smartloc.truckphone.utilsForUnitTests.unitTestTools.UnitTestUtils.roboGrantPermissionsAll;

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

    protected ShadowLocationManager shadowLocationManager;

    protected UnitTestConfig fConfig;
    protected UnitTestLocTracker locTrackerSpy;
    protected Info infoSpy;
    protected UnitTestMainLoop mainLoopSpy;
    protected UnitTestLocProvider locProviderSpy;
    protected LocProviderNet locProviderNetSpy;
    protected LocProviderGps locProviderGpsSpy;
    protected SchedulerMailbox schedulerMailboxSpy;
    protected SchedulerPositionedWaitingRoom waitingRoomSpy;

    protected LoopTask savePositions;
    protected LoopTask releasePackets;

    protected int delayInstant;
    protected int intervalSavePosFast, intervalSavePosSlow, intervalReleasePack, intervalTrackingImmed;
    protected int timeRestartLocManager, /*timeRestartEngine,*/ timeRunTasks;

    protected WaitingThread waitingThread_A, waitingThread_B, waitingThread_C, waitingThread_D;
    protected int timeoutMs_A, timeoutMs_B, timeoutMs_C, timeoutMs_D, waitInterval;

    protected int nSavePos, nReleasePack;


    @Override
    @Before
    public void setUp() {
        super.setUp();

        roboGrantPermissionsAll();

        shadowLocationManager = Shadows.shadowOf(appGraph.locationManager());

        fConfig = (UnitTestConfig) appGraph.config();
        infoSpy = appGraph.info();
        mainLoopSpy = (UnitTestMainLoop) appGraph.mainLoop();
        locTrackerSpy = (UnitTestLocTracker) appGraph.locTracker();
        locProviderSpy = (UnitTestLocProvider) appGraph.locProvider();
        locProviderGpsSpy = appGraph.locProviderGps();
        locProviderNetSpy = appGraph.locProviderNet();
        schedulerMailboxSpy = appGraph.schedulerMailbox();
        waitingRoomSpy = appGraph.schedulerPositionWaitingRoom();

        savePositions = locTrackerSpy.getTask(ELocTask.SAVE_POSITION);
        releasePackets = locTrackerSpy.getTask(ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION);

        prepTask(fConfig, false, 0, savePositions);
        prepTask(fConfig, false, 0, releasePackets);

        intervalSavePosSlow = (int) fConfig.INTERVAL_TRACKING_SLOW;
        intervalSavePosFast = (int) fConfig.INTERVAL_TRACKING_FAST;
        intervalReleasePack = (int) fConfig.INTERVAL_TIMEOUT_WAIT_FOR_LOCATION;
        intervalTrackingImmed = (int) fConfig.INTERVAL_TRACKING_IMMEDIATE;
        waitInterval = intervalSavePosFast / 4;

        delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        timeRestartLocManager = 20;  // IMPORTANT - log the time in test, correct the value
        timeRunTasks = 3;

        nSavePos = nReleasePack = 0;
    }
}
