package smartloc.globals.components.taskRunner.methodTests;

import org.junit.Test;

import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.components.taskRunner.TaskEnableParams;
import smartloc.globals.components.taskRunner.testImplementation.EFakeTask;
import smartloc.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.info.infoForPhoneUser.controller.problems.Problems;
import smartloc.test_helpers.waiting_counters.WaitingThread;
import smartloc.test_helpers.waiting_counters.WaitingUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.unitTestTools.TestUtils.prepTask;
import static smartloc.unitTestTools.TestUtils.prepTaskWithInterval;
import static smartloc.unitTestTools.TestUtils.printCaseSeparator;


public class TaskRunnerMeth_adjustEngineSpeed_Test extends TaskRunnerMeth {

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
     * InputadjustEngineSpeedIfShould()
     */
    // ==============================================================================================
    @Test
    public void c10__setsIntervalToMinimalOf_onlyTasksWhoShouldRun_andIgnoresTheRest() {
        doNothing().when(engineVoid).startLoop(any(), anyLong());
//        long exp = interval2;
        long timeNow = 1000L;

        // takes to calculation all tasks which are active
        // ignores tasks which are not active
        prepTask(fConfig, false, 5, timeNow + interval1, void_1);
        prepTaskWithInterval(fConfig, true, 5, timeNow + interval2, interval2, void_3_nReps_1_storeTime);
        prepTask(fConfig, true, 5, timeNow + interval4, void_4_nReps_3_storeTime_runSetter);
        runnerVoid.adjustEngineSpeedIfShould(true, null, timeNow);
        assertEquals(interval2, runnerVoid.getLoopInterval());

        // ...........................................................
        // takes to calculation tasks which have no nReps
        // and sets interval to nReps=null task because it is shortest here
        // (=> DO NOT ASSERT THIS - after refactoring nReps only affect loopInterval through enable/disable task):
//        prepTask(fConfig, false, 5, timeNow + interval1, interval1, void_1);
//        prepTask(fConfig, true, null, timeNow + interval2, interval2, void_3_nReps_1_storeTime);
//        prepTask(fConfig, true, 5, timeNow + interval4, interval4, void_4_nReps_3_storeTime_runSetter);
//        runnerVoid.adjustEngineSpeedIfShould(true, null, timeNow);
//        assertEquals(interval2, runnerVoid.getLoopInterval());

        // ignores tasks which have nReps and nReps  = 0
        // takes to calculation tasks which have nReps and nReps > 0
        // (=> DO NOT ASSERT THIS - the task should be NOT ACTIVE):
    }


