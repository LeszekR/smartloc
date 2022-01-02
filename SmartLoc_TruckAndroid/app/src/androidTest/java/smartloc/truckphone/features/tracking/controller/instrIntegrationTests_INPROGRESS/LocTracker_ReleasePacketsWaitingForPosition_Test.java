package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import android.location.Location;

import org.jetbrains.annotations.NotNull;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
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
     * ENABLE TASK "RELEASE_PACKETS_WAITING_FOR_POSITION"
     */
    // =============================================================================================
    @Test
    public void j18_with_packetsWaiting_andFreshLocation__when_LocTrackerCreated__packetsReleaseImmediately_withTheLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);

        // TU PRZERWAŁEM - finish the test
//        Location location = InstrTestUtils.makeLocationGps(18.0, 52.0, 500);
//        doReturn(location).when(locReceiverSpy).getLastGoodLocation();
//        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j20_with_packetsWaiting_noFreshLoc_andLocatingAvailable__whenLocTrackerCreated__packetsReleaseImmediately_withNewLoc() {

        // ...........................................................
        // engine         --S----\--------------
        // savePositions  ----------------------
        // releasePackets --0----\--------------
        //                --1----------------2--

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
        // - and LocReceiver has NO good location
        // - and locating is available
        schedulerPositionedSpy.scheduleConfirmMessageReceived(5); // now we schedule - the packet will land in storage
        locTrackerSpy.stop();
        // ........
        assertEquals(1, locStorage.getPacketsWaitingForPosition().size());
        assertTrue(locStorage.readActive(makeStorageId_active(RELEASE_PACKETS_WAITING_FOR_POSITION), false));
        assertEquals(1, locStorage.readNreps(makeStorageId_nReps(RELEASE_PACKETS_WAITING_FOR_POSITION), 0));
        assertTrue(0 < locStorage.readTimeNextRun(makeStorageId_timeNextRun(RELEASE_PACKETS_WAITING_FOR_POSITION)));
        // ........
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        // ........
        appStateSpy.killProblemsAll();


        // WHEN
        // - LocTracker is started
        waitingThread_A = justStartWaiting(timeoutMs_A);
        locTrackerSpy.startTaskLoop(null);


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
        // - and LocReceiver has NO good location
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
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        // ........
        appStateSpy.killProblemsAll();


        // WHEN
        // - LocTracker is CREATED (app was killed and now is recreated)
        waitingThread_A = justStartWaiting(timeoutMs_A);
        final InstrTestLocTracker locTrackerNew = new InstrTestLocTracker(fConfig, utilsTimeSpy, appStateSpy, locStorage, locReceiverSpy, positionFactory, schedulerMailboxSpy, waitingRoomSpy, infoSpy);
        locTrackerNew.setMainLoop(mainLoopSpy);
        locReceiverSpy.setListener(locTrackerNew);
        locTrackerNew.startTaskLoop(null);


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
    public void j22_with_packetsWaiting_noFreshLoc_locatingNotAvailable__whenLocTrackerCreated__packetsReleaseImmediately_locationNull() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j24_with_noPacketsWaiting_andLocTrackerKilledBeforeRelease__when_LocTrackerCreated__RELEASEPACKETSWAITING_isNotEnabled() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    // =============================================================================================
    @NotNull
    private String locationToString(Location actLoc) {
        return actLoc.getLatitude() + "-" + actLoc.getLongitude() + " " + actLoc.getTime();
    }
}