package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import org.junit.Test;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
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

    // TU PRZERWAŁEM
    // use:
    // http://robolectric.org/extending/
    // https://www.vogella.com/tutorials/Robolectric/article.html
    // https://stackoverflow.com/questions/7250086/how-does-exactly-custom-shadow-objects-work-in-robolectric


    /**
     * DISABLE TASK "RELEASE_PACKETS_WAITING_FOR_POSITION"
     */
    // =============================================================================================
    @Test
    public void d02_with_hasPacketsWaitingPosition_andRELEASEPACKETSWAITING_isActive__doesntDeactivateIt() {

        // ...........................................................
        // engine_____    --S----\----\----\----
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

        // WHEN
        // - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION runs
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        locTrackerSpy.releasePacketsWaitingForPosition();

        // THEN
        // - LocTracker task RELEASE_PACKETS_WAITING_FOR_POSITION remains enabled
        joinWaitingThread(waitingThread_A);
        assertTrue(releasePackets.isActive());
        nReleasePack = 3;
        verify(waitingRoomSpy, times(nReleasePack)).sendAllPackets(any());
    }

    @Test
    public void d04_with_noPacketsWaitingPosition_RELEASEPACKETSWAITING_isActive__itsDeactivated_andIntervalSlowsDown() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /**
     * ENABLE TASK "RELEASE_PACKETS_WAITING_FOR_POSITION"
     */
    // =============================================================================================
    @Test
    public void f06_when_packetsWaitingPosition_scheduled_andLocTracker_killedBeforeReleasePackets_andLocTracker_created__RELEASEPACKETSWAITING_runsImmediately() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f08_when_noPacketsWaitingPosition_scheduled_andLocTracker_killedBeforeReleasePackets_andLocTracker_created__RELEASEPACKETSWAITING_isNotEnabled() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}