    @Test
    public void c11_ifNewIntervalSameAsOld__doesNothing_andEngineKeepsRunning() {
        prepTask(fConfig, false, null, 0, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, true);

        final int delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        final int timeNewTimerTask = 10;
        final int timeRunTasks = 5;
        final int interval1 = (int) FakeConfig.UNIT_1;
        final int interval3 = interval1 * 3;
        int timeoutMs_SMALL, timeoutMs_BIG;
        int nVoid1 = 0, nVoid3 = 0, nRestart = 0;
        WaitingThread waitingThread_SMALL, waitingThread_BIG;


        printCaseSeparator(1);

        // ...........................................................
        // engine_____  ---s--\--\--\-  -\--\--\--\--\--\-
        // interval__1  ---\--\--\--\-  -\--\--\--\--\--\-
        // interval__1  --------01--\-  -\--\--\--\--\--\-

        // with
        prepTask(fConfig, true, null, 0, void_1);
        prepTaskWithInterval(fConfig, false, null, 0, interval1, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL = timeNewTimerTask + delayInstant + timeRunTasks
                + interval1 + timeRunTasks
                + interval1 / 2;
        timeoutMs_BIG = timeoutMs_SMALL
                + interval1 / 2 + timeRunTasks
                + interval1 + timeRunTasks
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
        nVoid1 += 4;
        nVoid3 += 2;
        nRestart += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());


        printCaseSeparator(2);

        // ...........................................................
        // engine_____  ---s--\--\--\--\--\-  -\--\--\--\-
        // interval__1  ---\--\--\--\--\--\-  -\--\--\--\-
        // interval__3  --------0------2----  -\--\--\--\-

        // with
        prepTask(fConfig, true, null, 0, void_1);
        prepTaskWithInterval(fConfig, false, null, 0, interval3, void_3_nReps_1_storeTime);

        // when
        timeoutMs_SMALL = timeNewTimerTask + delayInstant + timeRunTasks
                + interval1 + timeRunTasks
                + interval1 / 2;
        timeoutMs_BIG = timeoutMs_SMALL
                + interval1 / 2 + timeRunTasks
                + (interval1 + timeRunTasks) * 3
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
        nVoid1 += 6;
        nVoid3 += 1;
        nRestart += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(nRestart)).startLoop(any(), anyLong());
    }


    @Test
    public void c12__ifNewIntervalDifferent_andNoProblemsPreventingRun__callsEngineRestart_withNullProblems() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        long expInterval;
        final long timeNow = 1000L;
        final boolean noEngineRestart;
        final ProblemArr nullProblems;

        // with - loopInterval = 0, engine running
        expInterval = 0;
        assertEquals(expInterval, runnerVoid.getLoopInterval());
        doReturn(true).when(engineVoid).isRunning();

        // when - new loopInterval different = 2, ProblemArr = null
        noEngineRestart = false;
        nullProblems = null;
        expInterval = interval3;
        prepTask(fConfig, false, null, timeNow + interval1, void_1);
        prepTask(fConfig, true, null, timeNow + expInterval, void_3_nReps_1_storeTime);
        prepTask(fConfig, true, null, timeNow + interval4, void_4_nReps_3_storeTime_runSetter);

        runnerVoid.adjustEngineSpeedIfShould(noEngineRestart, nullProblems, timeNow);

        // then
        assertEquals(expInterval, runnerVoid.getLoopInterval());
        verify(engineVoid, times(1)).restartLoop(eq(null), anyLong());
    }


    @Test
    public void c13_ifNewIntervalDifferent_andHasProblemsPreventingRun__callsEngineRestart_withThoseProblems() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        long expInterval;
        final long timeNow = 50000L;
        final boolean noEngineRestart;
        ProblemArr problems;

        // with - loopInterval = 0, engine running
        expInterval = 0;
        assertEquals(expInterval, runnerVoid.getLoopInterval());
        doReturn(true).when(engineVoid).isRunning();

        // when - new loopInterval different = 2, ProblemArr = null
        noEngineRestart = false;
        problems = new ProblemArr();
        problems.add(Problems.NETWORK_OFF);
        problems.add(Problems.PASSWORD_MISSING);
        expInterval = interval3;
        prepTask(fConfig, false, null, timeNow + interval1, void_1);
        prepTask(fConfig, true, null, timeNow + expInterval, void_3_nReps_1_storeTime);
        prepTask(fConfig, true, null, timeNow + interval4, void_4_nReps_3_storeTime_runSetter);
//        expInterval = 2;
//        TestUtils.prepTask(false, null, 0, 1, void_1, fConfig);
//        TestUtils.prepTask(true, null, 0, expInterval, void_3_nReps_1_storeTime, fConfig);
//        TestUtils.prepTask(true, null, 0, 3, void_4_nReps_3_storeTime_runSetter, fConfig);

        runnerVoid.adjustEngineSpeedIfShould(noEngineRestart, problems, 100L);

        // then - calls restartLoop() once, passes problems to it
        assertEquals(expInterval, runnerVoid.getLoopInterval());
        verify(engineVoid, times(1)).restartLoop(acProblemArr.capture(), eq(expInterval));
        assertEquals(problems, acProblemArr.getValue());
    }


    /**
     * ENABLE-DISABLE TASKS DEPENDANT ON SUCCESS
     */
    // ==============================================================================================
