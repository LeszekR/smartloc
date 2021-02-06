package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.unitTestTools.TaskRunnerTestBase;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.joinWaitingThread;
import static smartloc.test_helpers.waiting_counters.WaitingUtils.justStartWaiting;
import static smartloc.unitTestTools.TestUtils.prepTask;
import static smartloc.unitTestTools.TestUtils.prepTaskWithInterval;
import static smartloc.unitTestTools.TestUtils.printCaseSeparator;


public class TaskRunnerFunc_EnableDisable_Test extends TaskRunnerTestBase {

    // LEGEND
    // T - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => time to closest task
    // S - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
    // c - engine restarts once with interval = time to closest task
    // i - engine restarts once with interval = shortest task interval
    // x - engine is stopped
    // y - TaskRunner runs last reps and stops engine
    // _ - engine is stopped
    //
    // 0 - task is enabled but does not run
    // 1 - task is enabled and runs immediately
    // 2 - task runs sooner than its interval
    // 3 - task runs its last rep and gets disabled
    // x - task is disabled


    /**
     * ENABLE DISABLE TASKS
     */
    // =============================================================================================
    @Test
    public void c01_notActiveTask__whenEnabled__taskStartsRunning() {
        // with
        void_1_unlimit.setInterval(interval3);
        prepTaskWithInterval(fConfig, false, 0, interval3, void_1_unlimit);
        prepTaskWithInterval(fConfig, true, 100, 0, interval3, void_3_nReps_1);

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
        runnerVoid.enableTaskRepsUnlimited(void_1_unlimit.id, false, false);
        assertTrue(void_1_unlimit.isActive());
        // ............
        // task enabled with no runOnStart - does NOT run at enableTask
        joinWaitingThread(waitingThread_MID);
        verify(taskOwner, never()).VOID_1_UNLIMIT_action();
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        // - loopInterval is unchanged
        // - enabled task starts running
        // - engine is NOT restarted on enableTask()
        assertFalse(engineVoid.isRunning());
        assertEquals(interval3, runnerVoid.getLoopInterval());
        verify(taskOwner, times(2)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(4)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(2)).startLoop(any(), anyLong());
    }

