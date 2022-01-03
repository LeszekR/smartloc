package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import android.location.Location;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.features.tracking.controller.ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_active;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_nReps;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_timeNextRun;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.RELEASE_PACKETS_IF_TIMEOUT_EXPIRED;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils.locationToString;
import static smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils.makeLocationGps;
import static smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils.makeProblemArr;
import static smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils.prepTask;


public class LocTracker_ReleasePacketsWaitingForPosition_Test extends InstrTestBase_LocTracker {

    // TU PRZERWAŁEM
    // TODO 0 PRIORITY: learn about threading, locationRequest with PendingIntent (for release_packets_wating)
    //  https://developer.android.com/reference/java/util/concurrent/Executor
    //  https://developer.android.com/reference/android/location/LocationRequest


    /**
     * DISABLE TASK "RELEASE_PACKETS_WAITING_FOR_POSITION"
     */
    // =============================================================================================
    @Test
    public void d02_with_hasPacketsWaitingPosition_andRELEASEPACKETSWAITING_isActive__doesntDeactivateIt() {

        // ...........................................................
        // engine         --S----\----\----\----
        // savePositions  ----------------------
        // releasePackets --0----\----\----\----
        //                --1----------------2--

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack * 3 + intervalReleasePack / 2;

        prepTask(fConfig, false, 0, savePositions);
        prepTask(fConfig, false, 0, 0, releasePackets);
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED), anyBoolean(), anyBoolean());


        // WITH
        // - no fresh location
        // - no problems for tracking - LocationManager should deliver good location
        // - SchedulerPositionedWaitingRoom receiving new packet waiting for position before
        //   LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION finished running
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        doReturn(null).when(appStateSpy).checkForTracking();
        doReturn(false).when(waitingRoomSpy).hasSuccess(RELEASE_PACKETS_WAITING_FOR_POSITION);

        // WHEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION runs
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        locTrackerSpy.releasePacketsWaitingForPosition();

        // THEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION
        // - keeps running
        // - remains enabled
        joinWaitingThread(waitingThread_A);
        nReleasePack = 3;
        verify(waitingRoomSpy, times(nReleasePack)).sendAllPackets(any());
        assertTrue(releasePackets.isActive());
    }

    @Test
    public void d04_with_noPacketsWaitingPosition_RELEASEPACKETSWAITING_isActive__itsDeactivated_andIntervalSlowsDown() {

        // ...........................................................
        // engine         --S----\--------------
        // savePositions  ----------------------
        // releasePackets --0----\--------------
        //                --1----------------2--

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack * 3 + intervalReleasePack / 2;

        prepTask(fConfig, false, 0, savePositions);
        prepTask(fConfig, false, 0, 0, releasePackets);
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED), anyBoolean(), anyBoolean());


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
        locTrackerSpy.releasePacketsWaitingForPosition();

        // THEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION
        // - runs once
        // - and is disabled
        joinWaitingThread(waitingThread_A);
        nReleasePack = 1;
        verify(waitingRoomSpy, times(nReleasePack)).sendAllPackets(any());
        assertFalse(releasePackets.isActive());
    }


    /**
     * RUN IMMEDIATELY TASK "RELEASE_PACKETS_WAITING_FOR_POSITION"
     */
    // =============================================================================================
    @Test
    public void j18_with_locatingNotAvailable_hasFreshLocation__whenPacketsScheduled__packetReleaseImmediately_withTheLocation() {

        doNothing().when(infoSpy).askTrackingUpdateStatus(anyInt(), anyInt(), any(ProblemArr.class), any(Info.EShowAskEnableTracking.class));
        Location lastGoodLocation = makeLocationGps(49.0, 10.0, 700, 30f);
        String expected = locationToString(lastGoodLocation);


        // WITH
        // - locating is NOT available
        // - LocReceiver HAS good location
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.NETWORK_OFF));
        assertFalse(locReceiverSpy.isLocatingAvailable(appStateSpy.checkForTracking()));
        // ........
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();


        // WHEN
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);


        // THEN
        // - the waiting packets are released immediately
        // - with the last good location
        // .......
        nReleasePack = 1;
        verify(locTrackerSpy, times(nReleasePack)).releasePacketsWaitingForPosition();
        verify(waitingRoomSpy, times(nReleasePack)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(expected, locationToString(acLocation.getValue()));
    }

    @Test
    public void j19_with__locatingNotAvailable_noFreshLoc__whenPacketScheduled__packetReleaseImmediately_locationNull() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * ENABLE TASK "RELEASE_PACKETS_WAITING_FOR_POSITION"
     */
    // =============================================================================================
    @Test
    public void j20_with_packetsWaiting_locatingAvailable__whenLocTrackerCreated__packetsReleaseImmediately_withNewLoc() {

        // ...........................................................
        // engine         --S----\--------------
        // savePositions  ----------------------
        // releasePackets --0----\--------------
        //                --1------2------------

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack + intervalReleasePack / 2;

        ArgumentCaptor<Location> acLocation = ArgumentCaptor.forClass(Location.class);
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED), anyBoolean(), anyBoolean());
        doNothing().when(mainLoopSpy).disableTask(eq(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED));
        String expected = locationToString(instrTestLocationManagerSpy.mockLocation);


        // LOC_TRACKER STOPPED
        // ...........................................................
        // WITH
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        // - but the app (and LocTracker) was KILLED before releasing the packets
        // - and locating is available
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5); // now we schedule - the packet will land in storage
        locTrackerSpy.stop();
        // ........
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WAITING_FOR_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WAITING_FOR_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WAITING_FOR_POSITION)));
        // ........
        appStateSpy.killProblemsAll();
        assertTrue(locReceiverSpy.isLocatingAvailable(appStateSpy.checkForTracking()));


        // WHEN
        // - LocTracker is started
        waitingThread_A = justStartWaiting(timeoutMs_A);
        locTrackerSpy.startTaskLoop(null); // problems=null will make LocTracker check problems


        // THEN
        // - the waiting packets are released immediately
        // - with the last good location
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        nReleasePack = 1;
        verify(locTrackerSpy, times(nReleasePack)).releasePacketsWaitingForPosition();
        verify(waitingRoomSpy, times(nReleasePack)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(expected, locationToString(acLocation.getValue()));
        reset(waitingRoomSpy);


        // LOC_TRACKER KILLED
        // ...........................................................
        // WITH
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        // - but the app (and LocTracker) was KILLED before releasing the packets
        // - and locating is available
        schedulerPositionedSpy.scheduleConfirmMessageViewed(5); // now we schedule - the packet will land in storage
        schedulerPositionedSpy.scheduleEventReport(EEventReport.TRACKING_ON); // now we schedule - the packet will land in storage
        locTrackerSpy.stop();
        // ........
        assertEquals(2, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WAITING_FOR_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WAITING_FOR_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WAITING_FOR_POSITION)));
        // ........
        appStateSpy.killProblemsAll();
        assertTrue(locReceiverSpy.isLocatingAvailable(appStateSpy.checkForTracking()));


        // WHEN
        // - LocTracker is CREATED (app was killed and now is recreated)
        waitingThread_A = justStartWaiting(timeoutMs_A);
        final InstrTestLocTracker locTrackerNew = new InstrTestLocTracker(fConfig, utilsTimeSpy, appStateSpy, locStorage, locReceiverSpy, positionFactory, schedulerMailboxSpy, waitingRoomSpy, infoSpy);
        locTrackerNew.setMainLoop(mainLoopSpy);
        locReceiverSpy.setListener(locTrackerNew);
        locTrackerNew.startTaskLoop(null); // problems=null will make LocTracker check problems


        // THEN
        // - the waiting packets are released immediately
        // - with the last good location
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        nReleasePack = 1;
        verify(waitingRoomSpy, times(nReleasePack)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(expected, locationToString(acLocation.getValue()));
    }

    @Test
    public void j21_with_packetsWaiting_locatingNotAvailable_hasLastLoc__whenLocTrackerCreated__packetsReleaseImmediately_withLastLoc() {

        // TU PRZERWAŁEM - PATRZ TO-DO PONIŻEJ
        // TODO 0: refactor! packets waiting for location must be released immediately with null
        //  location or last good location on LocTracker.stop() or app-kill.

//        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED), anyBoolean(), anyBoolean());
//        doNothing().when(mainLoopSpy).disableTask(eq(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED));
        doNothing().when(infoSpy).askTrackingUpdateStatus(anyInt(), anyInt(), any(ProblemArr.class), any(Info.EShowAskEnableTracking.class));
        Location lastGoodLocation = makeLocationGps(49.0, 10.0, 700, 30f);
        String expected = locationToString(lastGoodLocation);


        // LOC_TRACKER STOPPED
        // ...........................................................
        // WITH
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        // - but the app (and LocTracker) was KILLED before releasing the packets
        // - and locating is NOT available
        // - and HAS fresh location
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5); // now we schedule - the packet will land in storage
        // ........
        locTrackerSpy.stop();  // we stop LocTracker imitating app killed before the task run
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WAITING_FOR_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WAITING_FOR_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WAITING_FOR_POSITION)));
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.NETWORK_OFF));
        assertFalse(locReceiverSpy.isLocatingAvailable(appStateSpy.checkForTracking()));
        // ........
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();


        // WHEN
        // - LocTracker is started
