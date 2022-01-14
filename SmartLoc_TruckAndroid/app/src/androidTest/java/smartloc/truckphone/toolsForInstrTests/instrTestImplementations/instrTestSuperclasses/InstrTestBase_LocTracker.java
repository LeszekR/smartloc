package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.location.Location;

import org.junit.Before;
import org.mockito.ArgumentCaptor;

import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerFactory;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerUtil;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlerBox;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestConfig;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocationManager;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoopEngine;

import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static smartloc.truckphone.features.tracking.controller.ELocTask.RELEASE_PACKETS_WITH_LOCATION;
import static smartloc.truckphone.features.tracking.controller.ELocTask.SAVE_POSITION;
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

    protected InstrTestConfig config;
    protected LocReceiver locReceiverSpy;
    protected InstrTestLocTracker locTrackerSpy;
    protected InstrTestMainLoopEngine mainLoopEngineSpy;
    protected InstrTestMainLoop mainLoopSpy;
    protected LocReceiverNet locReceiverNetSpy;
    protected LocReceiverGps locReceiverGpsSpy;
    protected SchedulerMailbox schedulerMailboxSpy;
    protected SchedulerPositioned schedulerPositionedSpy;
    protected SchedulerPositionedWaitingRoom waitingRoomSpy;

    protected LoopTask taskSavePositions;
    protected LoopTask taskReleasePackets;
    protected LoopTask taskMainReleaseOnTimeout;
    protected LoopTask taskMainReleaseOnRestored;
    protected LoopTask taskMainSlowDownTracking;

    protected int delayInstant, delayInstantLocManager;
    protected int intervalSavePosFast, intervalSavePosSlow, intervalReleasePack, intervalRestoreLocating;
    protected int timeoutReleasePack, timeoutRestoreLocating;
    protected int timeRestartMainLoop, timeRestartLocManager, timeRunTasks;
    protected int nRepsRelease;

    protected WaitingThread waitingThread_A, waitingThread_B, waitingThread_C, waitingThread_D, waitingThread_E;
    protected int timeoutMs_A, timeoutMs_B, timeoutMs_C, timeoutMs_D, timeoutMs_E, waitInterval;

    protected int nSavePos, nRelease;

    protected ArgumentCaptor<Location> acLocation = ArgumentCaptor.forClass(Location.class);


    @Override
    @Before
    public void setUp() {
        super.setUp();

        packetToServerHandlerBox = appGraph.packetToServerHandlerBox();

        locationManagerSpy = appGraph.locationManager();
        instrTestLocationManagerSpy = InstrTestLocationManager.getSpyInstance();

        config = (InstrTestConfig) appGraph.config();
        mainLoopEngineSpy = (InstrTestMainLoopEngine) appGraph.mainLoopEngine();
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
        taskMainSlowDownTracking = mainLoopSpy.getTask(EMainTask.SLOW_DOWN_TRACKING);

        // prepare app state
//        prepTask(fConfig, false, 0, taskSavePositions);
        prepTask(config, false, 0, taskReleasePackets);

        // set all test time-intervals
        intervalSavePosSlow = (int) config.INTERVAL_TRACKING_SLOW;
        intervalSavePosFast = (int) config.INTERVAL_TRACKING_FAST;
        intervalReleasePack = (int) config.INTERVAL_RELEASE_PACKETS_WITH_LOCATION;
        timeoutReleasePack = (int) config.TIMEOUT_RELEASE_LOCATION_PACKETS_WAITING_ACCURACY;
        intervalRestoreLocating = (int) config.INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION;
        timeoutRestoreLocating = (int) config.TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION;

        delayInstant = (int) config.DELAY_INSTANT_RUN_ONCE;
        delayInstantLocManager = (int) config.MIN_INTERVAL_LOCATION_MANAGER;
        timeRestartMainLoop = 3;
        timeRestartLocManager = 8;
        timeRunTasks = 20;
        waitInterval = timeRestartLocManager / 2;
        nRepsRelease = config.N_REPS_ADJUST_LOC_ACCURACY;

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


    // TOOLS
    // =============================================================================================
    protected void createNewApplicationChunk() {
        final int oldLocStorage = locStorage.hashCode();
        final int oldHashMainStorage = mainStorage.hashCode();
        final int oldHashWaitingRoom = waitingRoomSpy.hashCode();
        final int oldHashLocTracker = locTrackerSpy.hashCode();
        final int oldHashLocActivator = locActivatorSpy.hashCode();
        final int oldHashMainLoopEngine = mainLoopEngineSpy.hashCode();
        final int oldHashMainLoop = mainLoopSpy.hashCode();

        locStorage = null;
        mainStorage = null;
        waitingRoomSpy = null;
        locTrackerSpy = null;
        locActivatorSpy = null;
        mainLoopEngineSpy = null;
        mainLoopSpy = null;

        locStorage = new LocStorage(mainSpy);
        mainStorage = new MainStorage(mainSpy);

        waitingRoomSpy = spy(new SchedulerPositionedWaitingRoom(
                locStorage, mock(SchedulerOutbox.class), mock(Sender.class), mock(PacketToServerUtil.class)));

        locTrackerSpy = spy(new InstrTestLocTracker(
                config, utilsTimeSpy, appStateSpy, locStorage, locReceiverSpy, positionFactory,
                schedulerMailboxSpy, waitingRoomSpy, infoSpy));

        locActivatorSpy = new LocActivator(appStateSpy, utilsTimeSpy, locTrackerSpy, eventReportSpy, locStorage, infoSpy);

        Util util = new Util(mainSpy);
        mainLoopEngineSpy = new InstrTestMainLoopEngine(config);
        mainLoopSpy = spy(new InstrTestMainLoop(
                config, utilsTimeSpy, appStateSpy, mainStorage, mainLoopEngineSpy,
                locTrackerSpy, locActivatorSpy, infoSpy, remindersSpy, waitingRoomSpy,
                mock(Sender.class), util));
        mainLoopSpy.reCreateDependencies(mainLoopEngineSpy, locTrackerSpy, locActivatorSpy, infoSpy, remindersSpy);

        locTrackerSpy.reCreateDependencies(locReceiverSpy);
        taskSavePositions = locTrackerSpy.getTask(SAVE_POSITION);
        taskReleasePackets = locTrackerSpy.getTask(RELEASE_PACKETS_WITH_LOCATION);

        assertNotEquals(oldLocStorage, locStorage);
        assertNotEquals(oldHashMainStorage, mainStorage);
        assertNotEquals(oldHashWaitingRoom, waitingRoomSpy);
        assertNotEquals(oldHashLocTracker, locTrackerSpy);
        assertNotEquals(oldHashLocActivator, locActivatorSpy);
        assertNotEquals(oldHashMainLoopEngine, mainLoopEngineSpy);
        assertNotEquals(oldHashMainLoop, mainLoopSpy);
    }
}
