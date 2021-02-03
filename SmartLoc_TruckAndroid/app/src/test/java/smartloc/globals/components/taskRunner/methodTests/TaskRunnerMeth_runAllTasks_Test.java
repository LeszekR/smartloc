package smartloc.globals.components.taskRunner.methodTests;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;

import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.components.taskRunner.LoopTask;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwner;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerVoid;
import smartloc.test_helpers.waiting_counters.WaitingThread;
import smartloc.test_helpers.waiting_counters.WaitingUtils;
import smartloc.unitTestTools.TestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.unitTestTools.TestUtils.printCaseSeparator;


public class TaskRunnerMeth_runAllTasks_Test extends TaskRunnerMeth {

    @Captor private ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);


    // RUNALLTASKS()
    // ==============================================================================================
    @Test
    public void j04_runAllTasks__whenVoid__runsAllTasks() {
        doNothing().when(engineVoid).startLoop(any(), anyLong());
        void_1.setActive(true);
        void_3_nReps_1_storeTime.setActive(true);
        void_4_nReps_3_storeTime_runSetter.setActive(true);
        void_4_nReps_3_storeTime_runSetter.setNReps(null);

        // Necessary for the fakeTaskOwnerWithSuccess not to throw when asked if void_4 should stop
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_storeTime_runSetter.id, false);

        runnerVoid.runAllTasks(null);

        verify(taskOwnerWithSuccess, times(1)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
        verify(taskOwner, times(1)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwner, times(1)).VOID_1_action();
    }


    @Test
    public void j05_runAllTasks__whenNotVoid__runsAllTasks_withReceivedInputValue() {
        doNothing().when(engineVoid).startLoop(any(ProblemArr.class), anyLong());
        input_1_nReps_2.setActive(true);
        input_1_runSetter.setActive(true);
        input_2.setActive(true);
        input_3_storeTime_runSetter.setActive(true);
        taskOwnerWithSuccess.getSuccessMap().put(input_3_storeTime_runSetter.id, false);

        Integer input = 85;
        runnerInput.runAllTasks(input);

        verify(taskOwnerWithSuccess, times(1)).INPUT_4_STORETIME_RUNSETTER_action(captor.capture());
        assertEquals(input, captor.getValue());
        verify(taskOwner, times(1)).INPUT_2_action(captor.capture());
        assertEquals(input, captor.getValue());
        verify(taskOwnerWithSuccess, times(1)).INPUT_1_RUNSETTER_action(captor.capture());
        assertEquals(input, captor.getValue());
        verify(taskOwner, times(1)).INPUT_1_NREPS_action(captor.capture());
        assertEquals(input, captor.getValue());
    }


    @Test
    public void j06_runAllTasks__runsOnlyTasks_thatQualifyForRunning_andSkipsAllTheRest() {
        doNothing().when(engineVoid).startLoop(any(ProblemArr.class), anyLong());
        int count_1 = 0;
        int count_3 = 0;
        int count_4 = 0;

        taskOwnerWithSuccess.getSuccessMap().put(input_3_storeTime_runSetter.id, false);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_storeTime_runSetter.id, false);


        // should skip tasks that are not active
        // ....................................................................

        // go 1
        TestUtils.prepTask(fConfig, false, null, 0, void_1);
        TestUtils.prepTask(fConfig, true, null, 0, void_3_nReps_1_storeTime);
        TestUtils.prepTask(fConfig, false, null, 0, void_4_nReps_3_storeTime_runSetter);
        count_1 += 0;
        count_3 += 1;
        count_4 += 0;
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();

        // go 2
        TestUtils.prepTask(fConfig, true, null, 0, void_1);
        TestUtils.prepTask(fConfig, true, null, 0, void_3_nReps_1_storeTime);
        TestUtils.prepTask(fConfig, false, null, 0, void_4_nReps_3_storeTime_runSetter);
        count_1 += 1;
        count_3 += 1;
        count_4 += 0;
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();


