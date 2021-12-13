package smartloc.truckphone.features.tracking.controllerTest.locTrackerTest.integrationTests_INPROGRESS;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.unitTestImplementations.unitTestSuperclasses.UnitTestBaseRobo_LocTracker;
import smartloc.truckphone.unitTestTools.EUnitTestException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.truckphone.unitTestTools.UnitTestUtils.prepTask;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerIntegr_StartStopSpeed_Test extends UnitTestBaseRobo_LocTracker {

    private final String TAG = getClass().getSimpleName();


    /** SAVING POSITIONS */
    // =============================================================================================
    @Test
    public void d01_withTrackingPossible__savesPosition_AtRegularInterval() {

        // ...........................................................
        // engine_____    --i----\----\----\----  ------\----
        // savePositions  --1----\----\----\----  -----------
        // releasePackets ----------------------  ------\----
        //                --1-2---------------3-  -----------

        // with - 1 rep
        prepTask(fConfig, false, 0, savePositions);
        prepTask(fConfig, false, 0, 0, releasePackets);

        // when
        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant + timeRunTasks
                /* 2 */ + intervalSavePosSlow / 2;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalSavePosSlow * 3;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        locTrackerSpy.enableTaskRepsUnlimited(ELocTask.SAVE_POSITION, true, true);
        // ...........
        joinWaitingThread(waitingThread_A);
        // then
        // - interval is INTERVAL_SAVE_POSITIONS_SLOW
        // - SAVE_POSITIONS task is active
        // - SAVE_POSITIONS has run once
        // - RELEASE_PACKETS task is disabled
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());  // small loopInterval
        assertTrue(savePositions.isActive());
        assertFalse(releasePackets.isActive());
        nSavePos += 1;
        nReleasePack = 0;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        verify(waitingRoomSpy, never()).sendAllPackets(any());
        // ...........
        joinWaitingThread(waitingThread_B);
        locTrackerSpy.disableTask(ELocTask.SAVE_POSITION);
        // ...........
        // then
        // - interval is INTERVAL_SAVE_POSITIONS_SLOW
        // - SAVE_POSITIONS task is disabled
        // - SAVE_POSITIONS has run 4 times
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());  // small loopInterval
        assertFalse(savePositions.isActive());
        nSavePos += 3;
        nReleasePack = 0;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        verify(waitingRoomSpy, never()).sendAllPackets(any());
}

    /** SPEEDUPTRACKING() */
    // =============================================================================================
    @Test
    public void d02_speedUpTracking__speedsUp_SavingPosition() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /** SLOWDOWNTRACKING() */
    // =============================================================================================
    @Test
    public void f04_slowDownTracking__slowsDown_SavingPosition() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /** STARTTASKLOOP() - STOPTASKLOOP() */
    // =============================================================================================
    @Test
    public void h06_stopTaskLoop__stopsBoth_LocProviders() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void h08_startTaskLoop__whenGPSAvailable__startsLocProviderGPS() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void h10_startLoop__whenGPSUnavailable__startsLocProviderNET() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }
}