//    @Test
//    public void h30_calls_setSuccessDependantTasks() {
//        doNothing().when(engineVoid).restartLoop(any(), anyLong());
//        runnerVoid = spy(runnerVoid);
//
//        runnerVoid.adjustEngineSpeedIfShould(false, null, 0L);
//        verify(runnerVoid, times(1)).setSuccessDependantTask();
//    }


    @Test
    public void h44_with_taskTimeNextRun_closerThanMinInterval__adjustsSpeed_toRunAtTheTaskTimeNextRun() {
        WaitingThread waitingThread;
        int timeoutMs;
        long expected;
        int void1Interval = (int) void_1.getInterval();
        int void3Interval = (int) void_3_nReps_1_storeTime.getInterval();
        void_4_nReps_3_storeTime_runSetter.setActive(false);

        // prepare TaskRunner
        // - start and stop - interval only sets in enableTask or runAllTasks
        // - check interval is now equal to shortest of active tasks
        // FakeTaskRunnerVoid starts with tasks that should set the interval to DELAY_INSTANT_RUN_ONCE
        runnerVoid.startTaskLoop(null);
        runnerVoid.stopTaskLoop();
        assertEquals(fConfig.DELAY_INSTANT_RUN_ONCE, runnerVoid.getLoopInterval());

        // prepare tasks
        // - short-interval + few-reps (this one will end - here TaskRunner should adjust interval)
        // - long-interval + more reps
        System.out.println("\n\t================\n");
        void_1.setNReps(2);
        void_3_nReps_1_storeTime.setNReps(100);

        // TIME CALCULATION:
        // (TaskRunner calls adjustEngineSpeedIfShould(true, ...) - this is how startLoop() works)
        // + create TimerTask (10)
        // + DELAY_INSTANT_RUN_INTERVAL
        // (both tasks run)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because now void_1 is shortest)
        // + create TimerTask (10)
        // + void_1.getInterval()
        // (only void_1 runs, void_3 waits for its timeNextRun)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because void_1 just used-up its last nReps)
        // (new interval = void_3.getInterval() - void_1.getInterval())
        // + create TimerTask (10)
        // + margin < newInterval
        // (... now stop and verify loopInterval should be = void_3.getInterval() - void_1.getInterval())
        timeoutMs = (int) (10 + fConfig.DELAY_INSTANT_RUN_ONCE +
                10 + void1Interval +
                10 + void1Interval);

        // run TaskRunner long enough for the few-reps task to do all its reps
        waitingThread = WaitingUtils.justStartWaiting(timeoutMs, void1Interval / 10);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread);
        runnerVoid.stopTaskLoop();

        // - TaskRunner.getInterval() = longActiveTask.getInterval() - shortFinishedTask.getInterval()
        assertTrue(runnerVoid.getLoopInterval() > void_1.getInterval());
        assertTrue(runnerVoid.getLoopInterval() < (void_3_nReps_1_storeTime.getInterval() - void_1.getInterval()));
    }


    @Test
    public void h46_with_engineSpeedAdjustedToClosestNextRun__afterRun_adjustsSpeed_toMinInterval() {
        WaitingThread waitingThread;
        int timeoutMs;
        int interval = (int) void_1.getInterval();

        void_4_nReps_3_storeTime_runSetter.setActive(false);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_storeTime_runSetter.id, false);

        // TIME CALCULATION:
        // (TaskRunner calls adjustloopInterval - this is how startLoop() works)
        // + delay (= interval)
        // + create TimerTask (10)
        // (==> both tasks run)
        // + void_1.getInterval()
        // (==> only void_1 runs, void_3 waits for its timeNextRun)
        // (TaskRunner adjusts loopInterval - because void_1 just used-up its last nReps)
        // (new interval = void_3.getInterval() - void_1.getInterval())
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + newInterval
        // (==> only void_3 runs, void_1 doesn't since its nReps = 0 now)
        // (TaskRunner adjusts interval - to its shortest active LoopTask - void_3)
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + void_3.getInterval()
        // (==> void_3 runs, TaskRunner does not adjust - no need)
        // + margin < newInterval (...stop and verify here)
        int void3Inteval = (int) void_3_nReps_1_storeTime.getInterval();
        int newInterval = void3Inteval - interval;
        timeoutMs = interval + 10 + interval + 10 + newInterval + 10 + void3Inteval + (int) (newInterval * 0.5);

        System.out.println("\n\t================\n\t================\n");

        // prepare TaskRunner
        // - start and stop - interval only sets in enableTask or runAllTasks
        // - check its interval now - should be short
        // FakeTaskRunnerVoid starts with tasks that should set the interval to vod_1.getInterval()
        runnerVoid.startTaskLoop(null);
        runnerVoid.stopTaskLoop();
        assertEquals(fConfig.DELAY_INSTANT_RUN_ONCE, runnerVoid.getLoopInterval());
        System.out.println("\n\t================\n");

        // prepare tasks
        // - short-interval + few-reps (this one will end - here TaskRunner should adjust interval)
        // - long-interval + more reps
        void_1.setNReps(2);
        void_3_nReps_1_storeTime.setNReps(100);

        // run TaskRunner long enough for the few-reps task to do all its reps
        waitingThread = WaitingUtils.justStartWaiting(timeoutMs, interval / 10);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread);
        runnerVoid.stopTaskLoop();

        // verify
        // - adjustInterval() should have been called 2 times
        // - TaskRunner.loopInterval = full interfal of the remaining task (no longer just part of it calculated as nextRun)
        assertEquals(void_3_nReps_1_storeTime.getInterval(), runnerVoid.getLoopInterval());
    }


    @Test
    public void h48_with_taskTimeNextRunExpired__engineInterval_isNotLessThan_DELAY_INSTANT_RUN_ONCE() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());

        // with
        long otherInterval = interval3;
        runnerVoid.setLoopInterval(otherInterval);
        assertEquals(otherInterval, runnerVoid.getLoopInterval());

        final long timeNow = 100L;
        prepTaskWithInterval(fConfig, true, null, timeNow - 1, otherInterval, void_1);
        prepTask(fConfig, true, null, timeNow + interval3, void_3_nReps_1_storeTime);
        prepTask(fConfig, true, null, timeNow + interval4, void_4_nReps_3_storeTime_runSetter);
