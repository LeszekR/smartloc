package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.location.Location;

import org.junit.Before;
import org.mockito.ArgumentCaptor;

import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerFactory;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerUtil;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlerBox;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestModules.InstrTestDependenciesSetter;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoopEngine;

import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.adbEnablePhoneGps;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.prepTask;


/**
 * SYMBOLS for test TaskRunner states
 * <p><p>
 * <p>X - engine was stopped and starts once withSimple interval = shortest task interval
 * <p>T - engine restarts twice withSimple interval = DELAY_INSTANT_RUN_ONCE => time to closest task
 * <p>S - engine restarts twice withSimple interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
 * <p>Y - engine stops and does not restart
 * <p>c - engine restarts once withSimple interval = time to closest task
 * <p>i - engine restarts once withSimple interval = shortest task interval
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

    // TASKS
    protected LoopTask taskLocSavePositions;
    protected LoopTask taskLocReleasePackets;
    protected LoopTask taskMainReleaseOnTimeout;
    protected LoopTask taskMainReleaseOnRestored;
    protected LoopTask taskMainSlowDownTracking;

    // TEST TIME AND REPS VARS
    protected int delayInstant, delayInstantLocManager;
    protected int intervalSavePosFast, intervalSavePosSlow, intervalReleasePack, intervalRestoreLocating;
    protected int /*timeoutReleasePack,*/intervalReleasePackTimeout, nRepsReleaseOnTimeout, timeoutRestoreLocating;
    protected int timeRestartMainLoop, timeRestartLocManager, timeRunTasks;
    protected int nRepsRelease;

    protected int nSavePos, nRelease;

    protected ArgumentCaptor<Location> acLocation = ArgumentCaptor.forClass(Location.class);


    @Override
    @Before
    public void setUp() {
        super.setUp();

        packetToServerHandlerBox = appGraph.packetToServerHandlerBox();

        positionFactory = appGraph.positionFactory();

        setTasks();

        // prepare app state
//        prepTask(fConfig, false, 0, taskSavePositions);
        prepTask(config, false, 0, taskLocReleasePackets);

        // set all test time-intervals
        intervalSavePosSlow = (int) config.INTERVAL_TRACKING_SLOW;
        intervalSavePosFast = (int) config.INTERVAL_TRACKING_FAST;
        intervalReleasePack = (int) config.INTERVAL_RELEASE_PACKETS_WITH_LOCATION;
//        timeoutReleasePack = (int) config.TIMEOUT_RELEASE_LOCATION_PACKETS_ON_TIMEOUT;
        intervalReleasePackTimeout = (int) config.INTERVAL_RELEASE_LOCATION_PACKETS_ON_TIMEOUT;
        nRepsReleaseOnTimeout = config.N_REPS_RELEASE_LOCATION_PACKETS_ON_TIMEOUT;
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
        reset(schedulerMailboxSpy, waitingRoomSpy, locTrackerSpy);
        acLocation.getAllValues();

        // prepare
        adbEnablePhoneGps();

        // simpler but not explored:
        // https://stackoverflow.com/questions/57557046/how-to-send-mock-location-coordinates-when-androidtest-is-running
//        LocationServices.getFusedLocationProviderClient(mainSpy).setMockMode(true);
    }

    private void setTasks() {
        taskLocSavePositions = locTrackerSpy.getTask(ELocTask.LOCTRACK_SAVE_POSITION);
        taskLocReleasePackets = locTrackerSpy.getTask(ELocTask.LOCTRACK_RELEASE_PACKETS_WITH_LOCATION);
        taskMainReleaseOnTimeout = mainLoopSpy.getTask(EMainTask.MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT);
        taskMainReleaseOnRestored = mainLoopSpy.getTask(EMainTask.MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION);
        taskMainSlowDownTracking = mainLoopSpy.getTask(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING);
    }


    // TOOLS
    // =============================================================================================
    protected void createNewApplicationChunk() {
        final int oldHashLocStorage = locStorage.hashCode();
        final int oldHashMainStorage = mainStorage.hashCode();
        final int oldHashWaitingRoom = waitingRoomSpy.hashCode();
        final int oldHashLocTracker = locTrackerSpy.hashCode();
        final int oldHashLocActivator = locActivatorSpy.hashCode();
        final int oldHashMainLoopEngine = mainLoopEngineSpy.hashCode();
        final int oldHashMainLoop = mainLoopSpy.hashCode();

        locStorage = new LocStorage(mainSpy);
        mainStorage = new MainStorage(mainSpy);
//        reqsStorage = appGraph.reqsStorage();

        waitingRoomSpy = spy(new SchedulerPositionedWaitingRoom(
                locStorage, mock(SchedulerOutbox.class), mock(Sender.class), mock(PacketToServerUtil.class)));

        locTrackerSpy = spy(new InstrTestLocTracker(
                config, utilsTimeSpy, appStateSpy, locStorage, locReceiverSpy, positionFactory,
                schedulerMailboxSpy, waitingRoomSpy));

        GoogleGpsOnDialog googleGpsOnDialogMock = mock(GoogleGpsOnDialog.class);
        locActivatorSpy = new LocActivator(config, appStateSpy, utilsTimeSpy, locTrackerSpy, eventReportSpy, locStorage, googleGpsOnDialogMock);

        Util util = new Util(mainSpy);
        mainLoopEngineSpy = new InstrTestMainLoopEngine(config);
        mainLoopSpy = spy(new InstrTestMainLoop(
                config, utilsTimeSpy, appStateSpy, mainStorage, mainLoopEngineSpy,
                locTrackerSpy, locActivatorSpy, infoSpy, remindersSpy, waitingRoomSpy,
                mock(Sender.class), util));

        new InstrTestDependenciesSetter().reCreateAllDependencies(
                locTrackerSpy, locReceiverSpy,
                mainLoopSpy, mainLoopEngineSpy, locActivatorSpy, infoSpy, remindersSpy, null);

        setTasks();

        assertNotEquals(oldHashLocStorage, locStorage.hashCode());
        assertNotEquals(oldHashMainStorage, mainStorage.hashCode());
        assertNotEquals(oldHashWaitingRoom, waitingRoomSpy.hashCode());
        assertNotEquals(oldHashLocTracker, locTrackerSpy.hashCode());
        assertNotEquals(oldHashLocActivator, locActivatorSpy.hashCode());
        assertNotEquals(oldHashMainLoopEngine, mainLoopEngineSpy.hashCode());
        assertNotEquals(oldHashMainLoop, mainLoopSpy.hashCode());
    }
}
