package smartloc.truckphone.globals.components.taskRunner.methodTests;

import android.os.SystemClock;

import org.junit.Test;

import smartloc.truckphone.unitTestTools.TaskRunnerTestBase;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.truckphone.unitTestTools.UnitTestUtils.prepTask;
import static smartloc.truckphone.unitTestTools.UnitTestUtils.prepTaskWithInterval;

public class TaskRunnerMeth_StartStopTaskLoop_Test extends TaskRunnerTestBase {


    /** START TASK LOOP() */
    // ==============================================================================================
    @Test
    public void c14_startTaskLoop__startsTaskRunnerEngine() {
        doNothing().when(engineVoid).startLoop(any(), anyLong());
        runnerVoid.addVoid_4_permanent();
        runnerVoid.startTaskLoop(null);
        verify(engineVoid, times(1)).startLoop(any(), anyLong());
    }

    @Test
    public void c16_withEngineHalted_andSomeTasksTimeExpired__whenStartTaskLoop__runsAllExpiredTasksImmediately() {

        // ...........................................................
        // engine_____  --S--
        // interval: 1  --\--
        // interval: 3  --\--
        //              --1--

        // with - 1 rep
        prepTask(fConfig, true, 100, 0, void_1_nReps_2);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);

        // when
        timeoutMs_D =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* test */ + interval1 / 2;

        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        runnerVoid.startTaskLoop(null);
        // ...........
        joinWaitingThread(waitingThread_D);
        runnerVoid.stopTaskLoop();
        // ...........
        assertFalse(engineVoid.isRunning());

        // then
        nVoid1 += 1;
        nVoid3 += 1;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void c18_withEngineHalted_andTasksSoonDue__whenStartTaskLoop__runsTasksAtTheirNextRunTime() {

        // ...........................................................
        // engine_____  --c-----c--  ---\-----\--
        // interval: 2  --------1--  ---\-----\--
        // interval: 3  --------2--  ---2-----2--
        //              --1----23--  ---5-----6--

        // with
        long timeNow = SystemClock.elapsedRealtime() + timeNewTimerTask;
        prepTaskWithInterval(fConfig, true, 100, (timeNow + interval2), interval2, void_1_nReps_2);
        prepTaskWithInterval(fConfig, true, 100, (timeNow + interval3), interval3, void_3_nReps_1);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask
                /* 2 */ + (interval2 - interval1 / 2);
        timeoutMs_D = timeoutMs_A
                /* 3 */ + interval1 / 2 + timeRunTasks + timeNewTimerTask
                /* test */ + interval1 / 2;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        runnerVoid.startTaskLoop(null);
        // ...........
        joinWaitingThread(waitingThread_A);
        nStartLoop += 1;
        // TODO 0: fix the test - might be caused by TaskRunner.runTaskInstantly() change to skip if tasksReadyToRun.contains(task) - might be caused by TaskRunner.runTaskInstantly() change to skip if tasksReadyToRun.contains(task)
        verify(taskOwner, never()).VOID_1_NREPS_2_action();
        verify(taskOwner, never()).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        joinWaitingThread(waitingThread_D);
        runnerVoid.stopTaskLoop();

        // then
        nVoid1 += 1;
        nVoid3 += 1;
        nStartLoop += 1;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }


    /** STOP TASK LOOP() */
    @Test
    public void c40_stopTaskLoop__stopsTaskRunnerEngine() {

        // ...........................................................
        // engine_____  --S--\--\--\-x---------
        // interval: 1  --1--\--\--\-----------
        // interval: 3  --1-----2--------------
        //              --1--2--3--4-5---------

        // with - 1 rep
        prepTask(fConfig, true, 100, 0, void_1_nReps_2);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);

        // when
        timeoutMs_A =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 + timeRunTasks
                /* 5 */ + interval1 / 2;
        timeoutMs_D = timeoutMs_A
                /* test */ + interval1 * 3;

        waitingThread_A = justStartWaiting(timeoutMs_A, waitInterval);
        waitingThread_D = justStartWaiting(timeoutMs_D, waitInterval);
        runnerVoid.startTaskLoop(null);
        // ...........
        joinWaitingThread(waitingThread_A);
        runnerVoid.stopTaskLoop();
        assertFalse(engineVoid.isRunning());
        // up till now tasks have run some nReps
        nVoid1 += 4;
        nVoid3 += 2;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ...........
        joinWaitingThread(waitingThread_D);
        // ...........
        // since TaskRunner.stopLoop() tasks were not run anymore
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }
}