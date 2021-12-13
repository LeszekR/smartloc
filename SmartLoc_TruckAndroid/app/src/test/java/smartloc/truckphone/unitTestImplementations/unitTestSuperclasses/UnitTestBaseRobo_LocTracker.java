package smartloc.truckphone.unitTestImplementations.unitTestSuperclasses;

import org.junit.Before;
import org.robolectric.Shadows;
import org.robolectric.shadows.ShadowLocationManager;

import smartloc.truckphone.features.tracking.controller.locProvider.LocProvider;
import smartloc.truckphone.features.tracking.controller.locProvider.LocProviderGps;
import smartloc.truckphone.features.tracking.controller.locProvider.LocProviderNet;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.unitTestImplementations.unitTestOverrideClasses.UnitTestLocTracker;
import smartloc.truckphone.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoop;
import smartloc.truckphone.unitTestImplementations.unitTestOverrideClasses.UnitTestConfig;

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
    protected LocProvider locProviderSpy;
    protected LocProviderNet locProviderNetSpy;
    protected LocProviderGps locProviderGpsSpy;

    protected int delayInstant;
    protected WaitingThread waitingThread_A, waitingThread_B, waitingThread_C, waitingThread_D;
    protected int interval1, interval2, interval3, interval4, waitInterval;
    protected int timeoutMs_A, timeoutMs_B, timeoutMs_C, timeoutMs_D;


    @Override
    @Before
    public void setUp() {
        super.setUp();

        shadowLocationManager = Shadows.shadowOf(appGraph.locationManager());

        fConfig = (UnitTestConfig) appGraph.config();
        infoSpy = appGraph.info();
        mainLoopSpy = (UnitTestMainLoop) appGraph.mainLoop();
        locTrackerSpy = (UnitTestLocTracker) appGraph.locTracker();
        locProviderSpy = appGraph.locProvider();
        locProviderGpsSpy = appGraph.locProviderGps();
        locProviderNetSpy = appGraph.locProviderNet();
    }
}
