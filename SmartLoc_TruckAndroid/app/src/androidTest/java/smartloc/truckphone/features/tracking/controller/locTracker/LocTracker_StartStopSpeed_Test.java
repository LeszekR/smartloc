package smartloc.truckphone.features.tracking.controller.locTracker;

import android.location.Location;

import org.junit.Test;

import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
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
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GSM_SIGNAL_LOST;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.getWaitingThread;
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
        verify(locReceiverGpsSpy, times(3)).onLocationChanged(any(Location.class));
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

        InstrTestUtils.prepTask(config, false, 0, 0, taskLocReleasePackets);

        // WITH
        // - tracking ON
        // - locating available
        // - task SAVE_POSITIONS slow
        // ...........
        doReturn(true).when(appStateSpy).isTrackingOn();
        // ...........
        appStateSpy.killProblemsAll();
        // ...........
        taskLocSavePositions.setInterval(config.INTERVAL_TRACKING_SLOW);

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
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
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

        timeoutMs_A =
                /* 1 */  timeRestartLocManager + delayInstantLocManager + timeRunTasks + timeRestartLocManager
                /* 2 */ + (intervalSavePosSlow + timeRunTasks) * 2 + intervalSavePosSlow / 8;
        timeoutMs_B = timeoutMs_A
                /* 3 */ + intervalSavePosSlow / 8;
        timeoutMs_C = timeoutMs_B
                /* 3 */ + timeRestartLocManager + delayInstantLocManager + timeRunTasks + timeRestartLocManager
                /* 4 */ + (intervalSavePosFast + timeRunTasks) * 3 + intervalSavePosFast / 2;

        instrTestLocationManagerSpy.activateDefaultLatSimulation();
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING), anyBoolean(), anyBoolean());
        InstrTestUtils.prepTask(config, false, 0, 0, taskLocReleasePackets);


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
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
        assertEquals(intervalSavePosSlow, locTrackerSpy.getLoopInterval());
        nSavePos += 3;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());


        // WHEN speed up tracking
        // ...........
        joinWaitingThread(waitingThread_B);
        locTrackerSpy.speedUpTracking(config.TIMEOUT_SLOW_DOWN_TRACKING);


        // THEN
        // ...........
        // - SAVE_POSITIONS is enabled
        // - LocTracker interval is fast
        // - SAVE_POSITIONS has been called another 4 times
        // ...........
        joinWaitingThread(waitingThread_C);
        // ...........
        assertTrue(taskLocSavePositions.isActive());
        assertEquals(intervalSavePosFast, locTrackerSpy.getLoopInterval());
        nSavePos += 4;
        verify(schedulerMailboxSpy, times(nSavePos)).savePosition(any());
    }

    @Test // READY 2022-01-14 13:22
    public void lt04_with_trackingFast__slowsDownTracking_afterPresetTime() {

        // MainLoop engine    --X------------------i----------\-----------------------
        // slowDownTracking   ---------------------0----------3-----------------------

        // LocTracker engine  --X--\--------\------i--c--\--\-i--\--------\--------\--
        // savePositions      --0--\--------\------0--\--\--\-0--\--------\--------\--
        // releasePackets     --------------------------------------------------------
        //                    --1-------------A----B------------C--------------------D

        timeoutMs_A =
                timeRestartLocManager + delayInstantLocManager + timeRunTasks
                        + intervalSavePosSlow + timeRunTasks + intervalSavePosSlow / 8;
        timeoutMs_B = timeoutMs_A
                + intervalSavePosSlow / 2;
        timeoutMs_C = timeoutMs_B
                + timeRestartLocManager + delayInstantLocManager + timeRunTasks + timeRestartLocManager
                + (intervalSavePosFast + timeRunTasks) * 3;
        timeoutMs_D = timeoutMs_C
                + (intervalSavePosSlow + timeRunTasks) * 2 + intervalSavePosSlow / 4;

        final int fastTrackingDurationSec = timeoutMs_C - timeoutMs_B - intervalSavePosFast / 2;
        mainLoopSpy.doNothingExceptInTasks(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING);

        // WITH
        // - tracking slow
        // - (WAIT - check position saved 2 times)
        // - (check MainLoop.MAINLOOP_SLOW_DOWN_TRACKING is NOT active)
        // - tracking sped up
        // - for time shorter than max time of fast tracking set in Config
        // - (check MainLoop.MAINLOOP_SLOW_DOWN_TRACKING is active)
        // ..........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);
        waitingThread_C = justStartWaiting(timeoutMs_C);
        waitingThread_D = justStartWaiting(timeoutMs_D);
        locTrackerSpy.slowDownTracking();
        // ..........
        joinWaitingThread(waitingThread_A);
        verify(schedulerMailboxSpy, times(2)).savePosition(any(Position.class));
        reset(schedulerMailboxSpy);
        // ..........
        assertFalse(taskMainSlowDownTracking.isActive());
        // ..........
        joinWaitingThread(waitingThread_B);
        locTrackerSpy.speedUpTracking(fastTrackingDurationSec);
        // ..........
        assertTrue(fastTrackingDurationSec < config.TIMEOUT_SLOW_DOWN_TRACKING);
        // ..........
        assertTrue(taskMainSlowDownTracking.isActive());


        // WHEN PRESET FAST-TRACKING TIME expires
        joinWaitingThread(waitingThread_C);


        // THEN
        // - tracking has been fast - saved 3 positions
        // - MainLoop task MAINLOOP_SLOW_DOWN_TRACKING run once
        // - MainLoop task MAINLOOP_SLOW_DOWN_TRACKING is no longer active
        // AFTER SOME TIME
        // - tracking interval is slow again
        // - saved 2 positions
        // ..........
        verify(schedulerMailboxSpy, times(3)).savePosition(any(Position.class));
        reset(schedulerMailboxSpy);
        // ..........
        verify(mainLoopSpy, times(1)).slowDownTracking();
        // ..........
        assertFalse(taskMainSlowDownTracking.isActive());
        // ..........
        joinWaitingThread(waitingThread_D);
        assertEquals(config.INTERVAL_TRACKING_SLOW, locTrackerSpy.getLoopInterval());
        // ..........
        verify(schedulerMailboxSpy, times(3)).savePosition(any(Position.class));
    }

    @Test // READY 2022-01-14 13:46
    public void lt06_with_trackingFast_presetFastTrackingTimeTooLong__slowsDownTracking_afterTimeout() {

        // MainLoop engine    --X------------------i-     timeout     -\-----------------------
        // slowDownTracking   ---------------------0-------  .......  -3-----------------------

        // LocTracker engine  --X--\--------\------c--i--\-  .......  -c--i--------\--------\--
        // savePositions      --0--\--------\------0--\--\-  .......  -0--\--------\--------\--
        // releasePackets     -----------------------------  .......  -------------------------
        //                    --1-------------A----B-------  .......  ---C--------------------D

        // timeout is in seconds for LocTracker - so here we must cut it down to millis for test
        // see: comment in InstrTestConfig for TIMEOUT_SLOW_DOWN_TRACKING
        final int timeoutSlowDownTracking = (int) (config.TIMEOUT_SLOW_DOWN_TRACKING) / 1000;

        timeoutMs_A =
                timeRestartLocManager + delayInstantLocManager
                + timeRunTasks + intervalSavePosSlow
                + timeRunTasks + intervalSavePosSlow / 8;
        timeoutMs_B = timeoutMs_A
                + intervalSavePosSlow / 2;
        timeoutMs_C = timeoutMs_B
                + timeoutSlowDownTracking + timeRestartLocManager + delayInstantLocManager / 2;
        timeoutMs_D = timeoutMs_C
                + delayInstantLocManager / 2 + timeRestartLocManager
                + timeRunTasks * 3 + intervalSavePosSlow * 2 + intervalSavePosSlow / 2;

        mainLoopSpy.doNothingExceptInTasks(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING);
        final int nFastPositions = (timeoutSlowDownTracking - timeRestartLocManager - delayInstantLocManager) / (intervalSavePosFast + timeRunTasks);

        // WITH
        // - tracking slow
        // - (WAIT - check position saved 2 times)
        // - (check MainLoop.MAINLOOP_SLOW_DOWN_TRACKING is NOT active)
        // - tracking sped up
        // - for time LONGER than max time of fast tracking set in Config
        // - (check MainLoop.MAINLOOP_SLOW_DOWN_TRACKING is active)
        // ..........
        waitingThread_A = justStartWaiting(timeoutMs_A);
        waitingThread_B = justStartWaiting(timeoutMs_B);
        waitingThread_C = justStartWaiting(timeoutMs_C);
        waitingThread_D = justStartWaiting(timeoutMs_D);
        locTrackerSpy.slowDownTracking();  // this will start LocTracker on slow tracking interval
        // ..........
        joinWaitingThread(waitingThread_A);
        verify(schedulerMailboxSpy, times(2)).savePosition(any(Position.class));
        reset(schedulerMailboxSpy);
        // ..........
        assertFalse(taskMainSlowDownTracking.isActive());
        // ..........
        joinWaitingThread(waitingThread_B);
        // we try to set fast tracking for time longer than allowed by TIMEOUT_SLOW_DOWN_TRACKING
        // timeout must be in seconds for LocTracker - so we must extend millis to seconds for test
        final int fastTrackingDurationSec = (timeoutSlowDownTracking + intervalSavePosSlow) * 1000;
        locTrackerSpy.speedUpTracking(fastTrackingDurationSec);
        // ..........
        assertTrue(fastTrackingDurationSec > config.TIMEOUT_SLOW_DOWN_TRACKING);
        // ..........
        assertTrue(taskMainSlowDownTracking.isActive());


        // WHEN PRESET FAST-TRACKING TIME expires
        // MainLoop should have slowed down tracking by now
        joinWaitingThread(waitingThread_C);


        // THEN
        // - tracking has been fast - saved as many positions as fits in timeout
        // - MainLoop task MAINLOOP_SLOW_DOWN_TRACKING run once
        // - MainLoop task MAINLOOP_SLOW_DOWN_TRACKING is no longer active
        // ..........
        // MainLoop and LocationManager run on separate threads - better not verify exact n positions
        // but assess their number fits between racing conditions brackets
        verify(schedulerMailboxSpy, atLeast(nFastPositions - 1)).savePosition(any(Position.class));
        verify(schedulerMailboxSpy, atMost(nFastPositions + 1)).savePosition(any(Position.class));
        reset(schedulerMailboxSpy);
        // ..........
        verify(mainLoopSpy, times(1)).slowDownTracking();
        // ..........
        assertFalse(taskMainSlowDownTracking.isActive());
        // ..........
        // THEN AFTER SOME TIME
        // - tracking interval is slow again
        // - saved 2 positions
        // ..........
        joinWaitingThread(waitingThread_D);
        assertEquals(config.INTERVAL_TRACKING_SLOW, locTrackerSpy.getLoopInterval());
        // ..........
        verify(schedulerMailboxSpy, times(3)).savePosition(any(Position.class));
    }

    @Test // READY 2022-01-15 13:46:16
    public void lt08_with_trackingFast_appKilled__whenAppCreated__keepsTrackingFast_stopsAfterTimeout() {

        // MainLoop engine    --X------| app-kill | X- remaining timeout -\-----------------------
        // slowDownTracking   --0-------|          | 0------     ...     -3-----------------------

        // LocTracker engine  --X-c--\-|          | X-i--\--     ...     -c--i--------\--------\--
        // savePositions      --0-\--\-|          | 0-\--\--     ...     -0--\--------\--------\--
        //                    --1------A----------B--C------     ...     ---D--------------------E

        // timeout must be in seconds for LocTracker - so we must cut it down to millis for test
        final int timeoutSlowDownTrackingMs = (int) (config.TIMEOUT_SLOW_DOWN_TRACKING / 1000);

        timeoutMs_A =
                /* A */ timeRestartLocManager + delayInstantLocManager + timeRunTasks
                /* A */ + intervalSavePosFast + timeRunTasks + intervalSavePosFast / 2;
        timeoutMs_B = timeoutMs_A
                /* B */ + timeoutSlowDownTrackingMs / 2;
        timeoutMs_C = timeoutMs_B
                /* B */ + delayInstantLocManager / 2;
        timeoutMs_D = // YES we start from zero here
                /* C */ + timeRestartMainLoop + timeRunTasks
                /* C */ + timeoutSlowDownTrackingMs + delayInstantLocManager * 2;
        timeoutMs_E = timeoutMs_D
                /* D */ + delayInstantLocManager * 2 + (intervalSavePosSlow + timeRunTasks) * 2 + intervalSavePosSlow / 4;

        final int nFastPositions =
                (timeoutSlowDownTrackingMs - timeoutMs_B - timeRestartLocManager - delayInstantLocManager - timeRestartLocManager)
                        / intervalSavePosFast;

        mainLoopSpy.doNothingExceptInTasks(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING);

        waitingThread_A = getWaitingThread(timeoutMs_A);
        waitingThread_B = getWaitingThread(timeoutMs_B);
        waitingThread_C = getWaitingThread(timeoutMs_C);
        waitingThread_D = getWaitingThread(timeoutMs_D);
        waitingThread_E = getWaitingThread(timeoutMs_E);

        // WITH
        // - fast tracking timeout set for longer than Config.TIMEOUT_SLOW_DOWN_TRACKING
        // - tracking fast started withSimple the timeout
        // - (check MainLoop.MAINLOOP_SLOW_DOWN_TRACKING is active)
        // - (check LOCTRACK_SAVE_POSITION run 2 times)
        // ..........
        waitingThread_A.start();
        waitingThread_B.start();
        waitingThread_C.start();
        waitingThread_D.start();
        waitingThread_E.start();
        final int fastTrackingDurationSec = timeoutSlowDownTrackingMs * 2;
        // timeout must be in seconds for LocTracker - so we must cut it down to millis for test
        assertTrue(fastTrackingDurationSec > config.TIMEOUT_SLOW_DOWN_TRACKING / 1000);
        // ..........
        locTrackerSpy.speedUpTracking(fastTrackingDurationSec);
        // ..........
        joinWaitingThread(waitingThread_A);
        assertTrue(taskMainSlowDownTracking.isActive());
        // ..........
        verify(schedulerMailboxSpy, times(2)).savePosition(any(Position.class));
        reset(schedulerMailboxSpy);

        // AND WITH
        // - app killed
        // - some time passed
        // - app started
        // - (check task MainLoop.MAINLOOP_SLOW_DOWN_TRACKING is active)
        // - (check task LOCTRACK_SAVE_POSITION is fast)
        // - no position was saved after app start yet
        // ..........
        mainLoopEngineSpy.testCrash();
        instrTestLocationManagerSpy.testCrash();
        // ..........
        joinWaitingThread(waitingThread_B);
        // ..........
        createNewApplicationChunk();
        mainLoopSpy.doNothingExceptInTasks(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING);
        mainLoopSpy.startTaskLoop(null);
        locTrackerSpy.startTaskLoop(null);
        // ..........
        joinWaitingThread(waitingThread_C);
        assertTrue(taskMainSlowDownTracking.isActive());
        // ..........
        assertEquals(config.INTERVAL_TRACKING_FAST, taskLocSavePositions.getInterval());
        // ..........
        verify(schedulerMailboxSpy, never()).savePosition(any(Position.class));


        // WHEN fast-tracking-timeout expired
        joinWaitingThread(waitingThread_D);


        // THEN
        // - tracking has been fast - saved as many positions as fits in timeout
        // - MainLoop task MAINLOOP_SLOW_DOWN_TRACKING run once
        // - MainLoop task MAINLOOP_SLOW_DOWN_TRACKING is no longer active
        // ..........
        // MainLoop and LocationManager run on separate threads - better not verify exact n positions
        // but assess their number fits between racing conditions brackets
        verify(schedulerMailboxSpy, atLeast(nFastPositions - 1)).savePosition(any(Position.class));
        verify(schedulerMailboxSpy, atMost(nFastPositions + 1)).savePosition(any(Position.class));
        reset(schedulerMailboxSpy);
        // ..........
        verify(mainLoopSpy, times(1)).slowDownTracking();
        // ..........
        assertFalse(taskMainSlowDownTracking.isActive());

        // AND THEN AFTER SOME TIME
        // - tracking interval is slow again
        // - saved 2 positions
        // ..........
        joinWaitingThread(waitingThread_E);
        assertEquals(config.INTERVAL_TRACKING_SLOW, locTrackerSpy.getLoopInterval());
        // ..........
        verify(schedulerMailboxSpy, times(3)).savePosition(any(Position.class));
    }


    /**
     * SLOWDOWNTRACKING()
     */
    // =============================================================================================
    @Test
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
        doNothing().when(mainLoopSpy).enableTaskSingleRun(eq(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING), anyBoolean(), anyBoolean());
        InstrTestUtils.prepTask(config, false, 0, 0, taskLocReleasePackets);
        appStateSpy.killProblemsAll();


        // WITH
        // - tracking fast
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        waitingThread_C = justStartWaiting(timeoutMs_C, waitInterval);
        locTrackerSpy.speedUpTracking(config.TIMEOUT_SLOW_DOWN_TRACKING);
        // ...........
        joinWaitingThread(waitingThread_A);
        // check
        // - LocTracker interval is fast
        // - task SAVE_POSITIONS is active
        // - task SAVE_POSITIONS has run 3 times
        assertEquals(intervalSavePosFast, locTrackerSpy.getLoopInterval());
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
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
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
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
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
        nSavePos += 3;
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

        InstrTestUtils.prepTask(config, false, 0, 0, taskLocReleasePackets);


        // LOC-RECEIVER-GPS
        // ...........................................................
        assertNull(appStateSpy.checkForLocatingNow());
        // WITH
        // - tracking slow
        // - no problems for tracking
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        // ...........
        MyLog.d(TAG, "........... LOCATING ENABLE GPS");
        taskLocSavePositions.setInterval(config.INTERVAL_TRACKING_SLOW);
        locTrackerSpy.startTaskLoop(null);
        // ...........
        // check
        // - SAVE_POSITIONS is active, RELEASE_PACKETS is not
        // - LocationManger is running
        // - LocReceiverGps is active
        // - LocReceiverNet is NOT active
        // - LocTracker interval is shortest interval of LocationManager
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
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
        assertNotNull(appStateSpy.checkForLocatingNow());
        assertTrue(appStateSpy.checkForLocatingNow().containsAny(appStateSpy.REQUIREMENT_group_LOCATING_GPS_ALL));
        assertFalse(appStateSpy.checkForLocatingNow().containsAny(appStateSpy.REQUIREMENT_group_LOCATING_NET_ALL));
        // ...........
        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_B = justStartWaiting(timeoutMs_B, waitInterval);
        MyLog.d(TAG, "........... LOCATING ENABLE NET");
        taskLocSavePositions.setInterval(config.INTERVAL_TRACKING_SLOW);
        locTrackerSpy.startTaskLoop(null);
        // ...........
        // check
        // - SAVE_POSITIONS is active, RELEASE_PACKETS is not
        // - LocationManger is running
        // - LocReceiverGps is active
        // - LocReceiverNet is NOT active
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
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

        taskLocSavePositions.setInterval(config.INTERVAL_TRACKING_SLOW);
        InstrTestUtils.prepTask(config, false, 0, 0, taskLocReleasePackets);

        // WITH NO PROBLEMS
        // ...........................................................
        appStateSpy.killProblemsAll();
        assertNull(appStateSpy.checkForLocatingNow());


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
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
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
        appStateSpy.prepProblems(InstrTestUtils.makeProblemArr(GSM_SIGNAL_LOST));
        assertFalse(appStateSpy.checkForLocatingNow().containsAny(appStateSpy.REQUIREMENT_group_LOCATING_GPS_ALL));
        assertTrue(appStateSpy.checkForLocatingNow().containsAny(appStateSpy.REQUIREMENT_group_LOCATING_NET_ALL));


        // WHEN start locating
        // ...........
        locTrackerSpy.startTaskLoop(null);


        // THEN
        // ...........
        // - LocationManger is running
        // - LocReceiverGps is active
        // - LocReceiverNet is NOT active
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        assertTrue(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
    }

    @Test // READY 2022-01-12 21:05
    public void h10_startLoop__whenGPSUnavailable__startsLocReceiverNET() {

        InstrTestUtils.prepTask(config, false, 0, 0, taskLocReleasePackets);

        // WITH GPS HAS PROBLEMS - BUT NETWORK LOCATION HAS NO PROBLEMS
        // ...........................................................
        appStateSpy.prepProblems(InstrTestUtils.makeProblemArr(GPS_OFF));
        assertTrue(appStateSpy.checkForLocatingNow().containsAny(appStateSpy.REQUIREMENT_group_LOCATING_GPS_ALL));
        assertFalse(appStateSpy.checkForLocatingNow().containsAny(appStateSpy.REQUIREMENT_group_LOCATING_NET_ALL));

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
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
        assertTrue(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertTrue(locReceiverNetSpy.isRunning());
    }

    @Test  // READY
    public void h12_startLoop__whenLocationUnavailable__neverStartsLocating() {

        locTrackerSpy.getTasks().remove(taskLocSavePositions);
        InstrTestUtils.prepTask(config, false, 0, 0, taskLocReleasePackets);

        // WITH GPS HAS PROBLEMS - BUT NETWORK LOCATION HAS NO PROBLEMS
        // ...........................................................
        appStateSpy.prepProblems(InstrTestUtils.makeProblemArr(GPS_OFF, GSM_SIGNAL_LOST));
        assertTrue(appStateSpy.checkForLocatingNow().containsAny(appStateSpy.REQUIREMENT_group_LOCATING_GPS_ALL));
        assertTrue(appStateSpy.checkForLocatingNow().containsAny(appStateSpy.REQUIREMENT_group_LOCATING_NET_ALL));

        // WHEN start locating
        // ...........
        waitingThread_A = justStartWaiting(delayInstant * 4, waitInterval);

        // THEN
        // ...........
        // check
        // - LocationManger is NOT running
        // - LocReceiverGps is NOT active
        // - LocReceiverNet is NOT active
        assertTrue(taskLocSavePositions.isActive());
        assertFalse(taskLocReleasePackets.isActive());
        assertFalse(instrTestLocationManagerSpy.isKeepRunning());
        assertFalse(locReceiverGpsSpy.isRunning());
        assertFalse(locReceiverNetSpy.isRunning());
    }
}