    @Test
    public void c03_activeTask__whenDisabled__taskStopsRunning() {

        // ...........................................................
        // engine_____  --S--\--\-ci--------\--------\-  ---
        // interval: 1  --\--\--\-x--------------------  ---
        // interval: 3  --\--------\--------\--------\-  ---
        //              --1--2--3-45--------6--------7-  ---

        // with
//        runnerVoid.getTasks().remove(void_4_permanent);
        prepTask(fConfig, true, 0, void_1_unlimit);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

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
        runnerVoid.disableTask(void_1_unlimit.id);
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
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void c05_disabledTask__whenDisabled__doesNothing() {
        // with
        prepTask(fConfig, false, 0, void_1_unlimit);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);

        // when
        // ...........................................................
        // engine_____  --S-----------------\--------\----
        // interval: 1  ----------------------------------
        // interval: 3  --\--------\--------\--------\----
        //              --1--------2----3-4-5--------6----

        timeoutMs_SHORT =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval3
                /* 3 */ + interval3 / 2;
        timeoutMs_MID = timeoutMs_SHORT
                /* 3 */ + interval3 / 4;
        timeoutMs_LONG = timeoutMs_MID
                /* 4 */ + interval3 / 4 + interval3
                /* 5 */ + timeNewTimerTask
                /* test */ + interval3 / 2;

        waitingThread_SHORT = justStartWaiting(timeoutMs_SHORT, waitInterval);
        waitingThread_MID = justStartWaiting(timeoutMs_MID, waitInterval);
        waitingThread_LONG = justStartWaiting(timeoutMs_LONG, waitInterval);
        // ............
        assertFalse(void_1_unlimit.isActive());
        runnerVoid.startTaskLoop(null);
        // ............
        /* 3 */
        joinWaitingThread(waitingThread_SHORT);
        runnerVoid.disableTask(void_1_unlimit.id);
        // ............
        /* 4 */
        joinWaitingThread(waitingThread_MID);
        assertFalse(void_1_unlimit.isActive());
        nVoid3 += 2;
        nStartLoop += 2;
        verify(taskOwner, never()).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        // - loopInterval is unchanged
        // - enabled task starts running
        // - engine is NOT restarted on enableTask()
        assertFalse(engineVoid.isRunning());
        assertEquals(interval3, runnerVoid.getLoopInterval());
        nVoid3 += 2;
        verify(taskOwner, never()).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void c07_activeTask__whenEnabled_noTaskRestart__doesntCallAdjustEngineSpeed() {

        // NO FORCE-RESTART
        // ...........................................................
        // engine_____  --s--\--\--\--\--\-  -\--\--\--  ---
        // interval: 1  --\--\--\-0\--\--\-  -\--\--\--  ---
        // interval: 3  --\-----2-----2----  -2-----2--  ---
        //              --1--2--3-45--6--7-  --------6-  ---

        // with
        prepTask(fConfig, true, 0, void_1_unlimit);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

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
        runnerVoid.enableTaskRepsUnlimited(void_1_unlimit.id, false, false);
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 6;
        nVoid3 += 3;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void c09_activeTask__whenEnabled_withTaskRestart__adjustsEngineSpeed() {

        // WITH RUN-ON-START & TASK-RESTART
        // ...........................................................
        // engine_____  --S--\--\-i--\--\--\-  -\--\--\--
        // interval: 1  --\--\--\-1--\--\--\-  -\--\--\--
        // interval: 3  --\-----2-------\----  -2-----2--
        //              --1--2--3-45-6--7--8-  ----------

        // with
        prepTask(fConfig, true, 0, void_1_unlimit);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

        // when
        timeoutMs_SHORT =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 4;
        timeoutMs_MID = timeoutMs_SHORT
                /* 5 */ + interval1 / 2;
        timeoutMs_LONG = timeoutMs_MID
                /* 6 */ + interval1 / 2 + timeRunTasks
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
        runnerVoid.enableTaskRepsUnlimited(void_1_unlimit.id, true, true);
        // ............
        joinWaitingThread(waitingThread_MID);
        nVoid1 += 4;
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        // ............
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 3;
        nVoid3 += 3;
        nStartLoop += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }

    @Test
    public void c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes() {

        // NO FORCE-RESTART
        // ...........................................................

        printCaseSeparator(1);

        // ...........................................................
        // engine_____  ---S--------\--\--\--\-  -\--\--\-
        // interval__8  ---\--------\--------\-  -------\-
        // interval__2  ----------0-2--\--\--\-  -\--\--\-

        // with
        prepTask(fConfig, false, 0, void_1_unlimit);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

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
        runnerVoid.enableTaskRepsUnlimited(void_1_unlimit.id, false, false);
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
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        printCaseSeparator(2);

        // ...........................................................
        // engine_____  ---s--------\-i--\--\--\--\--\-
        // interval: 3  ---\--------\-------2--------\-
        // interval: 1  --------------0--1--\--\--\--\-

        // with
        prepTask(fConfig, false, 0, void_1_unlimit);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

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
        runnerVoid.enableTaskRepsUnlimited(void_1_unlimit.id, false, false);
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
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        printCaseSeparator(3);

        // ...........................................................
        // engine_____  --\--\--\--\--\--\--\--\--\--\--
        // interval: 3  -------0------2--------\--------
        // interval: 1  --\--\--\--\--\--\--\--\--\--\--

        // with
        prepTask(fConfig, true, 0, void_1_unlimit);
        prepTask(fConfig, false, 100, 0, void_3_nReps_1);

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
        runnerVoid.enableTaskRepsLimited(void_3_nReps_1.id, false, 100, false);
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 5;
        nVoid3 += 1;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());

        printCaseSeparator(4);

        // WITH RUN-ON-START & FORCE-RESTART
        // ...........................................................
        // ...........................................................
        // engine_____  ---\--------i-  -\--\--\--\--\--\-
        // interval: 3  ---\--------\-  -------\--------\-
        // interval: 1  ----------1-2-  -\--\--\--\--\--\-

        // with
        prepTask(fConfig, false, 0, void_1_unlimit);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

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
        runnerVoid.enableTaskRepsUnlimited(void_1_unlimit.id, true, true);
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
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        printCaseSeparator(5);

        // ...........................................................
        // engine_____  ---\--------\-s--\--\-  -\--\--\--
        // interval: 3  ---\--------\-------2-  -------\--
        // interval: 1  --------------1--\--\-  -\--\--\--

        // with
        prepTask(fConfig, false, 0, void_1_unlimit);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);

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
        runnerVoid.enableTaskRepsUnlimited(void_1_unlimit.id, true, true);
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
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        printCaseSeparator(6);

        // ...........................................................
        // engine_____  --\--\--\--\--\-  -\--\--\--\--\--\
        // interval: 3  -------1------2-  -------\--------\
        // interval: 1  --\--\--\--\--\-  -\--\--\--\--\--\

        // with
        prepTask(fConfig, true, 0, void_1_unlimit);
        prepTask(fConfig, false, 100, 0, void_3_nReps_1);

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
        runnerVoid.enableTaskRepsLimited(void_3_nReps_1.id, true, 100, true);
        joinWaitingThread(waitingThread_LONG);
        runnerVoid.stopTaskLoop();

        // then
        // - with TaskEnableParams.runOnStart and TaskRunner <Void> task runs immediately on enableTask
        assertFalse(engineVoid.isRunning());
        nVoid1 += 5;
        nVoid3 += 2;
        nStartLoop += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
    }