//        // should skip tasks that have nReps!=null and nReps==0
//        // ....................................................................
//
//        // go 1
//        void_1.setActive(true);
//        void_3_nReps_1_storeTime.setActive(true);
//        void_4_nReps_3_storeTime_runSetter.setActive(true);
//
//        void_1.setTimeNextRun(0);
//        void_3_nReps_1_storeTime.setTimeNextRun(0);
//        void_4_nReps_3_storeTime_runSetter.setTimeNextRun(0);
//
//        void_1.setNReps(null);
//        void_3_nReps_1_storeTime.setNReps(0);
//        void_4_nReps_3_storeTime_runSetter.setNReps(1);
//
//        count_1 += 1;
//        count_3 += 0;
//        count_4 += 1;
//
//        runnerVoid.runAllTasks(null);
//        verify(taskOwner, times(count_1)).VOID_1_action();
//        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
//        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
//
//        // go 2
//        void_1.setTimeNextRun(0);
//        void_3_nReps_1_storeTime.setTimeNextRun(0);
//        void_4_nReps_3_storeTime_runSetter.setTimeNextRun(0);
//
//        void_3_nReps_1_storeTime.setNReps(0);
//        void_4_nReps_3_storeTime_runSetter.setNReps(0);
//
//        count_1 += 1;
//        count_3 += 0;
//        count_4 += 0;
//
//        runnerVoid.runAllTasks(null);
//        verify(taskOwner, times(count_1)).VOID_1_action();
//        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
//        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();


        // should skip tasks whose timeNextRun is not due yet
        // ....................................................................
        long timeDue = System.currentTimeMillis();
        long timeNotDue = timeDue + fConfig.INTERVAL_MARGIN * 10;
        long timeExpired = timeDue - fConfig.INTERVAL_MARGIN * 10;

        // go 1
        TestUtils.prepTask(fConfig, true, null, timeDue, void_1);
        TestUtils.prepTask(fConfig, true, 2, timeExpired, void_3_nReps_1_storeTime);
        TestUtils.prepTask(fConfig, true, 2, timeNotDue, void_4_nReps_3_storeTime_runSetter);
        count_1 += 1;
        count_3 += 1;
        count_4 += 0;
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();

        // go 2
        TestUtils.prepTask(fConfig, true, null, timeNotDue, void_1);
        TestUtils.prepTask(fConfig, true, 2, timeDue, void_3_nReps_1_storeTime);
        TestUtils.prepTask(fConfig, true, 2, timeNotDue, void_4_nReps_3_storeTime_runSetter);
        count_1 += 0;
        count_3 += 1;
        count_4 += 0;
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
    }


    @Test
    public void j07_runAllTasks__runsTasksAtDifferent_individuallySet_intervals() {
        TestUtils.prepTask(fConfig, true, null, 0, void_1);
        TestUtils.prepTask(fConfig, true, null, 0, void_3_nReps_1_storeTime);
        TestUtils.prepTask(fConfig, true, null, 0, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_storeTime_runSetter.id, true);

        // TIME CALCULATION
        // ...........................................................
        // engine_____  ---s--\--\--\--\--\-  -\--\--\--\-
        // interval__1  ---\--\--\--\--\--\-  -\--\--\--\-
        // interval__3  ---\-----2--------\-  -------\----
        // interval_BIG ---\--------2-------  ------------

        int timeoutMs = (int) (
                // (TaskRunner calls adjustEngineSpeedIfShould(true, ...) - this is how startLoop() works)
                // (at start interval = DELAY_INSTANT_RUN_INTERVAL)
                // (create TimerTask  = 10)
                timeNewTimerTask + delayInstant + timeRunTasks
                // (=> all tasks run)
                // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - setting loopInterval to void_1)
                // (create TimerTask  = 10)
                + timeNewTimerTask + interval1+ timeRunTasks
                // (=> void_1 runs)
                + interval1+ timeRunTasks
                // (=> void_1 runs, void_3 runs because restart delayed engine rythm and now it falls between timer calls)
                + interval1+ timeRunTasks
                // (=> void_1 runs)
                + interval1+ timeRunTasks
                // (=> void_1 runs)
                + interval1+ timeRunTasks
                // (=> void_1 runs, void_3 runs)
                + interval1/ 2
                // (test margin < void_1.getInterval() ...stop and verify here)
        );

        WaitingThread waitingThread = WaitingUtils.justStartWaiting(timeoutMs, interval1 / 10);
        runnerVoid.runAllTasks(null);
        WaitingUtils.joinWaitingThread(waitingThread);
        runnerVoid.stopTaskLoop();

        verify(taskOwner, times(6)).VOID_1_action();
        verify(taskOwner, times(3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(2)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
    }


    @Test
    public void j08_runAllTasks__whenTaskHasNReps_andGotDownToZeroReps__taskIsDisabled_andIntervalIsAdjusted() {
        int nVoid_1 = 0, nVoid_3 = 0, nAdjustStart = 0;
        long expected, actual;
        int timeoutMs;
        WaitingThread waitingThread;

        int void1Interval = (int) void_1.getInterval();
        int void3Interval = (int) void_3_nReps_1_storeTime.getInterval();
        void_4_nReps_3_storeTime_runSetter.setActive(false);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_storeTime_runSetter.id, false);


        System.out.println("\n\t== case 1 ==============================\n");

        // CASE 1.
        // When 2 tasks - longer and shorter - run, and the shorter finished its reps then
        // TaskRunner.loopInterval is adjusted to the remaining time of the longer tasks.getInterval()
        // (loopInterval = longer.getInterval() - shorter.getInterval())
        // ...........................................................
        // prepare TaskRunner
        // - start and stop - interval only sets in enableTask or runAllTasks
        // - check its interval
        // FakeTaskRunnerVoid starts with tasks that should set the interval to void_1.getInterval()
        runnerVoid.startTaskLoop(null);
        runnerVoid.stopTaskLoop();
        nAdjustStart += 1;
        verify(engineVoid, times(nAdjustStart)).startLoop(eq(null), anyLong());
        assertEquals(fConfig.DELAY_INSTANT_RUN_ONCE, runnerVoid.getLoopInterval());

        // prepare tasks
        // - short-interval + few-reps (this one will end - here TaskRunner should adjust interval)
        // - long-interval + more reps
        void_1.setNReps(2);
        void_3_nReps_1_storeTime.setNReps(100);
        System.out.println("\n\t================\n");

        // TIME CALCULATION:
        // (TaskRunner calls adjustEngineSpeedIfShould(true, ...) - this is how startLoop() works)
        // (at start interval = DELAY_INSTANT_RUN_INTERVAL)
        // + create TimerTask (10)
        // + DELAY_INSTANT_RUN_INTERVAL
        // (both tasks run)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because now void_1 is shortest)
        // + create TimerTask (10)
        // + void_1.getInterval()
        // (only void_1 runs, void_3 waits for its timeNextRun)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because void_1 just used-up its last nReps)
        // (new interval = void_3.getInterval() - void_1.getInterval())
        // + margin < newInterval (...stop and verify here)
        timeoutMs = (int) (10 + fConfig.DELAY_INSTANT_RUN_ONCE +
                10 + void_1.getInterval() +
                (int) (void3Interval / 2));

        // run TaskRunner long enough for the few-reps task to do all its reps
        waitingThread = WaitingUtils.justStartWaiting(timeoutMs, void1Interval / 10);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread);
        runnerVoid.stopTaskLoop();

        // verify
        // - few-reps task should have only run so many times
        // - few-reps task should have nReps = 0 afterwards
        // - TaskRunner should have called adjustEngineSpeedIfShould() 3 times
        nVoid_1 += 2;
        nVoid_3 += 1;
        verify(taskOwner, times(nVoid_1)).VOID_1_action();
        verify(taskOwner, times(nVoid_3)).VOID_3_NREPS_1_STORETIME_action();

        actual = void_1.getNReps();
        assertEquals(0, actual);
        assertFalse(void_1.isActive());

        nAdjustStart += 3;
        verify(engineVoid, times(nAdjustStart)).startLoop(any(), anyLong());
//        verify(engineVoid, times(nAdjustStart)).startLoop(eq(null), anyLong());


        printCaseSeparator(2);

        // CASE 2
        // When 2 tasks - longer and shorter - run, and the shorter finished its reps then, and
        // enough time passed for the longer to run again, then TaskRunner.loopInterval
        // is adjusted to the longer tasks.getInterval().
        // (loopInterval = longer.getInterval())
        // ...........................................................
        // prepare TaskRunner
        // - start and stop - interval only sets in enableTask or runAllTasks
        // - check its interval
        // FakeTaskRunnerVoid starts with tasks that should set the interval to void_1.getInterval()
        TestUtils.prepTask(fConfig, true, null, 0, void_1);
        runnerVoid.startTaskLoop(null);
        runnerVoid.stopTaskLoop();
        nAdjustStart += 1;
        verify(engineVoid, times(nAdjustStart)).startLoop(eq(null), anyLong());
        assertEquals(fConfig.DELAY_INSTANT_RUN_ONCE, runnerVoid.getLoopInterval());
        System.out.println("\n\t================\n");

        // TIME CALCULATION:
        // (TaskRunner calls adjustEngineSpeedIfShould(true, ...) - this is how startLoop() works)
        // + create TimerTask (10)
        // + DELAY_INSTANT_RUN_INTERVAL
        // (==> both tasks run)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because now void_1 is shortest)
        // + create TimerTask (10)
        // + void_1.getInterval()
        // (==> only void_1 runs, void_3 waits for its timeNextRun)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because void_1 just used-up its last nReps)
        // + create TimerTask (10)
        // + void_3.getInterval() - void_1.getInterval()
        // (==> only void_3 runs, void_1 doesn't since its nReps = 0 now)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - to its shortest active LoopTask - void_3)
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + void_3.getInterval()
        // (==> void_3 runs, TaskRunner does not adjust - no need)
        // + margin < newInterval (...stop and verify here)
        timeoutMs = (int) (10 + fConfig.DELAY_INSTANT_RUN_ONCE +
                10 + void1Interval +
                10 + void3Interval - void1Interval +
                10 + void3Interval +
                (int) (void3Interval * 0.5));

        // prepare tasks
        // - short-interval + few-reps (this one will end - here TaskRunner should adjust interval)
        // - long-interval + more reps
        void_1.setNReps(2);
        void_3_nReps_1_storeTime.setNReps(100);

        // run TaskRunner long enough for the few-reps task to do all its reps
        waitingThread = WaitingUtils.justStartWaiting(timeoutMs, void1Interval / 10);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread);
        runnerVoid.stopTaskLoop();

        // verify
        // - few-reps task should have only run so many times
        // - few-reps task should have nReps = 0 afterwards
        // - few-reps task should be deactivated afterwards
        // - TaskRunner should have adjusted interval
        // - adjustEngineSpeedIfShould called 4 times
        nVoid_1 += 2;
        verify(taskOwner, times(nVoid_1)).VOID_1_action();
        actual = void_1.getNReps();
        assertEquals(0, actual);
        assertFalse(void_1.isActive());

        nVoid_3 += 3;
        verify(taskOwner, times(nVoid_3)).VOID_3_NREPS_1_STORETIME_action();
        expected = void_3_nReps_1_storeTime.getInterval();
        assertEquals(expected, runnerVoid.getLoopInterval());

        nAdjustStart += 4;
        verify(engineVoid, times(nAdjustStart)).startLoop(eq(null), anyLong());
    }


    @Test
    public void j09_runAllTasks__ifTaskHasStoreTime__nextTimeRun_isSavedInStorage() {
        doNothing().when(engineVoid).startLoop(any(), anyLong());

        FakeTaskRunnerVoid runnerVoidSpy = spy(runnerVoid);
        ArgumentCaptor<Long> acLong = ArgumentCaptor.forClass(Long.class);
        long taskTime;
        String taskStorageId;

        LoopTask task = void_3_nReps_1_storeTime;
        task.setNReps(null);
        taskStorageId = runnerVoid.makeStorageId_timeNext(task.id);
        taskTime = fStorage.readLong(taskStorageId);
        assertEquals(-1, taskTime);  // StorageBase returns default -1 if long has not been saved yet

        runnerVoidSpy.runAllTasks(null);

        verify(taskOwner, times(1)).VOID_3_NREPS_1_STORETIME_action();
//        verify(taskOwnerWithSuccess, times(1)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
        verify(runnerVoidSpy, times(1)).adjustEngineSpeedIfShould(eq(false), eq(null), acLong.capture());

        taskTime = fStorage.readLong(taskStorageId);
        assertTrue(taskTime > 0);

        final long expected = acLong.getValue() + task.getInterval();
        assertEquals(expected, taskTime);
    }


    @Test
    public void j10_runAllTasks__runsTasks_inOrderOfAddingTasks() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        doNothing().when(engineVoid).restartLoop(eq(null), anyLong());
        void_3_nReps_1_storeTime.setNReps(null);
        void_4_nReps_3_storeTime_runSetter.setNReps(null);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_storeTime_runSetter.id, false);

        // go 1
        System.out.println("\n\n==== go 1 ============\n");
        // ...........................................................
        TestUtils.prepTask(fConfig, true, null, 0, void_1);
        TestUtils.prepTask(fConfig, true, null, 0, void_3_nReps_1_storeTime);
        TestUtils.prepTask(fConfig, true, null, 0, void_4_nReps_3_storeTime_runSetter);

        FakeTaskOwner.getTasksList().clear();

        runnerVoid.runAllTasks(null);
        assertFalse(engineVoid.isRunning());
        assertFalse(engineInput.isRunning());

        assertEquals(FakeTaskOwner.getTasksList().poll(), void_1.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_3_nReps_1_storeTime.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_4_nReps_3_storeTime_runSetter.id);
        assertTrue(FakeTaskOwner.getTasksList().isEmpty());


        // go 2
        System.out.println("\n\n==== go 2 ============\n");
        // ...........................................................

        runnerVoid.getTasks().clear();
        runnerVoid.addVoid_4(true, null, 0);
        runnerVoid.addVoid_3(true, null, 0);
        runnerVoid.addVoid_1(true, null, 0);
        runnerVoid.addVoid_3(true, null, 0);
        runnerVoid.addVoid_4(true, null, 0);

        runnerVoid.runAllTasks(null);
        assertFalse(engineVoid.isRunning());
        assertFalse(engineInput.isRunning());

        FakeTaskOwner.printTaskList();

        assertEquals(FakeTaskOwner.getTasksList().poll(), void_4_nReps_3_storeTime_runSetter.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_3_nReps_1_storeTime.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_1.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_3_nReps_1_storeTime.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_4_nReps_3_storeTime_runSetter.id);
        assertTrue(FakeTaskOwner.getTasksList().isEmpty());
    }


    @Test
    public void j12_for_impreciseTimer__with_taskDue_10MsAfterNow__runsTheTask() {
        long mockTime = 1000L;
        doReturn(mockTime).when(utilsTime).nowMillis();
        assertEquals(mockTime, utilsTime.nowMillis());

        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        doReturn(true).when(engineVoid).isRunning();

        // 1. task.getTimeNextRun() is MORE than Config.INTERVAL_MARGIN later than now()
        // ...........................................................
        System.out.println("\n\n\t==== task not due (should NOT run) =====\n");
        void_1.setTimeNextRun(mockTime + fConfig.INTERVAL_MARGIN + 1);
        assertTrue(mockTime < void_1.getTimeNextRun());
        runnerVoid.runAllTasks(null);
        verify(taskOwner, never()).VOID_1_action();


        // 2. task.getTimeNextRun() is more than now() - but LESS than Config.INTERVAL_MARGIN later
        // ...........................................................
        System.out.println("\n\n\t==== task not due, but by less than margin (should run) =====\n");
        void_1.setTimeNextRun(mockTime + fConfig.INTERVAL_MARGIN - 1);
        assertTrue(mockTime < void_1.getTimeNextRun());
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(1)).VOID_1_action();


        // 3. task.getTimeNextRun() just now
        // ...........................................................
        System.out.println("\n\n\t==== task due exactly now (should run) =====\n");
        void_1.setTimeNextRun(mockTime);
        assertEquals(mockTime, void_1.getTimeNextRun());
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(2)).VOID_1_action();


        // 3. task.getTimeNextRun() already passed
        // ...........................................................
        System.out.println("\n\n\t==== task timeNextRun has passed some time ago (should run) =====\n");
        void_1.setTimeNextRun(mockTime - 1);
        assertTrue(mockTime > void_1.getTimeNextRun());
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(3)).VOID_1_action();
    }
}