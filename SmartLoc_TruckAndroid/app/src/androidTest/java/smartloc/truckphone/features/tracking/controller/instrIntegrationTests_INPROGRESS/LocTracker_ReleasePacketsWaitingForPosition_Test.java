package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import android.location.Location;
import android.location.LocationManager;

import org.junit.Ignore;
import org.junit.Test;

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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.features.tracking.controller.ELocTask.RELEASE_PACKETS_WITH_POSITION;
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
        doReturn(false).when(waitingRoomSpy).hasSuccess(RELEASE_PACKETS_WITH_POSITION);

        // WHEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION runs
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        locTrackerSpy.releasePacketsWaitingForPosition();

        // THEN - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION
        // - keeps running
        // - remains enabled
        joinWaitingThread(waitingThread_A);
        nRelease = 3;
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(any());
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
        nRelease = 1;
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(any());
        assertFalse(releasePackets.isActive());
    }


    /**
     * SCHEDULING PACKET WITH LOCATION
     */
    @Test
    public void j12_with_locatingNotAvailable_andHasLastLocation__whenScheduled__releases_immediately_withLastLocation() {

        doNothing().when(infoSpy).askTrackingUpdateStatus(anyInt(), anyInt(), any(ProblemArr.class), any(Info.EShowAskEnableTracking.class));


        // WITH
        // - locating is NOT available
        // - LocReceiver HAS good location
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.NETWORK_OFF));
        assertFalse(locReceiverSpy.isLocatingAvailable(appStateSpy.checkForTracking()));
        // ........
        Location lastGoodLocation = makeLocationGps(49.0, 10.0, 700, fConfig.MIN_LOCATION_ACCURACY - 5);
        String expected = locationToString(lastGoodLocation);
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();


        // WHEN
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);


        // THEN
        // - the waiting packets are released immediately
        // - with the last good location
        // .......
        nRelease = 1;
        verify(locTrackerSpy, times(nRelease)).releasePacketsWaitingForPosition();
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(expected, locationToString(acLocation.getValue()));
    }

    @Test
    public void j14_with_locatingNotAvailable_andNoLastLocation__whenScheduled__releases_immediately_withTimestampOnly() {

        doNothing().when(infoSpy).askTrackingUpdateStatus(anyInt(), anyInt(), any(ProblemArr.class), any(Info.EShowAskEnableTracking.class));


        // WITH
        // - locating is NOT available
        // - LocReceiver has NO good location
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.NETWORK_OFF));
        assertFalse(locReceiverSpy.isLocatingAvailable(appStateSpy.checkForTracking()));
        // ........
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();


        // WHEN
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5);


        // THEN
        // - the waiting packets are released immediately
        // - with the last good location
        // .......
        nRelease = 1;
        verify(locTrackerSpy, times(nRelease)).releasePacketsWaitingForPosition();
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertNull(acLocation.getValue());
    }

    @Test
    public void j16_with_locatingAvailable_locWithoutAccuracy__releases_after5Reps_withTheLocation() {

        // TU PRZERWAŁEM - finish the test

        // ...........................................................
        // engine         --S--\--\--\--\--Y-------
        // savePositions  -------------------------
        // releasePackets --0--\--\--\--\--\-------
        //                --1-------------2-------3

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + (intervalReleasePack + timeRunTasks) * (nRepsRelease - 1) + intervalReleasePack / 3;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + (intervalReleasePack + timeRunTasks) * 3;

        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED), anyBoolean(), anyBoolean());
        doNothing().when(mainLoopSpy).disableTask(eq(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED));
        prepTask(fConfig, false, 0, savePositions);

        // WITH
        // - locating available
        // - Location without accuracy supplied
        // .......
        appStateSpy.killProblemsAll();
        assertTrue(locReceiverSpy.isLocatingAvailable(appStateSpy.checkForTracking()));
        // .......
        final Location location4 = makeLocationGps(1.04, 2.04, 400, null);
        final Location location5 = makeLocationGps(1.05, 2.05, 500, null);
        instrTestLocationManagerSpy.setLocations(LocationManager.GPS_PROVIDER,
                makeLocationGps(1.01, 2.01, 100, null),
                makeLocationGps(1.02, 2.02, 200, null),
                makeLocationGps(1.03, 2.03, 300, null),
                location4,
                location5,
                makeLocationGps(10.99, 20.99, 600, null) // this one should never be delivered
                );
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);


        // WHEN packet waiting for location scheduled
        // ........
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5); // now we schedule - the packet will land in storage
        // ........
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));


        // THEN

        // BEFORE 5 REPS
        // - release packets was called by SchedulerPositioned once
        // - RELEASE_PACKETS task is enabled
        // - LocTracker tries to release packets
        // - but never releases them because the location has no accuracy
        // .......
        joinWaitingThread(waitingThread_A);
        // .......
        assertTrue(releasePackets.isActive());
        assertFalse(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        // .......
        verify(locTrackerSpy, times(1)).releasePacketsWaitingForPosition();
        nRelease = 4;
        verify(locTrackerSpy, times(nRelease)).releaseWaitingPacketsTaskCallback();
        assertEquals(locationToString(location4), locationToString(locTrackerSpy.getInput()));
        // .......
        verify(waitingRoomSpy, never()).sendAllPackets(any(Location.class));
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());


        // AFTER 5-TH REP
        // - release packets was never called by SchedulerPositioned again
        // - RELEASE_PACKETS task is disabled
        // - RELEASE_PACKETS run exactly Config.N_REPS_RELEASE_PACKETS times
        // - LocTracker has released the packets
        // - with location having no accuracy
        // .......
        joinWaitingThread(waitingThread_B);
        // .......
        assertFalse(releasePackets.isActive());
        assertTrue(waitingRoomSpy.hasSuccess(RELEASE_PACKETS_WITH_POSITION));
        // .......
        verify(locTrackerSpy, times(nRepsRelease)).releaseWaitingPacketsTaskCallback();
        verify(waitingRoomSpy, times(1)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(locationToString(location5), locationToString(acLocation.getValue()));
        // .......
        assertFalse(locReceiverSpy.isRunning());
    }

    @Test
    public void j18_with_locatingAvailable_accuracyTooLow_andNotImproved__whenScheduled__releases_after5Reps_withTheLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j20_with_locatingAvailable_accuracyTooLow_andImproved__whenScheduled__releases_inMidRep_withTheLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j22_with_locatingAvailable_accuracyGood__whenScheduled__releases_inFistRep_withTheLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j24_with_locatingAvailable__whenOnLocationChangedNeverCalled__whenScheduled__releases_afterTimeout_with_lastGoodLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * RELEASING PACKETS ON LOCTRACKER STOP
     */
    @Test
    public void l26_with_hasLastLocation__whenStop__releases_immediately_withLastLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void l28_with_noLastLocation__whenStop__releases_immediately_withTimestampOnly() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * ENABLE TASK "RELEASE_PACKETS_WAITING_FOR_POSITION"
     */
    // =============================================================================================
    @Ignore("Change of functionality - when app stops all waiting packets are now released immediately")
    @Test
    public void m20_with_packetsWaiting_locatingAvailable__whenLocTrackerCreated__packetsReleaseImmediately_withNewLoc() {

        // ...........................................................
        // engine         --S----\--------------
        // savePositions  ----------------------
        // releasePackets --0----\--------------
        //                --1------2------------

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack + intervalReleasePack / 2;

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
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));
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
        nRelease = 1;
        verify(locTrackerSpy, times(nRelease)).releasePacketsWaitingForPosition();
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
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
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));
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
        nRelease = 1;
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
        assertEquals(0, locStorage.getPacketsWaitingForPosition().size());
        // .......
        assertEquals(expected, locationToString(acLocation.getValue()));
    }

    @Ignore("Change of functionality - when app stops all waiting packets are now released immediately")
    @Test
    public void m21_with_packetsWaiting_locatingNotAvailable_hasLastLoc__whenLocTrackerCreated__packetsReleaseImmediately_withLastLoc() {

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
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WITH_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WITH_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WITH_POSITION)));
        // ........
        appStateSpy.prepProblems(makeProblemArr(EProblem.GPS_OFF, EProblem.NETWORK_OFF));
        assertFalse(locReceiverSpy.isLocatingAvailable(appStateSpy.checkForTracking()));
        // ........
        doReturn(lastGoodLocation).when(locReceiverSpy).getLastGoodLocation();


        // WHEN
        // - LocTracker is started
//        waitingThread_A = justStartWaiting(timeoutMs_A);
        locTrackerSpy.startTaskLoop(null); // problems=null will make LocTracker check problems

        // THEN
        // - the waiting packets are released immediately
        // - with the last good location
//        // .......
//        joinWaitingThread(waitingThread_A);
        // .......
        nRelease = 1;
        verify(locTrackerSpy, times(nRelease)).releasePacketsWaitingForPosition();
        verify(waitingRoomSpy, times(nRelease)).sendAllPackets(acLocation.capture());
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

    @Ignore("Change of functionality - when app stops all waiting packets are now released immediately")
    @Test
    public void m22_with_packetsWaiting_noFreshLoc_locatingNotAvailable__whenLocTrackerCreated__packetsReleaseImmediately_locationNull() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Ignore("Change of functionality - when app stops all waiting packets are now released immediately")
    @Test
    public void m24_with_noPacketsWaiting_andLocTrackerKilledBeforeRelease__when_LocTrackerCreated__RELEASEPACKETSWAITING_isNotEnabled() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}