//        waitingThread_A = justStartWaiting(timeoutMs_A);
        locTrackerSpy.startTaskLoop(null); // problems=null will make LocTracker check problems

        // TU PRZERWAŁEM - with locating NOT available LocationManager will never call releasePackets
        //  hence here we must test MainLoop calling it after timeout? But will MainLoop do it after
        //  app was recreated?

        // THEN
        // - the waiting packets are released immediately
        // - with the last good location
//        // .......
//        joinWaitingThread(waitingThread_A);
        // .......
        nReleasePack = 1;
        verify(locTrackerSpy, times(nReleasePack)).releasePacketsWaitingForPosition();
        verify(waitingRoomSpy, times(nReleasePack)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(expected, locationToString(acLocation.getValue()));
        reset(waitingRoomSpy);


//        // LOC_TRACKER KILLED
//        // ...........................................................
//        // WITH
//        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
//        // - but the app (and LocTracker) was KILLED before releasing the packets
//        // - and locating is available
//        schedulerPositionedSpy.scheduleConfirmMessageViewed(5); // now we schedule - the packet will land in storage
//        schedulerPositionedSpy.scheduleEventReport(EEventReport.TRACKING_ON); // now we schedule - the packet will land in storage
//        locTrackerSpy.stop();
//        // ........
//        assertEquals(2, locStorage.getPacketsWaitingForPosition().size());
//        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WAITING_FOR_POSITION), false));
//        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WAITING_FOR_POSITION), 0));
//        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WAITING_FOR_POSITION)));
//        // ........
//        appStateSpy.killProblemsAll();
//        assertTrue(locReceiverSpy.isLocatingAvailable(appStateSpy.checkForTracking()));
//
//
//        // WHEN
//        // - LocTracker is CREATED (app was killed and now is recreated)
//        waitingThread_A = justStartWaiting(timeoutMs_A);
//        final InstrTestLocTracker locTrackerNew = new InstrTestLocTracker(fConfig, utilsTimeSpy, appStateSpy, locStorage, locReceiverSpy, positionFactory, schedulerMailboxSpy, waitingRoomSpy, infoSpy);
//        locTrackerNew.setMainLoop(mainLoopSpy);
//        locReceiverSpy.setListener(locTrackerNew);
//        locTrackerNew.startTaskLoop(null); // problems=null will make LocTracker check problems
//
//
//        // THEN
//        // - the waiting packets are released immediately
//        // - with the last good location
//        // .......
//        joinWaitingThread(waitingThread_A);
//        // .......
//        nReleasePack = 1;
//        verify(waitingRoomSpy, times(nReleasePack)).sendAllPackets(acLocation.capture());
//        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
//        // .......
//        assertEquals(expected, locationToString(acLocation.getValue()));
    }

    @Test
    public void j22_with_packetsWaiting_noFreshLoc_locatingNotAvailable__whenLocTrackerCreated__packetsReleaseImmediately_locationNull() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j24_with_noPacketsWaiting_andLocTrackerKilledBeforeRelease__when_LocTrackerCreated__RELEASEPACKETSWAITING_isNotEnabled() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}