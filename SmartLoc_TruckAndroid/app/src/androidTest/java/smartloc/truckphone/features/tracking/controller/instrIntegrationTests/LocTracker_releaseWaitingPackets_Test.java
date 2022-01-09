package smartloc.truckphone.features.tracking.controller.instrIntegrationTests;

import android.location.Location;
import android.location.LocationListener;

import org.junit.Test;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.EInstrTestException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.features.tracking.controller.ELocTask.RELEASE_PACKETS_WITH_LOCATION;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_active;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_nReps;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_timeNextRun;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.RELEASE_LOCATION_PACKETS_WAITING_ACCURACY;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.locationToString;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeLocationGps;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.prepTask;


public class LocTracker_releaseWaitingPackets_Test extends InstrTestBase_LocTracker {

    /**
     * DISABLE TASK "RELEASE_PACKETS_WAITING_FOR_POSITION"
     */
    @Test  // FIXME 0: fix test
    public void lt42_with_taskRELEASEPACKETS_active_andStillHasPacketsWaiting__doesntDisableIt() {

        // ...........................................................
        // engine         --S--\--\--\--\--\--\--
        // savePositions  -----------------------
        // releasePackets --0--\--\--\--\--\--\--
        //                --1-------------------2

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack * 6 + intervalReleasePack / 2;

        prepTask(fConfig, false, 0, taskSavePositions);
        prepTask(fConfig, false, 0, 0, taskReleasePackets);
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_LOCATION_PACKETS_WAITING_ACCURACY), anyBoolean(), anyBoolean());


        // WITH
        // - no fresh location
        // - no problems for tracking - LocationManager should deliver good location
        // - SchedulerPositionedWaitingRoom receiving new packet waiting for position before
        //   LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION finished running
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        doReturn(null).when(appStateSpy).checkForTracking();
        doReturn(false).when(waitingRoomSpy).hasSuccess(RELEASE_PACKETS_WITH_LOCATION);

        // WHEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION runs
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        locTrackerSpy.releasePacketsWaitingForLocation();

        // THEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION
        // - keeps running
        // - remains enabled
        joinWaitingThread(waitingThread_A);
        nRelease = 6;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        assertTrue(taskReleasePackets.isActive());
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
    }

    @Test  // READY
    public void lt44_with_taskRELEASEPACKETS_active_andNoPacketsWaiting__itsDisabled_andIntervalSlowsDown() {

        // ...........................................................
        // engine         --S----\--------------
        // savePositions  ----------------------
        // releasePackets --0----\--------------
        //                --1----------------2--

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack * 3 + intervalReleasePack / 2;

        prepTask(fConfig, false, 0, taskSavePositions);
        prepTask(fConfig, false, 0, 0, taskReleasePackets);
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_LOCATION_PACKETS_WAITING_ACCURACY), anyBoolean(), anyBoolean());


        // WITH
        // - no fresh location
        // - no problems for tracking - LocationManager should deliver good location
        // - SchedulerPositionedWaitingRoom receiving new packet waiting for position before
        //   LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION finished running
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        doReturn(null).when(appStateSpy).checkForTracking();
        locStorage.clearPacketsWaitingForPosition();

        // WHEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION runs
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        locTrackerSpy.releasePacketsWaitingForLocation();

        // THEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION
        // - runs once
        // - and is disabled
        joinWaitingThread(waitingThread_A);
        nRelease = 1;
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(any());
        assertFalse(taskReleasePackets.isActive());
    }


    /**
     * RELEASING PACKETS ON TURNING TRACKING OFF
     */
    @Test  // TODO 0: make test
    public void lt46_with_packetsWaiting_locatingAvailable_hasLastLocation__whenTrackingDisabled__releases_immediately_withLastLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test  // TODO 0: make test
    public void lt48_with_packetsWaiting_locatingNotAvailable_hasLastLocation__whenTrackingDisabled__releases_immediately_withLastLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test  // TODO 0: make test
    public void lt50_with_packetsWaiting_locatingNotAvailable_noLastLocation__whenTrackingDisabled__releases_immediately_withNullLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * RELEASING PACKETS ON LOCTRACKER STOP
     */
    @Test  // FIXME 0: fix test
    public void lt52_with_packetsWaiting_trackingOff__whenStop__releases_immediately_withNullLocation() {

        // MainLoop engine  --X--\--\-Y--------
        // engine           --X--\--\----------
        // savePositions    -------------------
        // releasePackets   --0----------------
        //                  --1-------2-------3

        timeoutMs_A =
                /* 1 */ (timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager) * 2
                /* 2 */ + intervalReleasePack * 2 + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalReleasePack * 2;

        prepTask(fConfig, false, 0, taskSavePositions);
        prepTask(fConfig, false, 0, 0, taskReleasePackets);


        // WITH
        // - tracking disabled
        // - non-null last good location available
        // - packet waiting for position scheduled
        // .......
        appStateSpy.makeProblem(EProblem.TRACKING_OFF);
        // .......
        final Location lastGoodLocation = makeLocationGps(2.02, 2.02, 200, null);
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();
        // ........
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);
        verify(locTrackerSpy, times(1)).releasePacketsWaitingForLocation();


        // WHEN - LocTracker stopped
        // ........
        locTrackerSpy.stop();


        // THEN
        // - RELEASE_PACKETS task is disabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is disabled
        // - LocTracker was called 1 time to release packets
        // - packet has been released
        // - with NULL location
        // .......
        assertFalse(taskReleasePackets.isActive());
        assertFalse(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        // ........
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // ........
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsNow();
        // ........
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // ........
        verify(waitingRoomSpy, times(1)).sendAllPackets(isNull());
    }

    @Test  // READY
    public void lt54_with_packetsWaiting_trackingOn_hasLastLocation__whenStop__releases_immediately_withLastLocation() {

        // MainLoop engine  --X--\--\-Y--------
        // engine           --X--\--\----------
        // savePositions    -------------------
        // releasePackets   --0----------------
        //                  --1-------2-------3

        timeoutMs_A =
                /* 1 */ (timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager) * 2
                /* 2 */ + intervalReleasePack * 2 + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalReleasePack * 2;

        prepTask(fConfig, false, 0, taskSavePositions);


        // WITH
        // - tracking on
        // - locating available
        // - LocationManager responding
        // - new locations having not sufficient accuracy
        // - but having some last good location (even though not accurate enough)
        // - packets waiting for location scheduled
        // .......
        doReturn(true).when(appStateSpy).isTrackingOn();
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // .......
        final Location badLocation = makeLocationGps(1.01, 1.01, 100, null);
        instrTestLocationManagerSpy.setMockLocation(badLocation);
        // ........
        final Location lastGoodLocation = makeLocationGps(2.02, 2.02, 200, null);
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);
        // ........
        int nPackets = 3;
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);
        schedulerPositionedSpy.scheduleEventReportId(EEventReport.MESSAGE_READ, 555);
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        verify(locTrackerSpy, times(3)).releasePacketsWaitingForLocation();
        // ........
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));

        // BEFORE LocTracker.stop()
        // - RELEASE_PACKETS task is enabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is enabled
        // - LocTracker was called 2 times to release packets
        // - packets are not sent yet
        // - LocationManager started and is running
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        assertTrue(taskReleasePackets.isActive());
        assertTrue(taskMainReleaseOnTimeout.isActive());
        // .......
        nRelease = 2;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        // .......
        verify(locTrackerSpy, never()).releaseWaitingPacketsNow();
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
        verify(waitingRoomSpy, never()).sendAllPackets(any(Location.class));
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        // .......
        verify(instrTestLocationManagerSpy, times(1)).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, never()).removeUpdates(any(LocationListener.class));
        reset(instrTestLocationManagerSpy);
        assertTrue(locReceiverSpy.isRunning());


        // WHEN LocTracker stop()
        locTrackerSpy.stop();


        // THEN
        // - RELEASE_PACKETS task is disabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is disabled
        // - RELEASE_PACKETS run exactly 1 time
        // - LocTracker has released the packets
        // - with last good location
        // - LocationManager is stopped
        // .......
        joinWaitingThread(waitingThread_B);
        // .......
        assertFalse(taskReleasePackets.isActive());
        // .......
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsNow();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        // .......
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(lastGoodLocation), locationToString(acLocation.getValue()));
        // .......
        verify(instrTestLocationManagerSpy, never()).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, times(1)).removeUpdates(any(LocationListener.class));
        assertFalse(locReceiverSpy.isRunning());
    }

    @Test  // READY
    public void lt56_with_packetsWaiting_trackingOn_noLastLocation__whenStop__releases_immediately_withNullLocation() {

        // MainLoop engine  --X--\--\-Y--------
        // engine           --X--\--\----------
        // savePositions    -------------------
        // releasePackets   --0----------------
        //                  --1-------2-------3

        timeoutMs_A =
                /* 1 */ (timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager) * 2
                /* 2 */ + intervalReleasePack * 2 + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalReleasePack * 2;

        prepTask(fConfig, false, 0, taskSavePositions);


        // WITH
        // - tracking on
        // - locating available
        // - LocationManager responding
        // - new locations having not sufficient accuracy
        // - and NO last good location
        // - packets waiting for location scheduled
        // .......
        doReturn(true).when(appStateSpy).isTrackingOn();
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // .......
        final Location badLocation = makeLocationGps(1.01, 1.01, 100, null);
        instrTestLocationManagerSpy.setMockLocation(badLocation);
        // ........
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);
        // ........
        int nPackets = 3;
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);
        schedulerPositionedSpy.scheduleEventReportId(EEventReport.MESSAGE_READ, 555);
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        verify(locTrackerSpy, times(3)).releasePacketsWaitingForLocation();
        // ........
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));

        // BEFORE LocTracker.stop()
        // - Info askTrackingUpdateStatus was called once
        // - Dialog AskTracking was never shown
        // - RELEASE_PACKETS task is enabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is enabled
        // - LocTracker was called 2 times to release packets
        // - packets are not sent yet
        // - locationManger is running
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        verify(infoSpy, times(nPackets)).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        reset(infoSpy, dialogsSpy);
        // .......
        assertTrue(taskReleasePackets.isActive());
        assertTrue(taskMainReleaseOnTimeout.isActive());
        // .......
        nRelease = 2;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        // .......
        verify(locTrackerSpy, never()).releaseWaitingPacketsNow();
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_LOCATION));
        verify(waitingRoomSpy, never()).sendAllPackets(any(Location.class));
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        // .......
        verify(instrTestLocationManagerSpy, times(1)).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, never()).removeUpdates(any(LocationListener.class));
        reset(instrTestLocationManagerSpy);
        assertTrue(locReceiverSpy.isRunning());


        // WHEN LocTracker stop()
        locTrackerSpy.stop();


        // THEN
        // - Dialog AskTracking was never shown
        // - RELEASE_PACKETS task is disabled
        // - MainLoop task RELEASE_LOCATION_PACKETS_ON_TIMEOUT is disabled
        // - RELEASE_PACKETS run exactly 1 time
        // - LocTracker has released the packets
        // - with last good location
        // - LocationManager is stopped
        // .......
        joinWaitingThread(waitingThread_B);
        // .......
        verify(infoSpy, never()).askTrackingUpdateStatus(anyInt(), isNull(), any(), any());
        verify(dialogsSpy, never()).askEnableTracking(anyBoolean(), anyInt(), isNull());
        // .......
        assertFalse(taskReleasePackets.isActive());
        // .......
        assertFalse(taskMainReleaseOnTimeout.isActive());
        assertFalse(taskMainReleaseOnRestored.isActive());
        // .......
        verify(locTrackerSpy, times(1)).releaseWaitingPacketsNow();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        // .......
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertNull(acLocation.getValue());
        // .......
        verify(instrTestLocationManagerSpy, never()).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
        verify(instrTestLocationManagerSpy, times(1)).removeUpdates(any(LocationListener.class));
        assertFalse(locReceiverSpy.isRunning());
    }


    /** RELEASING PACKETS SOON AFTER APP KILL AND RESTORE */
    @Test // FIXME 0: fix test
    public void lt58_with_packetsWaiting_locatingAvailable__whenLocTrackerCreated__releases_immediately_withNewLocation() {

        // ...........................................................
        // engine         --X--|kill|--X--c--------------
        // savePositions  -----|    |--0-----------------
        // releasePackets --0--|    |--0--\--------------
        //                --1----------2----3------------

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + intervalReleasePack * 3;
        timeoutMs_B = timeoutMs_A +
                /* 2 */ timeRestartLocManager
                /* 3 */ + intervalReleasePack + timeRunTasks + intervalReleasePack / 2;

        final Location expected = makeLocationGps(1.01, 1.01, 400, fConfig.MIN_LOCATION_ACCURACY);
        instrTestLocationManagerSpy.setMockLocation(expected);

        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);


        // LOC_TRACKER KILLED by OS AND CREATED ON SERVICE RECREATION
        // ...........................................................
        // WITH
        // - locating is available
        // - SchedulerPositioned has scheduled packets to be sent immediately with fresh location
        // - but the app (and LocTracker) was KILLED before releasing the packets
        // ........
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // ........
        final int nPackets = 2;
        schedulerPositionedSpy.scheduleConfirmMessageViewed(5); // now we schedule - the packet will land in storage
        schedulerPositionedSpy.scheduleEventReport(EEventReport.TRACKING_ON); // now we schedule - the packet will land in storage


        // WHEN app was killed
        // ........
        instrTestLocationManagerSpy.stopLoop(locReceiverGpsSpy);
        // ........
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));


        // AND WHEN app is recreated
        // - LocStorage is CREATED and reads from persistent on the phone
        // - LocTracker is CREATED
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        // ........
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));
        // ........
        locStorage = new LocStorage(mainSpy);
        final InstrTestLocTracker locTrackerNew = new InstrTestLocTracker(fConfig, utilsTimeSpy, appStateSpy, locStorage, locReceiverSpy, positionFactory, schedulerMailboxSpy, waitingRoomSpy, infoSpy);
        locTrackerNew.setMainLoop(mainLoopSpy);
        locReceiverSpy.setListener(locTrackerNew);
        locTrackerNew.startTaskLoop(null); // problems=null will make LocTracker check problems


        // THEN
        // - the waiting packets are released immediately
        // - with the last good location
        // .......
        joinWaitingThread(waitingThread_B);
        // .......
        nRelease = 1;
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(expected), locationToString(acLocation.getValue()));
    }

    @Test // READY
    public void lt60_with_packetsWaiting_locatingNotAvailable_hasLastLocation__whenLocTrackerCreated__releases_immediately_withLastLocation() {

        // ...........................................................
        // engine         --X--|kill|--------------------
        // savePositions  -----|    |--0-----------------
        // releasePackets --0--|    |--1-----------------
        //                --1----------2-----------------

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + intervalReleasePack * 3;
        timeoutMs_B = timeoutMs_A +
                /* 2 */ timeRestartLocManager
                /* 3 */ + intervalReleasePack + timeRunTasks + intervalReleasePack / 2;

        instrTestLocationManagerSpy.setMockLocation(null);
        final Location expected = makeLocationGps(1.01, 1.01, 400, fConfig.MIN_LOCATION_ACCURACY);
        doReturn(expected).when(locReceiverSpy).getLastGoodLocation();

        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);


        // LOC_TRACKER KILLED by OS AND CREATED ON SERVICE RECREATION
        // ...........................................................
        // WITH
        // - locating is available before kill
        // - SchedulerPositioned has scheduled packets to be sent immediately with fresh location
        // - but the app (and LocTracker) was KILLED before releasing the packets
        // - locating become NOT available while app was dead
        // - but tracking is still ON
        // ........
        locStorage.setTrackingEnabled(true);
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // ........
        final int nPackets = 2;
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        schedulerPositionedSpy.scheduleEventReportId(EEventReport.TRACKING_ON, 333);
        // ........
        instrTestLocationManagerSpy.stopLoop(locReceiverGpsSpy);
        reset(instrTestLocationManagerSpy);
        // ........
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.SIGNAL_LOST, EProblem.PERMISSION_LOC_OFF));
        assertFalse(appStateSpy.isLocatingAvailableCheck());
        // ........
        assertTrue(appStateSpy.isTrackingOn());


        // WHEN app is recreated
        // - LocStorage is CREATED and reads from persistent on the phone
        // - LocTracker is CREATED
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        // ........
        LocStorage locStorageChecker = new LocStorage(mainSpy);
        assertEquals(nPackets, locStorageChecker.getPacketsWaitingForPosition().size());
        assertTrue(locStorageChecker.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorageChecker.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorageChecker.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));
        // ........
        final InstrTestLocTracker locTrackerNew = new InstrTestLocTracker(fConfig, utilsTimeSpy, appStateSpy, locStorage, locReceiverSpy, positionFactory, schedulerMailboxSpy, waitingRoomSpy, infoSpy);
        locTrackerNew.setMainLoop(mainLoopSpy);
        locReceiverSpy.setListener(locTrackerNew);
        locTrackerNew.startTaskLoop(null); // problems=null will make LocTracker check problems


        // THEN
        // - the waiting packets are released immediately
        // - with the last good location
        // - LocationManager never starts
        // .......
        nRelease = 1;
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(expected), locationToString(acLocation.getValue()));
        // .......
        verify(instrTestLocationManagerSpy, never()).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
    }

    @Test  // TODO 0: make test
    public void lt62_with_packetsWaiting_locatingNotAvailable_noLastLocation__whenLocTrackerCreated__releases_immediately_withNullLocation() {

        // ...........................................................
        // engine         --X--|kill|--------------------
        // savePositions  -----|    |--0-----------------
        // releasePackets --0--|    |--1-----------------
        //                --1----------2-----------------

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + intervalReleasePack * 3;
        timeoutMs_B = timeoutMs_A +
                /* 2 */ timeRestartLocManager
                /* 3 */ + intervalReleasePack + timeRunTasks + intervalReleasePack / 2;

        instrTestLocationManagerSpy.setMockLocation(null);
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();

        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);


        // LOC_TRACKER KILLED by OS AND CREATED ON SERVICE RECREATION
        // ...........................................................
        // WITH
        // - locating is available before kill
        // - SchedulerPositioned has scheduled packets to be sent immediately with fresh location
        // - but the app (and LocTracker) was KILLED before releasing the packets
        // - locating become NOT available while app was dead
        // - but tracking is still ON
        // ........
        locStorage.setTrackingEnabled(true);
        appStateSpy.killProblemsAll();
        assertTrue(appStateSpy.isLocatingAvailableCheck());
        // ........
        final int nPackets = 2;
        schedulerPositionedSpy.scheduleCurrentPositionReport();
        schedulerPositionedSpy.scheduleEventReportId(EEventReport.TRACKING_ON, 333);
        // ........
        instrTestLocationManagerSpy.stopLoop(locReceiverGpsSpy);
        reset(instrTestLocationManagerSpy);
        // ........
        assertEquals(nPackets, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.SIGNAL_LOST, EProblem.PERMISSION_LOC_OFF));
        assertFalse(appStateSpy.isLocatingAvailableCheck());
        // ........
        assertTrue(appStateSpy.isTrackingOn());


        // WHEN app is recreated
        // - LocStorage is CREATED and reads from persistent on the phone
        // - LocTracker is CREATED
        // ........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        // ........
        LocStorage locStorageChecker = new LocStorage(mainSpy);
        assertEquals(nPackets, locStorageChecker.getPacketsWaitingForPosition().size());
        assertTrue(locStorageChecker.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_LOCATION), false));
        assertEquals(1, locStorageChecker.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_LOCATION), 0));
        assertTrue(0 < locStorageChecker.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_LOCATION)));
        // ........
        final InstrTestLocTracker locTrackerNew = new InstrTestLocTracker(fConfig, utilsTimeSpy, appStateSpy, locStorage, locReceiverSpy, positionFactory, schedulerMailboxSpy, waitingRoomSpy, infoSpy);
        locTrackerNew.setMainLoop(mainLoopSpy);
        locReceiverSpy.setListener(locTrackerNew);
        locTrackerNew.startTaskLoop(null); // problems=null will make LocTracker check problems


        // THEN
        // - the waiting packets are released immediately
        // - with the last good location
        // - LocationManager never starts
        // .......
        nRelease = 1;
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertNull(acLocation.getValue());
        // .......
        verify(instrTestLocationManagerSpy, never()).requestLocationUpdates(anyString(), anyLong(), anyFloat(), any());
    }


    /** RELEASING PACKETS LONG AFTER APP KILL AND RESTORE */
    @Test  // TODO 0: make test
    public void lt64_with_packetsWaiting_locatingAvailable_longKilled__whenLocTrackerCreated__releases_immediately_withNullLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test  // TODO 0: make test
    public void lt66_with_packetsWaiting_locatingNotAvailable_hasLastLocation_longKilled__whenLocTrackerCreated__releases_immediately_withNullLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test  // TODO 0: make test
    public void lt68_with_packetsWaiting_locatingNotAvailable_noLastLocation_longKilled__whenLocTrackerCreated__releases_immediately_withNullLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}