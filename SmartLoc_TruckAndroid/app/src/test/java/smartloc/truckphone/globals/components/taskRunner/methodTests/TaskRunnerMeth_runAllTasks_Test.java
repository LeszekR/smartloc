package smartloc.truckphone.globals.components.taskRunner.methodTests;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;

import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskOwner;
import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskRunnerVoid;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBase_TaskRunner;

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
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_timeNextRun;
import static smartloc.truckphone.utilsForUnitTests.unitTestTools.UnitTestUtils.prepTask;
import static smartloc.truckphone.utilsForUnitTests.unitTestTools.UnitTestUtils.printCaseSeparator;


public class TaskRunnerMeth_runAllTasks_Test extends UnitTestBase_TaskRunner {

    @Captor private ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);


    // RUNALLTASKS()
    // ==============================================================================================
    @Test
    public void j04_runAllTasks__whenVoid__runsAllTasks() {
        doNothing().when(engineVoid).startLoop(any(), anyLong());
        void_1_unlimit.setActive(true);
        void_3_nReps_1.setActive(true);
        void_4_nReps_3_runSetter.setActive(true);
        void_4_nReps_3_runSetter.setNReps(100);

        // Necessary for the fakeTaskOwnerWithSuccess not to throw when asked if void_4 should stop
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_runSetter.id, false);

        runnerVoid.runAllTasks();

        verify(taskOwnerWithSuccess, times(1)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(taskOwner, times(1)).VOID_3_NREPS_1_action();
        verify(taskOwner, times(1)).VOID_1_UNLIMIT_action();
    }


    @Test
    public void j05_runAllTasks__whenNotVoid__runsAllTasks_withReceivedInputValue() {
        doNothing().when(engineVoid).startLoop(any(ProblemArr.class), anyLong());
        input_2_nReps_2.setActive(true);
        input_1_unlimit_runSetter.setActive(true);
        input_2_unlimit.setActive(true);
        input_1_nReps_9_runSetter.setActive(true);
        taskOwnerWithSuccess.getSuccessMap().put(input_1_nReps_9_runSetter.id, false);

        Integer input = 85;
        runnerInput.runAllTasks(input);

        verify(taskOwnerWithSuccess, times(1)).INPUT_1_NREPS_9_RUNSETTER_action(captor.capture());
        assertEquals(input, captor.getValue());
        verify(taskOwner, times(1)).INPUT_2_UNLIMIT_action(captor.capture());
        assertEquals(input, captor.getValue());
        verify(taskOwnerWithSuccess, times(1)).INPUT_1_UNLIMIT_RUNSETTER_action(captor.capture());
        assertEquals(input, captor.getValue());
        verify(taskOwner, times(1)).INPUT_2_NREPS_2_action(captor.capture());
        assertEquals(input, captor.getValue());
    }


    @Test
    public void j06_runAllTasks__runsOnlyTasks_thatQualifyForRunning_andSkipsAllTheRest() {
        doNothing().when(engineVoid).startLoop(any(), anyLong());
        taskOwnerWithSuccess.getSuccessMap().put(input_1_nReps_9_runSetter.id, false);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_runSetter.id, false);


        // should skip tasks that are not active
        // ....................................................................

        // go 1
        printCaseSeparator(1);
        prepTask(fConfig, false, 0, void_1_unlimit);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);
        prepTask(fConfig, false, 100, 0, void_4_nReps_3_runSetter);
        nVoid1 += 0;
        nVoid3 += 1;
        nVoid4 += 0;
        runnerVoid.runAllTasks();
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();

        // go 2
        printCaseSeparator(2);
        prepTask(fConfig, true, 0, void_1_unlimit);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);
        prepTask(fConfig, false, 100, 0, void_4_nReps_3_runSetter);
        nVoid1 += 1;
        nVoid3 += 1;
        nVoid4 += 0;
        runnerVoid.runAllTasks();
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();


        // should skip tasks whose timeNextRun is not due yet - which means
        // - the task.timeNextRun is greater than timeNow + loopInterval + Config.INTERVAL_MARGIN
        // - i.e the task.timeNextRun does NOT fall into next loopInterval, but is scheduled later
        // ....................................................................
        // go 1
        printCaseSeparator(3);
        void_4_permanent = runnerVoid.addVoid_4_permanent();

        long loopInterval = interval1;
        long timeNow = System.currentTimeMillis();
