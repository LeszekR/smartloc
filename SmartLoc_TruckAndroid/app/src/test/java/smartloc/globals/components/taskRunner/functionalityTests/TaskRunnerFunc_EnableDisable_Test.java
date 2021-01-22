package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.globals.components.taskRunner.TaskEnableParams;
import smartloc.globals.components.taskRunner.testImplementation.EFakeTask;
import smartloc.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.test_helpers.waiting_counters.WaitingThread;
import smartloc.test_helpers.waiting_counters.WaitingUtils;
import smartloc.unitTestTools.TestUtils;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


public class TaskRunnerFunc_EnableDisable_Test extends TaskRunnerFunc {


        /** ENABLE DISABLE TASKS */
    // ============================================================================================
    @Test
    public void c01_notActiveTask__whenEnabled__taskStartsRunning() {
        // with
        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_3, void_1);
        TestUtils.prepTask(true, null, 0, FakeConfig.UNIT_3, void_3_nReps_1_storeTime);
        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_4, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        // when

        // TIME CALCULATION:
        // (TaskRunner calls adjustloopInterval - this is how startLoop() works)
        // + create TimerTask (10)
        // + delay (= DELAY_INSTANT_RUN_ONCE)
        // (==> only void_3 runs, void_1 is not active)
        // (TaskRunner adjusts loopInterval - from instant run to void_3.interval)
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + void_3.interval
        // (==> only void_3 runs, void_1 is not active)
        // + void_3 interval / 2
        // (... activate void_1, which has the same interval as void_3 ...)
        // (... both tasks are active now ...)
        // + void_3 interval / 2
        // (==> both tasks run)
        // + void_3 interval
        // (==> both tasks run)
        // + void_3 interval / 2 (...stop and verify here)
        final int void3interval = (int) void_3_nReps_1_storeTime.interval;
        int timeoutMs_SMALL = 10 + (int) fConfig.DELAY_INSTANT_RUN_ONCE
                + 10 + void3interval
                + void3interval / 2;
        int timeoutMs_BIG = timeoutMs_SMALL
                + (10 + void3interval / 2)
                + void3interval
                + 10 + void3interval / 2;

