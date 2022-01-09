package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.location.Location;

import org.junit.Before;
import org.mockito.ArgumentCaptor;

import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerFactory;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlerBox;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestConfig;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocationManager;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;

import static org.mockito.Mockito.reset;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.enablePhoneGps;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.prepTask;


/**
 * SYMBOLS for test TaskRunner states
 * <p><p>
 * <p>X - engine was stopped and starts once with interval = shortest task interval
 * <p>T - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => time to closest task
 * <p>S - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
 * <p>Y - engine stops and does not restart
 * <p>c - engine restarts once with interval = time to closest task
 * <p>i - engine restarts once with interval = shortest task interval
 * <p><p>
 * <p>0 - task is enabled but does not run
 * <p>1 - task is enabled and runs immediately
 * <p>2 - task runs sooner than its interval
 * <p>3 - task runs its last rep and gets disabled
 * <p>x - task is disabled
 * <p><p>
 */
public class InstrTestBase_LocTracker extends InstrTestBase {

    // REAL
    protected PositionFactory positionFactory;
    protected PacketToServerFactory packetToServerFactory;
    protected PacketToServerHandlerBox packetToServerHandlerBox;

    // MOCKS
    protected ILocationManagerWrapper locationManagerSpy;
    protected InstrTestLocationManager instrTestLocationManagerSpy;

    protected InstrTestConfig fConfig;
    protected InstrTestLocTracker locTrackerSpy;
    protected InstrTestMainLoop mainLoopSpy;
    protected LocReceiver locReceiverSpy;
    protected LocReceiverNet locReceiverNetSpy;
    protected LocReceiverGps locReceiverGpsSpy;
    protected SchedulerMailbox schedulerMailboxSpy;
    protected SchedulerPositioned schedulerPositionedSpy;
    protected SchedulerPositionedWaitingRoom waitingRoomSpy;

    protected LoopTask taskSavePositions;
    protected LoopTask taskReleasePackets;
    protected LoopTask taskMainReleaseOnTimeout;
    protected LoopTask taskMainReleaseOnRestored;

    protected int delayInstant, delayInstantLocManager;
    protected int intervalSavePosFast, intervalSavePosSlow, intervalReleasePack, intervalRestoreLocating;
    protected int timeoutReleasePack, timeoutRestoreLocating;
    protected int timeRestartMainLoop, timeRestartLocManager, timeRunTasks;
    protected int nRepsRelease;

    protected WaitingThread waitingThread_A, waitingThread_B, waitingThread_C, waitingThread_D;
    protected int timeoutMs_A, timeoutMs_B, timeoutMs_C, timeoutMs_D, waitInterval;

    protected int nSavePos, nRelease;

    protected ArgumentCaptor<Location> acLocation = ArgumentCaptor.forClass(Location.class);


    @Override
    @Before
    public void setUp() {
        super.setUp();

        packetToServerHandlerBox = appGraph.packetToServerHandlerBox();

        locationManagerSpy = appGraph.locationManager();
        instrTestLocationManagerSpy = InstrTestLocationManager.getSpyInstance();

        fConfig = (InstrTestConfig) appGraph.config();
        mainLoopSpy = (InstrTestMainLoop) appGraph.mainLoop();
        locTrackerSpy = (InstrTestLocTracker) appGraph.locTracker();
        locReceiverSpy = appGraph.locReceiver();
        locReceiverGpsSpy = appGraph.locReceiverGps();
        locReceiverNetSpy = appGraph.locReceiverNet();
        schedulerMailboxSpy = appGraph.schedulerMailbox();
        schedulerPositionedSpy = appGraph.schedulerPositioned();
        waitingRoomSpy = appGraph.schedulerPositionWaitingRoom();
        positionFactory = appGraph.positionFactory();

        taskSavePositions = locTrackerSpy.getTask(ELocTask.SAVE_POSITION);
        taskReleasePackets = locTrackerSpy.getTask(ELocTask.RELEASE_PACKETS_WITH_LOCATION);
        taskMainReleaseOnTimeout = mainLoopSpy.getTask(EMainTask.RELEASE_LOCATION_PACKETS_WAITING_ACCURACY);
        taskMainReleaseOnRestored = mainLoopSpy.getTask(EMainTask.RELEASE_PACKETS_ON_RESTORED_LOCATION);

        // prepare app state
//        prepTask(fConfig, false, 0, taskSavePositions);
        prepTask(fConfig, false, 0, taskReleasePackets);

        // set all test time-intervals
        intervalSavePosSlow = (int) fConfig.INTERVAL_TRACKING_SLOW;
        intervalSavePosFast = (int) fConfig.INTERVAL_TRACKING_FAST;
        intervalReleasePack = (int) fConfig.INTERVAL_RELEASE_PACKETS_WITH_LOCATION;
        timeoutReleasePack = (int) fConfig.TIMEOUT_RELEASE_LOCATION_PACKETS_WAITING_ACCURACY;
        intervalRestoreLocating = (int) fConfig.INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION;
        timeoutRestoreLocating = (int) fConfig.TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION;

        delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        delayInstantLocManager = (int) fConfig.MIN_INTERVAL_LOCATION_MANAGER;
        timeRestartMainLoop = 3;
        timeRestartLocManager = 8;
        timeRunTasks = 20;
        waitInterval = timeRestartLocManager / 2;
        nRepsRelease = fConfig.N_REPS_ADJUST_LOC_ACCURACY;

        // reset counters
        nSavePos = nRelease = 0;
        reset(schedulerMailboxSpy, waitingRoomSpy);
        acLocation.getAllValues();

        // prepare
        enablePhoneGps();

        // simpler but not explored:
        // https://stackoverflow.com/questions/57557046/how-to-send-mock-location-coordinates-when-androidtest-is-running
//        LocationServices.getFusedLocationProviderClient(mainSpy).setMockMode(true);
    }
}
