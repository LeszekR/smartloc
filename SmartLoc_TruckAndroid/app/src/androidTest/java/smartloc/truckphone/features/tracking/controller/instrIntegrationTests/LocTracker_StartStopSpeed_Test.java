package smartloc.truckphone.features.tracking.controller.instrIntegrationTests;

import org.junit.Test;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.EInstrTestException;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SIGNAL_LOST;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justBlockAndWait;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;


public class LocTracker_StartStopSpeed_Test extends InstrTestBase_LocTracker {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();


    @Test
    public void a01_receiveMockLocation() {
        doNothing().when(locTrackerSpy).adjustEngineSpeedIfShould(anyBoolean(), any(), anyLong());
        doNothing().when(locTrackerSpy).adjustEngineSpeedIfShould(anyBoolean(), isNull(), anyLong());

        locReceiverGpsSpy.startTracking(intervalSavePosSlow);
        justBlockAndWait((int) (intervalSavePosSlow * 3.5), waitInterval);
        verify(locReceiverGpsSpy, times(3)).onLocationChanged(any());
    }


    /**
     * SAVING POSITIONS
     */
    // =============================================================================================
    @Test // READY 2022-01-12 10:57
    public void d01_withTrackingPossible__savesPosition_AtRegularInterval() {

        // ...........................................................
        // engine         --i----\----\----\----
        // savePositions  --1----\----\----\----
        // releasePackets ----------------------
        //                --1-2---------------3-

        timeoutMs_A =
                /* 1 */ timeRestartLocManager + delayInstant
                /* 2 */ + intervalSavePosSlow / 2;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + timeRunTasks + intervalSavePosSlow * 3;

        InstrTestUtils.prepTask(fConfig, false, 0, 0, taskReleasePackets);

        // WITH
        // - tracking ON
        // - locating available
        // - task SAVE_POSITIONS slow
        // ...........
        doReturn(true).when(appStateSpy).isTrackingOn();
        // ...........
        appStateSpy.killProblemsAll();
        // ...........
        taskSavePositions.setInterval(fConfig.INTERVAL_TRACKING_SLOW);

        // WHEN
        // - loc tracker starts
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        locTrackerSpy.startTaskLoop(null);

        // THEN - fist rep
        // - interval is INTERVAL_SAVE_POSITIONS_SLOW
        // - SAVE_POSITIONS task is active
        // - SAVE_POSITIONS has run once
        // - RELEASE_PACKETS task is disabled
        // ...........
        joinWaitingThread(waitingThread_A);
        // ...........
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());  // small loopInterval
        // ...........
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        // ...........
        nSavePos += 1;
        nRelease = 0;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        verify(waitingRoomSpy, never()).sendAllPackets(any());