//        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, true);

        // when
        runnerVoid.adjustEngineSpeedIfShould(false, null, timeNow);

        // then
        assertEquals(delayInstant, runnerVoid.getLoopInterval());
    }

    @Test
    public void h50_whenAllTasksDeactivate__engineStops() {
        // with
        prepTaskWithInterval(fConfig, true, 2, 0, interval2, void_1);
        prepTaskWithInterval(fConfig, true, 1, 0, interval2, void_3_nReps_1_storeTime);
        prepTask(fConfig, false, null, 0, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getSuccessMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, true);

        // when

        // TIME CALCULATION:
        // (TaskRunner calls adjustloopInterval - this is how startLoop() works)
        // + create TimerTask (10)
        // + delay (= DELAY_INSTANT_RUN_ONCE)
        // (==> both tasks run, void_3 deactivates since nReps finished)
        // (TaskRunner adjusts loopInterval - from instant run to void_1.getInterval())
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + void_1.getInterval()
        // (==> only void_1 runs, and deactivates since nReps finished)
        // (TaskRunner stops engine - no active tasks left)
        // + some margin (...stop and verify here)
        final int interval = (int) void_1.getInterval();
        int timeoutMs = (int) (10 + fConfig.DELAY_INSTANT_RUN_ONCE + 10 + interval + interval * 3);

        WaitingThread waitingThread = WaitingUtils.justStartWaiting(timeoutMs, interval / 4);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread);
//        runnerVoid.stopTaskLoop();

        // then
        verify(taskOwner, times(2)).VOID_1_action();
        verify(taskOwner, times(1)).VOID_3_NREPS_1_STORETIME_action();
        verify(engineVoid, times(2)).startLoop(any(), anyLong());
        verify(engineVoid, times(3)).stopLoop();
        assertFalse(engineVoid.isRunning());
    }
}