//        long timeNow = SystemClock.elapsedRealtime();
        long timeExpired = timeNow - 1;
        long timeWithinNextLoop = timeNow + loopInterval - loopInterval / 3;
        long timeDueJust = timeNow + loopInterval + fConfig.INTERVAL_MARGIN;
        long timeNotDue = timeNow + loopInterval + fConfig.INTERVAL_MARGIN * 3;

        runnerVoid.setLoopInterval(loopInterval);
        prepTask(fConfig, true, timeNow, void_1_unlimit);
        prepTask(fConfig, true, 2, timeWithinNextLoop, void_1_nReps_2);
        prepTask(fConfig, true, 2, timeExpired, void_3_nReps_1);
        prepTask(fConfig, true, 2, timeNotDue, void_4_nReps_3_runSetter);
        void_4_permanent.setTimeNextRun(timeDueJust);
        // ........................
        runnerVoid.runAllTasks();
        // ........................
        nVoid1 += 1;
        nVoid2 += 1;
        nVoid3 += 1;
        nVoid4 += 0;
        verify(taskOwner, times(nVoid1)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(nVoid2)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        verify(taskOwnerWithSuccess, times(nVoid4)).VOID_4_NREPS_3_RUNSETTER_action();
        verify(taskOwner, times(1)).VOID_4_PERMANENT_action();


        // should skip tasks that have nReps!=null and nReps==0
        // ....................................................................
        // Do NOT ASSERT THIS - nReps=0 should set active=false, it is tested elsewhere
    }


    @Test
    public void j07_runAllTasks__runsTasksAtDifferent_individuallySet_intervals() {
        prepTask(fConfig, true, 0, void_1_unlimit);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);
        prepTask(fConfig, true, 100, 0, void_4_nReps_3_runSetter);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_runSetter.id, true);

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
                        + timeNewTimerTask + interval1 + timeRunTasks
                        // (=> void_1 runs)
                        + interval1 + timeRunTasks
                        // (=> void_1 runs, void_3 runs because restart delayed engine rythm and now it falls between timer calls)
                        + interval1 + timeRunTasks
                        // (=> void_1 runs)
                        + interval1 + timeRunTasks
                        // (=> void_1 runs)
                        + interval1 + timeRunTasks
                        // (=> void_1 runs, void_3 runs)
                        + interval1 / 2
                // (test margin < void_1.getInterval() ...stop and verify here)
        );

        waitingThread_D = WaitingUtils.justStartWaiting(timeoutMs, interval1 / 10);
        runnerVoid.runAllTasks();
        WaitingUtils.joinWaitingThread(waitingThread_D);
        runnerVoid.stopTaskLoop();

        verify(taskOwner, times(6)).VOID_1_UNLIMIT_action();
        verify(taskOwner, times(3)).VOID_3_NREPS_1_action();
        verify(taskOwnerWithSuccess, times(2)).VOID_4_NREPS_3_RUNSETTER_action();
    }


    @Test
    public void j08_runAllTasks__whenTaskHasNReps_andGotDownToZeroReps__taskIsDisabled_andIntervalIsAdjusted() {

        printCaseSeparator(1);
        // prepare TaskRunner
        // - start and stop - interval only sets in enableTask or runAllTasks
        // - check its interval
        // FakeTaskRunnerVoid starts with tasks that should set the interval to void_1.getInterval()
        prepTask(fConfig, true, 0, void_1_unlimit);
        runnerVoid.startTaskLoop(null);
        runnerVoid.stopTaskLoop();
        void_1_unlimit.setActive(false);
        nStartLoop += 1;
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());
        assertEquals(fConfig.DELAY_INSTANT_RUN_ONCE, runnerVoid.getLoopInterval());


        // CASE 1.
        // When 2 tasks - longer and shorter - run, and the shorter finished its reps then
        // TaskRunner.loopInterval is adjusted to the remaining time of the longer tasks.getInterval()
        // (loopInterval = longer.getInterval() - shorter.getInterval())
        // ...........................................................
        printCaseSeparator(2);

        // prepare tasks
        // - short-interval + few-reps (this one will end - here TaskRunner should adjust interval)
        // - long-interval + more reps
        prepTask(fConfig, true, 2, 0, void_1_nReps_2);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);

        timeoutMs_D =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks + timeNewTimerTask
                /* 3 */ + (interval3 - (interval1 + timeRunTasks + timeNewTimerTask)) - interval1 / 2;

        // ...........................................................
        // engine_____  --S--c-----
        // interval: 1  --\--3-----
        // interval: 3  --\--------
        //              --1--2----3

        // run TaskRunner long enough for the few-reps task to do all its reps
        waitingThread_D = WaitingUtils.justStartWaiting(timeoutMs_D, waitInterval);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_D);
        runnerVoid.stopTaskLoop();

        // verify
        // - few-reps task should have only run so many times
        // - few-reps task should have nReps = 0 afterwards
        // - TaskRunner should have called adjustEngineSpeedIfShould() 3 times
        nVoid1 += 2;
        nVoid3 += 1;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();

        assertEquals(0, void_1_nReps_2.getNReps().longValue());
        assertFalse(void_1_nReps_2.isActive());

        nStartLoop += 3;
        verify(engineVoid, times(nStartLoop)).startLoop(any(), anyLong());


        // CASE 2
        // When 2 tasks - longer and shorter - run, and the shorter finished its reps then, and
        // enough time passed for the longer to run again, then TaskRunner.loopInterval
        // is adjusted to the longer tasks.getInterval().
        // (loopInterval = longer.getInterval())
        // ...........................................................
        printCaseSeparator(3);

        // prepare tasks
        // - short-interval + few-reps (this one will end - here TaskRunner should adjust interval)
        // - long-interval + more reps
        prepTask(fConfig, true, 2, 0, void_1_nReps_2);
        prepTask(fConfig, true, 100, 0, void_3_nReps_1);

        timeoutMs_D =
                /* 1 */ timeNewTimerTask + delayInstant + timeRunTasks + timeNewTimerTask
                /* 2 */ + interval1 + timeRunTasks + timeNewTimerTask
                /* 3 */ + (interval3 - (interval1 + timeRunTasks + timeNewTimerTask)) + timeRunTasks + timeNewTimerTask
                /* test */ + interval1 / 2;

        // ...........................................................
        // engine_____  --S--c-----i--
        // interval: 1  --\--3--------
        // interval: 3  --\--------\--
        //              --1--2-----3--

        // run TaskRunner long enough for the few-reps task to do all its reps
        waitingThread_D = WaitingUtils.justStartWaiting(timeoutMs_D, waitInterval);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread_D);
        runnerVoid.stopTaskLoop();

        // verify
        // - few-reps task should have only run so many times
        // - few-reps task should have nReps = 0 afterwards
        // - few-reps task should be deactivated afterwards
        // - TaskRunner should have adjusted interval
        // - adjustEngineSpeedIfShould called 4 times
        nVoid1 += 2;
        verify(taskOwner, times(nVoid1)).VOID_1_NREPS_2_action();
        assertEquals(0, void_1_nReps_2.getNReps().longValue());
        assertFalse(void_1_nReps_2.isActive());

        nVoid3 += 2;
        verify(taskOwner, times(nVoid3)).VOID_3_NREPS_1_action();
        assertEquals(void_3_nReps_1.getInterval(), runnerVoid.getLoopInterval());

        nStartLoop += 4;
        verify(engineVoid, times(nStartLoop)).startLoop(eq(null), anyLong());
    }


    @Test
    public void j09_runAllTasks__nextTimeRun_isSavedInStorage() {
        doNothing().when(engineVoid).startLoop(any(), anyLong());

        String taskStorageId = makeStorageId_timeNextRun(void_3_nReps_1.id);
        long taskTime = fStorage.readTimeNextRun(taskStorageId);
        assertEquals(0, taskTime);  // TaskRunner on its creation sets all timeNextRuns to 0

        FakeTaskRunnerVoid runnerVoidSpy = spy(runnerVoid);
        ArgumentCaptor<Long> acLong = ArgumentCaptor.forClass(Long.class);

        prepTask(fConfig, true, 100, 0, void_3_nReps_1);
        // ..........................
        runnerVoidSpy.runAllTasks();
        // ..........................
        verify(taskOwner, times(1)).VOID_3_NREPS_1_action();
        verify(runnerVoidSpy, times(1)).adjustEngineSpeedIfShould(eq(false), eq(null), acLong.capture());

        taskTime = fStorage.readTimeNextRun(taskStorageId);
        assertTrue(taskTime > 0);

        final long expected = acLong.getValue() + void_3_nReps_1.getInterval();
        assertEquals(expected, taskTime);
    }


    @Test
    public void j10_runAllTasks__runsTasks_inOrderOfAddingTasks() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        doNothing().when(engineVoid).restartLoop(eq(null), anyLong());
        void_3_nReps_1.setNReps(100);
        void_4_nReps_3_runSetter.setNReps(100);
        taskOwnerWithSuccess.getSuccessMap().put(void_4_nReps_3_runSetter.id, false);

        // go 1
        System.out.println("\n\n==== go 1 ============\n");
        // ...........................................................
        prepTask(fConfig, true, 0, void_1_unlimit);
        prepTask(fConfig, true, 1000, 0, void_3_nReps_1);
        prepTask(fConfig, true, 100, 0, void_4_nReps_3_runSetter);

        FakeTaskOwner.getTasksList().clear();

        runnerVoid.runAllTasks();
        assertFalse(engineVoid.isRunning());

        assertEquals(FakeTaskOwner.getTasksList().poll(), void_1_unlimit.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_3_nReps_1.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_4_nReps_3_runSetter.id);
        assertTrue(FakeTaskOwner.getTasksList().isEmpty());


        // go 2
        System.out.println("\n\n==== go 2 ============\n");
        // ...........................................................

        runnerVoid.getTasks().clear();
        runnerVoid.addVoid_4_nReps_3_runSetter(true, taskOwnerWithSuccess.getClass()).setTimeNextRun(0);
        runnerVoid.addVoid_3_nReps_1(true).setTimeNextRun(0);
        runnerVoid.addVoid_1_unlimit(true).setTimeNextRun(0);
        runnerVoid.addVoid_3_nReps_1(true).setTimeNextRun(0);
        runnerVoid.addVoid_4_nReps_3_runSetter(true, taskOwnerWithSuccess.getClass()).setTimeNextRun(0);

        runnerVoid.runAllTasks();
        assertFalse(engineVoid.isRunning());

        FakeTaskOwner.printTaskList();

        assertEquals(FakeTaskOwner.getTasksList().poll(), void_4_nReps_3_runSetter.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_3_nReps_1.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_1_unlimit.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_3_nReps_1.id);
        assertEquals(FakeTaskOwner.getTasksList().poll(), void_4_nReps_3_runSetter.id);
        assertTrue(FakeTaskOwner.getTasksList().isEmpty());
    }


    @Test
    public void j12_for_impreciseTimer__with_taskDue_10MsAfterNow__runsTheTask() {
        long mockTime = 1000L;
        doReturn(mockTime).when(utilsTime).nowMillis();
        assertEquals(mockTime, utilsTime.nowMillis());

        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        doReturn(true).when(engineVoid).isRunning();
        void_1_unlimit.setActive(true);

        // 1. task.getTimeNextRun() is MORE than Config.INTERVAL_MARGIN later than now()
        // ...........................................................
        System.out.println("\n\n\t==== task not due (should NOT run) =====\n");
        void_1_unlimit.setTimeNextRun(mockTime + fConfig.INTERVAL_MARGIN + 1);
        assertTrue(mockTime < void_1_unlimit.getTimeNextRun());
        runnerVoid.runAllTasks();
        verify(taskOwner, never()).VOID_1_UNLIMIT_action();


        // 2. task.getTimeNextRun() is more than now() - but LESS than Config.INTERVAL_MARGIN later
        // ...........................................................
        System.out.println("\n\n\t==== task not due, but by less than margin (should run) =====\n");
        void_1_unlimit.setTimeNextRun(mockTime + fConfig.INTERVAL_MARGIN - 1);
        assertTrue(mockTime < void_1_unlimit.getTimeNextRun());
        runnerVoid.runAllTasks();
        verify(taskOwner, times(1)).VOID_1_UNLIMIT_action();


        // 3. task.getTimeNextRun() just now
        // ...........................................................
        System.out.println("\n\n\t==== task due exactly now (should run) =====\n");
        void_1_unlimit.setTimeNextRun(mockTime);
        assertEquals(mockTime, void_1_unlimit.getTimeNextRun());
        runnerVoid.runAllTasks();
        verify(taskOwner, times(2)).VOID_1_UNLIMIT_action();


        // 3. task.getTimeNextRun() already passed
        // ...........................................................
        System.out.println("\n\n\t==== task timeNextRun has passed some time ago (should run) =====\n");
        void_1_unlimit.setTimeNextRun(mockTime - 1);
        assertTrue(mockTime > void_1_unlimit.getTimeNextRun());
        runnerVoid.runAllTasks();
        verify(taskOwner, times(3)).VOID_1_UNLIMIT_action();
    }
}