        // THEN - more reps
        // - interval is INTERVAL_SAVE_POSITIONS_SLOW
        // - SAVE_POSITIONS has run 4 times
        // ...........
        joinWaitingThread(waitingThread_B);
        // ...........
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());  // small loopInterval
        // ...........
        nSavePos += 3;
        nRelease = 0;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        verify(waitingRoomSpy, never()).sendAllPackets(any());
    }

    @Test  // TODO 0: make test
    public void lt04_with_trackingFast__slowsDownTracking_afterPresetTime() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test  // TODO 0: make test
    public void lt06_with_trackingFast_presetFastTrackingTimeTooLong__slowsDownTracking_afterTimeout() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * SLOWDOWNTRACKING()
     */
    // =============================================================================================
    @Test // READY 2022-01-12 13:27
    public void f04_slowDownTracking__slowsDown_SavingPosition() {

        // ...........................................................
        // engine         --X-i--\--\--\-i-s------\------\--
        // savePositions  --0-1--\--\--\---1------\------\--
        // releasePackets ----------------------------------
        //                --1---------2--3-----------------4

        timeoutMs_A =
                /* 1 */  timeRestartLocManager + delayInstantLocManager + timeRunTasks + timeRestartLocManager
                /* 2 */ + (intervalSavePosFast + timeRunTasks) * 2 + intervalSavePosFast / 2;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + (intervalSavePosFast + timeRunTasks);
        timeoutMs_C = timeoutMs_B
                /* 4 */ + timeRestartLocManager + delayInstantLocManager
                /* 4 */ + timeRestartLocManager + (intervalSavePosSlow + timeRunTasks) * 2 + (int) (intervalSavePosSlow * 0.5);


        instrTestLocationManagerSpy.activateDefaultLatSimulation();
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(EMainTask.SLOW_DOWN_TRACKING), anyBoolean(), anyBoolean());
        InstrTestUtils.prepTask(fConfig, false, 0, 0, taskReleasePackets);
        appStateSpy.killProblemsAll();


        // WITH
        // - tracking fast
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_C = justStartWaiting(timeoutMs_C, waitInterval);
        locTrackerSpy.speedUpTracking(fConfig.TIMEOUT_SLOW_DOWN_TRACKING);
        // ...........
        joinWaitingThread(waitingThread_A);
        // check
        // - LocTracker interval is fast
        // - task SAVE_POSITIONS is active
        // - task SAVE_POSITIONS has run 3 times
        assertEquals(intervalSavePosFast, locTrackerSpy.getLoopInterval());
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        nSavePos += 3;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());


        // WHEN
        // slow down tracking
        // ...........
        joinWaitingThread(waitingThread_B);
        locTrackerSpy.slowDownTracking();
        // ...........
        // check
        // - LocTracker interval is delayInstantLocManager
        // - task SAVE_POSITIONS is active
        // - task SAVE_POSITIONS has run 4 times
        assertEquals(delayInstantLocManager, locTrackerSpy.getLoopInterval());
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        nSavePos += 1;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());


        // THEN
        // - LocTracker interval is slow now
        // - task SAVE_POSITIONS is active
        // - task SAVE_POSITIONS has run 7 times
        // ...........
        joinWaitingThread(waitingThread_C);
        // ...........
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        nSavePos += 3;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
    }


    /**
     * SPEEDUPTRACKING()
     */
    // =============================================================================================
    @Test // READY 2022-01-12 20:43
    public void d02_speedUpTracking__speedsUp_SavingPosition() {

        // ...........................................................
        // engine         --S-i------\------\--c-i--\--\--\--
        // savePositions  --0-1------\------\----\--\--\--\--
        // releasePackets -----------------------------------
        //                --1----------------2-3------------4

        // WITH
        timeoutMs_A =
                /* 1 */  timeRestartLocManager + delayInstantLocManager + timeRunTasks + timeRestartLocManager
                /* 2 */ + (intervalSavePosSlow + timeRunTasks) * 2 + intervalSavePosSlow / 8;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalSavePosSlow / 8;
        timeoutMs_C = timeoutMs_B
                /* 3 */ + timeRestartLocManager + delayInstantLocManager + timeRunTasks + timeRestartLocManager
                /* 4 */ + (intervalSavePosFast + timeRunTasks) * 3 + intervalSavePosFast / 2;

        instrTestLocationManagerSpy.activateDefaultLatSimulation();
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(EMainTask.SLOW_DOWN_TRACKING), anyBoolean(), anyBoolean());
        InstrTestUtils.prepTask(fConfig, false, 0, 0, taskReleasePackets);


        // WITH start tracking slow
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_C = justStartWaiting(timeoutMs_C, waitInterval);
        locTrackerSpy.slowDownTracking();
        // ...........
        // check
        // - SAVE_POSITIONS is enabled
        // - LocTracker interval is slow
        // - SAVE_POSITIONS has been called 3 times
        joinWaitingThread(waitingThread_A);
        // ...........
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());
        nSavePos += 3;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());


        // WHEN speed up tracking
        // ...........
        joinWaitingThread(waitingThread_B);
        locTrackerSpy.speedUpTracking(fConfig.TIMEOUT_SLOW_DOWN_TRACKING);


        // THEN
        // ...........
        // - SAVE_POSITIONS is enabled
        // - LocTracker interval is fast
        // - SAVE_POSITIONS has been called another 4 times
        // ...........
        joinWaitingThread(waitingThread_C);
        // ...........
        assertTrue(taskSavePositions.isActive());
        assertEquals(intervalSavePosFast, locTrackerSpy.getLoopInterval());
        nSavePos += 4;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
    }


    /**
     * STARTTASKLOOP() - STOPTASKLOOP()
     */
    // =============================================================================================
    @Test // READY 2022-01-12 20:59
    public void h06_stopTaskLoop__stopsBoth_LocReceivers() {

        // ...........................................................
        // engine         --S------\-Y----------
        // savePositions  --1------\------------
        // releasePackets ----------------------
        //                --1--------2---------3

        // WITH
        timeoutMs_A =
                /* 1 */  timeRestartLocManager + delayInstantLocManager + timeRunTasks + timeRestartLocManager
                /* 2 */ + intervalSavePosSlow + timeRunTasks + intervalSavePosSlow / 2;
        timeoutMs_B = timeoutMs_A
                /* 1 */ + intervalSavePosSlow * 2;

        InstrTestUtils.prepTask(fConfig, false, 0, 0, taskReleasePackets);


        // LOC-RECEIVER-GPS
        // ...........................................................
        assertNull(appStateSpy.checkForTracking());
        // WITH
        // - tracking slow
        // - no problems for tracking
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        // ...........
        MyLog.d(TAG, "........... LOCATING ENABLE GPS");
        taskSavePositions.setInterval(fConfig.INTERVAL_TRACKING_SLOW);
        locTrackerSpy.startTaskLoop(null);
        // ...........
        // check
        // - SAVE_POSITIONS is active, RELEASE_PACKETS is not
        // - LocationManger is running
        // - LocReceiverGps is active
        // - LocReceiverNet is NOT active
        // - LocTracker interval is shortest interval of LocationManager
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        assertTrue(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
        assertEquals(delayInstantLocManager, locTrackerSpy.getLoopInterval());


        // WHEN LocTracker stopped
        // - LocTracker interval BEFORE stop is slow
        // ...........
        joinWaitingThread(waitingThread_A);
        // ...........
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());
        // ...........
        MyLog.d(TAG, "........... LOCATING STOP GPS");
        locTrackerSpy.stop();


        // THEN
        // - LocationManager is stopped (at least SmartLoc has been removed from active listeners)
        // - both LocReceiverGps and LocReceiverNet are stopped
        // - LocTracker interval is shortest interval of LocationManager
        // - 2 locations have been saved
        // ...........
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        // ...........
        assertFalse(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
        // ...........
        nSavePos += 2;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        reset(schedulerMailboxSpy);

        // AND LATER
        // - SAVE_POSITIONS is enabled
        // - LocTracker interval is slow
        // - SAVE_POSITIONS has been called once
        // ...........
        joinWaitingThread(waitingThread_B);
        // ...........
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
        verify(schedulerMailboxSpy, never()).savePosition(any());


        // LOC-RECEIVER-NET
        // ...........................................................
        // engine         --S------\-Y----------
        // savePositions  --1------\------------
        // releasePackets ----------------------
        //                --1--------2---------3
        reset(schedulerMailboxSpy);
        nSavePos = 0;


        // WITH
        // - no problems for tracking
        // - tracking slow
        // ...........................................................
        appStateSpy.prepProblems(InstrTestUtils.makeProblemArr(GPS_OFF));
        assertNotNull(appStateSpy.checkForTracking());
        assertTrue(appStateSpy.checkForTracking().containsAny(appStateSpy.REQUIREMENTS_TRACKING_GPS_ALL));
        assertFalse(appStateSpy.checkForTracking().containsAny(appStateSpy.REQUIREMENTS_TRACKING_NET_ALL));
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        MyLog.d(TAG, "........... LOCATING ENABLE NET");
        taskSavePositions.setInterval(fConfig.INTERVAL_TRACKING_SLOW);
        locTrackerSpy.startTaskLoop(null);
        // ...........
        // check
        // - SAVE_POSITIONS is active, RELEASE_PACKETS is not
        // - LocationManger is running
        // - LocReceiverGps is active
        // - LocReceiverNet is NOT active
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertTrue(locReceiverNetSpy.isRunning());


        // WHEN LocTracker stopped
        joinWaitingThread(waitingThread_A);
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());
        MyLog.d(TAG, "........... LOCATING STOP NET");
        locTrackerSpy.stop();
        // ...........
        // check
        // - LocationManager is stopped (at least SmartLoc updates have been removed)
        // - both LocReceiverGps and LocReceiverNet are stopped
        // - 2 locations have been saved
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
        nSavePos += 2;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
        reset(schedulerMailboxSpy);


        // THEN
        // - LocationManager is stopped
        // - both LocReceiverGps and LocReceiverNet are stopped
        // - no more locations have been saved
        // ...........
        joinWaitingThread(waitingThread_B);
        // ...........
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
        verify(schedulerMailboxSpy, never()).savePosition(any());
    }

    @Test // READY 2022-01-12 21:04
    public void h08_startTaskLoop__whenGPSAvailable__startsLocReceiverGPS() {

        taskSavePositions.setInterval(fConfig.INTERVAL_TRACKING_SLOW);
        InstrTestUtils.prepTask(fConfig, false, 0, 0, taskReleasePackets);

        // WITH NO PROBLEMS
        // ...........................................................
        appStateSpy.killProblemsAll();
        assertNull(appStateSpy.checkForTracking());


        // WHEN start locating
        // ...........
        waitingThread_A = justStartWaiting(delayInstant * 4, waitInterval);
        locTrackerSpy.startTaskLoop(null);


        // THEN
        // ...........
        // check
        // - LocationManger is running
        // - LocReceiverGps is active
        // - LocReceiverNet is NOT active
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        assertTrue(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());

        locTrackerSpy.stop();
        joinWaitingThread(waitingThread_A);
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());


        // WITH
        // - no GPS problems
        // - but WITH net-location problems
        // ...........................................................
        appStateSpy.prepProblems(InstrTestUtils.makeProblemArr(SIGNAL_LOST));
        assertFalse(appStateSpy.checkForTracking().containsAny(appStateSpy.REQUIREMENTS_TRACKING_GPS_ALL));
        assertTrue(appStateSpy.checkForTracking().containsAny(appStateSpy.REQUIREMENTS_TRACKING_NET_ALL));


        // WHEN start locating
        // ...........
        locTrackerSpy.startTaskLoop(null);


        // THEN
        // ...........
        // - LocationManger is running
        // - LocReceiverGps is active
        // - LocReceiverNet is NOT active
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        assertTrue(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
    }

    @Test // READY 2022-01-12 21:05
    public void h10_startLoop__whenGPSUnavailable__startsLocReceiverNET() {

        InstrTestUtils.prepTask(fConfig, false, 0, 0, taskReleasePackets);

        // WITH GPS HAS PROBLEMS - BUT NETWORK LOCATION HAS NO PROBLEMS
        // ...........................................................
        appStateSpy.prepProblems(InstrTestUtils.makeProblemArr(GPS_OFF));
        assertTrue(appStateSpy.checkForTracking().containsAny(appStateSpy.REQUIREMENTS_TRACKING_GPS_ALL));
        assertFalse(appStateSpy.checkForTracking().containsAny(appStateSpy.REQUIREMENTS_TRACKING_NET_ALL));

        // WHEN start locating
        // ...........
        waitingThread_A = justStartWaiting(delayInstantLocManager * 4, waitInterval);
        locTrackerSpy.startTaskLoop(null);

        // THEN
        // ...........
        // check
        // - LocationManger is running
        // - LocReceiverGps is NOT active
        // - LocReceiverNet is active
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertTrue(locReceiverNetSpy.isRunning());
    }

    @Test
    public void h12_startLoop__whenLocationUnavailable__neverStartsLocating() {

        locTrackerSpy.getTasks().remove(taskSavePositions);
        InstrTestUtils.prepTask(fConfig, false, 0, 0, taskReleasePackets);

        // WITH GPS HAS PROBLEMS - BUT NETWORK LOCATION HAS NO PROBLEMS
        // ...........................................................
        appStateSpy.prepProblems(InstrTestUtils.makeProblemArr(GPS_OFF, SIGNAL_LOST));
        assertTrue(appStateSpy.checkForTracking().containsAny(appStateSpy.REQUIREMENTS_TRACKING_GPS_ALL));
        assertTrue(appStateSpy.checkForTracking().containsAny(appStateSpy.REQUIREMENTS_TRACKING_NET_ALL));

        // WHEN start locating
        // ...........
        waitingThread_A = justStartWaiting(delayInstant * 4, waitInterval);

        // THEN
        // ...........
        // check
        // - LocationManger is NOT running
        // - LocReceiverGps is NOT active
        // - LocReceiverNet is NOT active
        assertTrue(taskSavePositions.isActive());
        assertFalse(taskReleasePackets.isActive());
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
    }
}