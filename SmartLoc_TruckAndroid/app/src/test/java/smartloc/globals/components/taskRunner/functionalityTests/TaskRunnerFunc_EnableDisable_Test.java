package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.globals.components.taskRunner.TaskEnableParams;
import smartloc.globals.components.taskRunner.testImplementation.FakeConfig;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.unitTestTools.TestUtils.prepTask;


public class TaskRunnerFunc_EnableDisable_Test extends TaskRunnerFunc {

    // LEGEND
    // T - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => time to closest task
    // S - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
    // c - engine restarts once with interval = time to closest task
    // i - engine restarts once with interval = shortest task interval
    //
    // 0 - task is enabled but does not run
    // 1 - task is enabled and runs immediately
    // 2 - task runs sooner than its interval
    // x - task is disabled


    /**
     * ENABLE DISABLE TASKS
     */
    // ============================================================================================
    @Test
    public void c01_notActiveTask__whenEnabled__taskStartsRunning() {
        // with
        prepTask(false, null, 0, FakeConfig.UNIT_3, void_1, fConfig);
        prepTask(true, null, 0, FakeConfig.UNIT_3, void_3_nReps_1_storeTime, fConfig);

        // when
        // ...........................................................
        // engine_____  --S-----------------\--------\----
        // interval: 1  ----------------0---2-------------
        // interval: 3  --\--------\--------\--------\----
        //              --1--------2----3-4-5--------6----

        timeoutMs_SHORT =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval3
                /* 3 */ + interval3 / 2;
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + interval3 / 4;
        timeoutMs_LONG = timeoutMs_MID
                /* 3 */ + timeNewTimerTask + interval3 / 4
                /* 4 */ + interval3
                /* 5 */ + timeNewTimerTask
                /* test */ + interval3 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(false, null, false));
        // ............
        // task enabled with no runOnStart - does NOT run at enableTask
        joinWaitingThread(waitingThread_MID);
        verify(taskOwner, never()).VOID_1_action();
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        // - loopInterval is unchanged
        // - enabled task starts running
        // - engine is NOT restarted on enableTask()
        assertFalse(engineVoid.isRunning());
        assertEquals(interval3, runnerVoid.getLoopInterval());
        verify(taskOwner, times(2)).VOID_1_action();
        verify(taskOwner, times(4)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(2)).startLoop(any(), anyLong());
    }


    @Test
    public void c02_activeTask__whenDisabled__taskStopsRunning() {

        // ...........................................................
        // engine_____  --S--\--\-ci--------\--------\-  ---
        // interval: 1  --\--\--\-x--------------------  ---
        // interval: 3  --\--------\--------\--------\-  ---
        //              --1--2--3-45--------6--------7-  ---

        // with
        prepTask(true, null, 0, interval1, void_1, fConfig);
        prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime, fConfig);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 2;
        timeoutMs_LONG = timeoutMs_SHORT
                /* 4 */ + timeRestartEngine
                /* 5 */ + interval1 / 2 + timeRunTasks + timeRestartEngine
                /* 6 */ + interval3 + timeRunTasks
                /* 7 */ + interval3 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        runnerVoid.startTaskLoop(null);
        joinWaitingThread(waitingThread_SHORT);
        // ...........
        assertEquals(interval1, runnerVoid.getLoopInterval());  // small loopInterval
        // ...........
        runnerVoid.disableTask(void_1.id);
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();
        // ...........
        assertFalse(engineVoid.isRunning());

        // then
        // - loopInterval is adjusted
        // - disabled task stops running
        // - engine restarts proper number of times
        nVoid1 += 3;
        nVoid3 += 4;
        nStartLoop += 4;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }


    @Test
    public void c03_activeTask__whenEnabled_noTaskRestart__doesntCallAdjustEngineSpeed() {

        // NO FORCE-RESTART
        // ...........................................................
        // engine_____  --s--\--\--\--\--\-  -\--\--\--  ---
        // interval: 1  --\--\--\-0\--\--\-  -\--\--\--  ---
        // interval: 3  --\-----2-----2----  -2-----2--  ---
        //              --1--2--3-45--6--7-  --------6-  ---

        // with
        prepTask(true, null, 0, interval1, void_1, fConfig);
        prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime, fConfig);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 2;
        timeoutMs_LONG = timeoutMs_SHORT
                /* 5 */ + interval1 / 2 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        runnerVoid.startTaskLoop(null);
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(false, null, false));
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 6;
        nVoid3 += 3;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }


    @Test
    public void c04_activeTask__whenEnabled_withTaskRestart__adjustsEngineSpeed() {

        // WITH RUN-ON-START & FORCE-RESTART
        // ...........................................................
        // engine_____  --s--\--\-i--\--\--\-  -\--\--\--
        // interval: 1  --\--\--\-1--\--\--\-  -\--\--\--
        // interval: 3  --\-----2-------\----  -2-----2--
        //              --1--2--3-45-6--7--8-  ----------

        // with
        prepTask(true, null, 0, interval1, void_1, fConfig);
        prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime, fConfig);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 2;
        timeoutMs_MID = timeoutMs_SHORT
                /* 5 */ + interval1 / 2;
        timeoutMs_LONG = timeoutMs_MID
                /* 6 */ + interval1  / 2 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* 8 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        runnerVoid.startTaskLoop(null);
        // ............
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(true, null, true));
        // ............
        joinWaitingThread(waitingThread_MID);
        nVoid1 += 4;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 3;
        nVoid3 += 3;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }


    @Test
    public void c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes() {

        // NO FORCE-RESTART
        // ...........................................................

        System.out.println("\n\n\t== case 1 ==============================\n");

        // ...........................................................
        // engine_____  ---S--------\--\--\--\-  -\--\--\-
        // interval__8  ---\--------\--------\-  -------\-
        // interval__2  ----------0-2--\--\--\-  -\--\--\-

        // with
        prepTask(false, null, 0, interval1, void_1, fConfig);
        prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime, fConfig);

        // when
        timeoutMs_SHORT = timeNewTimerTask + delayInstant + timeRunTasks
                + timeNewTimerTask + (interval3 - interval1 / 2);
        timeoutMs_LONG = timeoutMs_SHORT
                + interval1 / 2 + timeRunTasks
                + (interval1 + timeRunTasks) * 3
                + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        runnerVoid.startTaskLoop(null);
        joinWaitingThread(waitingThread_SHORT);
        // ............
        assertEquals(interval3, runnerVoid.getLoopInterval());
        // ............
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(false, null, false));
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();
        // ............
        assertFalse(engineVoid.isRunning());

        // then
        // - loopInterval has been shortened
        // - task starts running
        // - engine has been restarted proper number of times
        assertEquals(interval1, runnerVoid.getLoopInterval());
        nVoid1 += 4;
        nVoid3 += 3;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        System.out.println("\n\n\t== case 2 ==============================\n");

        // ...........................................................
        // engine_____  ---s--------\-i--\--\--\--\--\-
        // interval: 3  ---\--------\-------2--------\-
        // interval: 1  --------------0--1--\--\--\--\-

        // with
        prepTask(false, null, 0, interval1, void_1, fConfig);
        prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime, fConfig);

        // when
        timeoutMs_SHORT = timeNewTimerTask + delayInstant + timeRunTasks
                + timeNewTimerTask + interval3 + timeRunTasks
                + interval1 / 2;
        timeoutMs_LONG = timeoutMs_SHORT
                + timeNewTimerTask + delayInstant + timeRunTasks
                + (interval1 + timeRunTasks) * 5
                + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        runnerVoid.startTaskLoop(null);
        joinWaitingThread(waitingThread_SHORT);
        // ............
        assertEquals(interval3, runnerVoid.getLoopInterval());
        // ............
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(false, null, false));
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();
        // ............
        assertFalse(engineVoid.isRunning());

        // then
        // - loopInterval has been shortened
        // - task starts running
        // - engine has been restarted proper number of times
        assertEquals(interval1, runnerVoid.getLoopInterval());
        nVoid1 += 5;
        nVoid3 += 4;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        System.out.println("\n\n\t== case 3 ==============================\n");

        // ...........................................................
        // engine_____  --\--\--\--\--\--\--\--\--\--\--
        // interval: 3  -------0------2--------\--------
        // interval: 1  --\--\--\--\--\--\--\--\--\--\--

        // with
        prepTask(true, null, 0, interval1, void_1, fConfig);
        prepTask(false, null, 0, interval3, void_3_nReps_1_storeTime, fConfig);

        // when
        timeoutMs_SHORT = timeNewTimerTask + delayInstant + timeRunTasks
                + timeNewTimerTask + interval1 + timeRunTasks
                + interval1 / 2;
        timeoutMs_LONG = timeoutMs_SHORT
                + interval1 / 2 + timeRunTasks
                + (interval1 + timeRunTasks) * 2
                + interval1 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        runnerVoid.startTaskLoop(null);
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTask(void_3_nReps_1_storeTime.id, new TaskEnableParams(false, null, false));
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 5;
        nVoid3 += 1;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());

        System.out.println("\n\n\t== case 4 ==============================\n");

        // WITH RUN-ON-START & FORCE-RESTART
        // ...........................................................
        // ...........................................................
        // engine_____  ---\--------i-  -\--\--\--\--\--\-
        // interval: 3  ---\--------\-  -------\--------\-
        // interval: 1  ----------1-2-  -\--\--\--\--\--\-

        // with
        prepTask(false, null, 0, interval1, void_1, fConfig);
        prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime, fConfig);

        // when
        timeoutMs_SHORT = timeNewTimerTask + delayInstant + timeRunTasks
                + timeNewTimerTask + (interval3 - interval1 / 2);
        timeoutMs_LONG = timeoutMs_SHORT
                + timeRunTasks
                + interval1 / 2
                + timeNewTimerTask + delayInstant + timeRunTasks
                + interval1 / 4;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        runnerVoid.startTaskLoop(null);
        joinWaitingThread(waitingThread_SHORT);
        // ............
        assertEquals(interval3, runnerVoid.getLoopInterval());
        // ............
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(true, null, true));
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();
        // ............
        assertFalse(engineVoid.isRunning());

        // then
        // - loopInterval has been shortened
        // - task starts running
        // - with TaskEnableParams.runOnStart and TaskRunner <Void> task runs immediately on enableTask
        // - engine has been restarted proper number of times
        assertEquals(interval1, runnerVoid.getLoopInterval());
        nVoid1 += 2;
        nVoid3 += 2;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        System.out.println("\n\n\t== case 5 ==============================\n");

        // ...........................................................
        // engine_____  ---\--------\-s--\--\-  -\--\--\--
        // interval: 3  ---\--------\-------2-  -------\--
        // interval: 1  --------------1--\--\-  -\--\--\--

        // with
        prepTask(false, null, 0, interval1, void_1, fConfig);
        prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime, fConfig);

        // when
        timeoutMs_SHORT = timeNewTimerTask + delayInstant + timeRunTasks
                + timeNewTimerTask + interval3 + timeRunTasks
                + interval1 / 2;
        timeoutMs_LONG = timeoutMs_SHORT
                + timeRunTasks
                + timeNewTimerTask + delayInstant + interval1 + timeRunTasks
                + interval1 + timeRunTasks
                + interval1 / 4;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        runnerVoid.startTaskLoop(null);
        joinWaitingThread(waitingThread_SHORT);
        // ............
        assertEquals(interval3, runnerVoid.getLoopInterval());
        // ............
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(true, null, true));
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();
        // ............
        assertFalse(engineVoid.isRunning());

        // then
        // - loopInterval has been shortened
        // - task starts running
        // - with TaskEnableParams.runOnStart and TaskRunner <Void> task runs immediately on enableTask
        // - engine has been restarted proper number of times
        assertEquals(interval1, runnerVoid.getLoopInterval());
        nVoid1 += 3;
        nVoid3 += 3;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        System.out.println("\n\n\t== case 6 ==============================\n");

        // ...........................................................
        // engine_____  --\--\--\--\--\-  -\--\--\--\--\--\
        // interval: 3  -------1------2-  -------\--------\
        // interval: 1  --\--\--\--\--\-  -\--\--\--\--\--\

        // with
        prepTask(true, null, 0, interval1, void_1, fConfig);
        prepTask(false, null, 0, interval3, void_3_nReps_1_storeTime, fConfig);

        // when
        timeoutMs_SHORT = timeNewTimerTask + delayInstant + timeRunTasks
                + interval1 + timeRunTasks
                + interval1 / 2;
        timeoutMs_LONG = timeoutMs_SHORT
                + timeRunTasks
                + interval1 / 2 + timeRunTasks
                + interval1 * 2 + timeRunTasks
                + interval1 / 4;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        runnerVoid.startTaskLoop(null);
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.enableTask(void_3_nReps_1_storeTime.id, new TaskEnableParams(true, null, true));
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        // - with TaskEnableParams.runOnStart and TaskRunner <Void> task runs immediately on enableTask
        assertFalse(engineVoid.isRunning());
        nVoid1 += 5;
        nVoid3 += 2;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }
}