    /**
     * RUN INSTANTLY IF RUN-ON-START
     */
    // =============================================================================================
    @Test
    public void c07_runOnStart_withNoTaskRestart__doesntRunTaskInstantly() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c01_notActiveTask__whenEnabled__taskStartsRunning} */
        System.out.println("Tested in another TaskRunner test");
    }

    @Test
    public void c08_runOnStart_withTaskRestart__runsTaskInstantly() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes} cases: 4,5,6 */
        System.out.println("Tested in another TaskRunner test");
    }

    @Test
    public void c09_withVoid_enabledWithRunOnStart__runsImmediately() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes} cases: 4,5,6 */
        System.out.println("Tested in another TaskRunner test");
    }


    /**
     * SAVE RESOURCES - ONLY ADJUST INTERVAL WHEN NECESSARY, ONLY RESTART WHEN NECESSARY
     */
    // =============================================================================================
    @Test
    public void c20_whenNewIntervalSame__adjustEngineSpeed__intervalIsNotChanged() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c01_notActiveTask__whenEnabled__taskStartsRunning} */
        System.out.println("Tested in another TaskRunner test");
    }

    @Test
    public void c22_whenEnable_andNewIntervalDifferentFromOld__thenIntervalIsAdjusted() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes} */
        System.out.println("Tested in another TaskRunner test");
    }

    @Test
    public void c23_whenDisable_andNewIntervalDifferentFromOld__thenIntervalIsAdjusted() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c02_activeTask__whenDisabled__taskStopsRunning} */
        System.out.println("Tested in another TaskRunner test");
    }

    @Test
    public void c24_when_intervalUnchanged__then_adjustEngineSpeed_doesntCallRestart() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c01_notActiveTask__whenEnabled__taskStartsRunning} */
        System.out.println("Tested in another TaskRunner test");
    }

    @Test
    public void c25_intervalIsDefinedOnlyBy_activeTasks() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes} */
        System.out.println("Tested in another TaskRunner test");
    }


    /**
     * RUN CONSTANTLY AT INTERVALS
     */
    // =============================================================================================
    @Test
    public void c32_tasksRun_withDifferentIntervals() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes} */
        System.out.println("Tested in another TaskRunner test");
    }


    /**
     * RUN ONLY QUALIFIED TASKS
     */
    // =============================================================================================
    @Test
    public void c33_onlyActiveTasks_run() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test} */
        System.out.println("Tested in another TaskRunner test");
    }

    @Test
    public void c34_onlyTimeDueTasks_run() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test} */
        System.out.println("Tested in another TaskRunner test");
    }


    /**
     * SET TASK PARAMS
     */
    // =============================================================================================
    @Test
    public void c17_activateTask__makesTaskActive() {
        /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c01_notActiveTask__whenEnabled__taskStartsRunning()} */
        System.out.println("Tested in another TaskRunner test");
    }
}