        WaitingThread waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, void3interval / 8);
        WaitingThread waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, void3interval / 8);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(false, null, false));
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        verify(taskOwner, times(2)).VOID_1_action();
        verify(taskOwner, times(4)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(2)).startLoop(any(), anyLong());
    }


    @Test
    public void c02_activeTask__whenDisabled__taskStopsRunning() {
        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_4, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        final int delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        final int timeNewTimerTask = 10;
        final int timeRestartEngine = timeNewTimerTask + delayInstant;
        final int timeRunTasks = 5;
        final int interval1 = (int) FakeConfig.UNIT_1;
        final int interval3 = interval1 * 3;

        int timeoutMs_SMALL, timeoutMs_BIG;
        int nVoid1 = 0, nVoid3 = 0, nRestart = 0;
        WaitingThread waitingThread_SMALL, waitingThread_BIG;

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

        // ...........................................................
        // engine_____  --S--\--\-c------i---------\-  ---
        // interval: 1  --\--\--\-x------------------  ---
        // interval: 3  --\-----2--------\---------\-  ---
        //              --1--2--3-4------5---------6-  ---
        // ...........................................................
        // engine_____  --S--\--\-ci--------\--------\-  ---
        // interval: 1  --\--\--\-x--------------------  ---
        // interval: 3  --\--------\--------\--------\-  ---
        //              --1--2--3-45--------6--------7-  ---

        // with
        TestUtils.prepTask(true, null, 0, interval1, void_1);
        TestUtils.prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 2;
        timeoutMs_BIG = timeoutMs_SMALL
                /* 4 */ + timeRestartEngine
                /* 5 */ + interval1 / 2 + timeRunTasks + timeRestartEngine
                /* 6 */ + interval3 + timeRunTasks
                /* 7 */ + interval3 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, interval1 / timeNewTimerTask);
        waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, interval1 / timeNewTimerTask);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.disableTask(void_1.id);
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 3;
        nVoid3 += 4;
        nRestart += 4;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());
    }


    @Test
    public void c03_activeTask__whenEnabled_noForceRestart__doesntCallAdjustEngineSpeed() {
        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_4, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        final int delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        final int timeNewTimerTask = 10;
        final int timeRestartEngine = timeNewTimerTask + delayInstant;
        final int timeRunTasks = 5;
        final int interval1 = (int) FakeConfig.UNIT_1;
        final int interval3 = interval1 * 3;

        int timeoutMs_SMALL, timeoutMs_BIG;
        int nVoid1 = 0, nVoid3 = 0, nRestart = 0;
        WaitingThread waitingThread_SMALL, waitingThread_BIG;

        // LEGEND
        // t - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => time to closest task
        // c - engine restarts once with interval = time to closest task
        // s - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
        // i - engine restarts once with interval = shortest task interval
        //
        // 0 - task is enabled but does not run
        // 1 - task is enabled and runs immediately
        // 2 - task runs sooner than its interval
        // x - task is disabled


        // NO FORCE-RESTART
        // ...........................................................
        // engine_____  --s--\--\--\--\--\-  -\--\--\--  ---
        // interval: 1  --\--\--\-0\--\--\-  -\--\--\--  ---
        // interval: 3  --\-----2-----2----  -2-----2--  ---
        //              --1--2--3-45--6--7-  --------6-  ---

        // with
        TestUtils.prepTask(true, null, 0, interval1, void_1);
        TestUtils.prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 2;
        timeoutMs_BIG = timeoutMs_SMALL
                /* 5 */ + interval1 / 2 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, interval1 / timeNewTimerTask);
        waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, interval1 / timeNewTimerTask);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(false, null, false));
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 6;
        nVoid3 += 3;
        nRestart += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());
    }


    @Test
    public void c04_activeTask__whenEnabled_withForceRestart__adjustsEngineSpeed() {
        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_4, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        final int delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        final int timeNewTimerTask = 10;
        final int timeRestartEngine = timeNewTimerTask + delayInstant;
        final int timeRunTasks = 5;
        final int interval1 = (int) FakeConfig.UNIT_1;
        final int interval3 = interval1 * 3;

        int timeoutMs_SMALL, timeoutMs_BIG;
        int nVoid1 = 0, nVoid3 = 0, nRestart = 0;
        WaitingThread waitingThread_SMALL, waitingThread_BIG;

        // LEGEND
        // t - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => time to closest task
        // c - engine restarts once with interval = time to closest task
        // s - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
        // i - engine restarts once with interval = shortest task interval
        //
        // 0 - task is enabled but does not run
        // 1 - task is enabled and runs immediately
        // 2 - task runs sooner than its interval
        // x - task is disabled


        // WITH RUN-ON-START & FORCE-RESTART
        // ...........................................................
        // engine_____  --s--\--\-i--\--\--\-  -\--\--\--
        // interval: 1  --\--\--\-1--\--\--\-  -\--\--\--
        // interval: 3  --\-----2-------\----  -2-----2--
        //              --1--2--3-4--5--6--7-  ----------

        // with
        TestUtils.prepTask(true, null, 0, interval1, void_1);
        TestUtils.prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL =
                /* 1 */ timeRestartEngine + timeRunTasks + timeRestartEngine
                /* 2 */ + interval1 + timeRunTasks
                /* 3 */ + interval1 + timeRunTasks
                /* 4 */ + interval1 / 2;
        timeoutMs_BIG = timeoutMs_SMALL
                /* 5 */ + interval1 + timeRunTasks
                /* 6 */ + interval1 + timeRunTasks
                /* 7 */ + interval1 + timeRunTasks
                /* test */ + interval1 / 2;

        waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, interval1 / timeNewTimerTask);
        waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, interval1 / timeNewTimerTask);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(true, null, true));
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 7;
        nVoid3 += 3;
        nRestart += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());
    }


    @Test
    public void c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes() {
        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_4, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        final int delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        final int timeNewTimerTask = 10;
        final int timeRunTasks = 5;
        final int interval1 = (int) FakeConfig.UNIT_1;
        final int interval3 = (int) FakeConfig.UNIT_3;
        int timeoutMs_SMALL, timeoutMs_BIG;
        int nVoid1 = 0, nVoid3 = 0, nRestart = 0;
        WaitingThread waitingThread_SMALL, waitingThread_BIG;

        // LEGEND
        // t - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => time to closest task
        // S - engine restarts twice with interval = DELAY_INSTANT_RUN_ONCE => shortest task interval
        // i - engine restarts once with interval = shortest task interval
        //
        // 0 - task is enabled but does not run
        // 1 - task is enabled and runs immediately
        // 2 - task runs sooner than its interval

        // NO FORCE-RESTART
        // ...........................................................

        System.out.println("\n\n\t== case 1 ==============================\n");

        // ...........................................................
        // engine_____  ---S--------\--\--\--\-  -\--\--\-
        // interval__8  ---\--------\--------\-  -------\-
        // interval__2  ----------0-2--\--\--\-  -\--\--\-

        // with
        TestUtils.prepTask(false, null, 0, interval1, void_1);
        TestUtils.prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL = timeNewTimerTask + delayInstant + timeRunTasks
                + timeNewTimerTask + (interval3 - interval1 / 2);
        timeoutMs_BIG = timeoutMs_SMALL
                + interval1 / 2 + timeRunTasks
                + (interval1 + timeRunTasks) * 3
                + interval1 / 2;

        waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, interval1 / timeNewTimerTask);
        waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, interval1 / timeNewTimerTask);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(false, null, false));
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 4;
        nVoid3 += 3;
        nRestart += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());


        System.out.println("\n\n\t== case 2 ==============================\n");

        // ...........................................................
        // engine_____  ---s--------\-i--\--\--\--\--\-
        // interval: 3  ---\--------\-------2--------\-
        // interval: 1  --------------0--1--\--\--\--\-

        // with
        TestUtils.prepTask(false, null, 0, interval1, void_1);
        TestUtils.prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL = timeNewTimerTask + delayInstant + timeRunTasks
                + timeNewTimerTask + interval3 + timeRunTasks
                + interval1 / 2;
        timeoutMs_BIG = timeoutMs_SMALL
                + timeNewTimerTask + delayInstant + timeRunTasks
                + (interval1 + timeRunTasks) * 5
                + interval1 / 2;

        waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, interval1 / timeNewTimerTask);
        waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, interval1 / timeNewTimerTask);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(false, null, false));
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 5;
        nVoid3 += 4;
        nRestart += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());


        System.out.println("\n\n\t== case 3 ==============================\n");

        // ...........................................................
        // engine_____  --\--\--\--\--\--\--\--\--\--\--
        // interval: 3  -------0------2--------\--------
        // interval: 1  --\--\--\--\--\--\--\--\--\--\--

        // with
        TestUtils.prepTask(true, null, 0, interval1, void_1);
        TestUtils.prepTask(false, null, 0, interval3, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL = timeNewTimerTask + delayInstant + timeRunTasks
                + timeNewTimerTask + interval1 + timeRunTasks
                + interval1 / 2;
        timeoutMs_BIG = timeoutMs_SMALL
                + interval1 / 2 + timeRunTasks
                + (interval1 + timeRunTasks) * 2
                + interval1 / 2;

        waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, interval1 / timeNewTimerTask);
        waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, interval1 / timeNewTimerTask);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.enableTask(void_3_nReps_1_storeTime.id, new TaskEnableParams(false, null, false));
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 5;
        nVoid3 += 1;
        nRestart += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());

        System.out.println("\n\n\t== case 4 ==============================\n");

        // WITH RUN-ON-START & FORCE-RESTART
        // ...........................................................
        // ...........................................................
        // engine_____  ---\--------i-  -\--\--\--\--\--\-
        // interval: 3  ---\--------\-  -------\--------\-
        // interval: 1  ----------1-2-  -\--\--\--\--\--\-

        // with
        TestUtils.prepTask(false, null, 0, interval1, void_1);
        TestUtils.prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL = timeNewTimerTask + delayInstant + timeRunTasks
                + timeNewTimerTask + (interval3 - interval1 / 2);
        timeoutMs_BIG = timeoutMs_SMALL
                + timeRunTasks
                + interval1 / 2
                + timeNewTimerTask + delayInstant + timeRunTasks
                + interval1 / 4;

        waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, interval1 / timeNewTimerTask);
        waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, interval1 / timeNewTimerTask);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(true, null, true));
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 2;
        nVoid3 += 2;
        nRestart += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());


        System.out.println("\n\n\t== case 5 ==============================\n");

        // ...........................................................
        // engine_____  ---\--------\-s--\--\-  -\--\--\--
        // interval: 3  ---\--------\-------2-  -------\--
        // interval: 1  --------------1--\--\-  -\--\--\--

        // with
        TestUtils.prepTask(false, null, 0, interval1, void_1);
        TestUtils.prepTask(true, null, 0, interval3, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL = timeNewTimerTask + delayInstant + timeRunTasks
                + timeNewTimerTask + interval3 + timeRunTasks
                + interval1 / 2;
        timeoutMs_BIG = timeoutMs_SMALL
                + timeRunTasks
                + timeNewTimerTask + delayInstant + interval1 + timeRunTasks
                + interval1 + timeRunTasks
                + interval1 / 4;

        waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, interval1 / timeNewTimerTask);
        waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, interval1 / timeNewTimerTask);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.enableTask(void_1.id, new TaskEnableParams(true, null, true));
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 3;
        nVoid3 += 3;
        nRestart += 3;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());


        System.out.println("\n\n\t== case 6 ==============================\n");

        // ...........................................................
        // engine_____  --\--\--\--\--\-  -\--\--\--\--\--\
        // interval: 3  -------1------2-  -------\--------\
        // interval: 1  --\--\--\--\--\-  -\--\--\--\--\--\

        // with
        TestUtils.prepTask(true, null, 0, interval1, void_1);
        TestUtils.prepTask(false, null, 0, interval3, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL = timeNewTimerTask + delayInstant + timeRunTasks
                + interval1 + timeRunTasks
                + interval1 / 2;
        timeoutMs_BIG = timeoutMs_SMALL
                + timeRunTasks
                + interval1 / 2 + timeRunTasks
                + interval1 * 2 + timeRunTasks
                + interval1 / 4;

        waitingThread_SMALL = WaitingUtils.justStartWaiting(timeoutMs_SMALL, interval1 / timeNewTimerTask);
        waitingThread_BIG = WaitingUtils.justStartWaiting(timeoutMs_BIG, interval1 / timeNewTimerTask);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_SMALL);
        runnerVoid.enableTask(void_3_nReps_1_storeTime.id, new TaskEnableParams(true, null, true));
        WaitingUtils.joinWaitingThread(waitingThread_BIG);
        runnerVoid.stopTaskLoop();

        // then
        assertFalse(engineVoid.isRunning());
        nVoid1 += 5;
        nVoid3 += 2;
        nRestart += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());
    }
}
