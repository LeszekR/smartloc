package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import org.junit.Test;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.RELEASE_PACKETS_IF_TIMEOUT_EXPIRED;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;


public class LocTracker_ReleasePacketsWaitingForPosition_Test extends InstrTestBase_LocTracker {

    // TU PRZERWAŁEM
    // TODO 0 PRIORITY: learn about threading, locationRequest with PendingIntent (for release packets)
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

        InstrTestUtils.prepTask(fConfig, false, 0, savePositions);
        InstrTestUtils.prepTask(fConfig, false, 0, 0, releasePackets);
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED), anyBoolean(), anyBoolean());


        // WITH
        // - no fresh location
        // - no problems for tracking - LocationManager should deliver good location
        // - SchedulerPositionedWaitingRoom receiving new packet waiting for position before
        //   LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION finished running
        doReturn(null).when(locReceiverSpy).getLastGoodLocation();
        doReturn(null).when(appStateSpy).checkForTracking();
        doReturn(false).when(waitingRoomSpy).hasSuccess(ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION);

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
        // engine_____    --S----\--------------
        // savePositions  ----------------------
        // releasePackets --0----\--------------
        //                --1----------------2--

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack * 3 + intervalReleasePack / 2;

        InstrTestUtils.prepTask(fConfig, false, 0, savePositions);
        InstrTestUtils.prepTask(fConfig, false, 0, 0, releasePackets);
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
    public void f06_when_packetsWaitingPosition_scheduled_andLocTracker_killedBeforeReleasePackets_andLocTracker_created__RELEASEPACKETSWAITING_runsImmediately() {

        // TU PRZERWAŁEM - DOKOŃCZYĆ TEST
        // ...........................................................
        // engine_____    --S----\--------------
        // savePositions  ----------------------
        // releasePackets --0----\--------------
        //                --1----------------2--

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalReleasePack * 3 + intervalReleasePack / 2;

        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED), anyBoolean(), anyBoolean());

        // LOC_TRACKER KILLED
        // ...........................................................
        // WITH
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        // - but the app (and LocTracker) was KILLED before releasing the packets
        doNothing().when(locTrackerSpy).releasePacketsWaitingForPosition();
        schedulerPositionedSpy.scheduleConfirmMessageViewed(15);
        assertNotNull(locStorage.getPacketsWaitingForPosition());

        // WHEN
        // - LocTracker is CREATED
        final LocTracker locTrackerSpyNew = spy(new LocTracker(fConfig, utilsTimeSpy, appStateSpy, locStorage, locReceiverSpy, positionFactory, schedulerMailboxSpy, waitingRoomSpy, infoSpy));

        // THEN
        // - the waiting packets are released immediately


        // LOC_TRACKER STOPPED
        // ...........................................................
        // WITH
        // - SchedulerPositioned scheduled packet to be sent immediately with fresh location
        // - but LocTracker was STOPPED before releasing the packets

        // WHEN
        // - LocTracker is STARTED

        // THEN
        // - the waiting packets are released immediately
    }

    @Test
    public void f08_when_noPacketsWaitingPosition_scheduled_andLocTracker_killedBeforeReleasePackets_andLocTracker_created__RELEASEPACKETSWAITING_isNotEnabled() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}