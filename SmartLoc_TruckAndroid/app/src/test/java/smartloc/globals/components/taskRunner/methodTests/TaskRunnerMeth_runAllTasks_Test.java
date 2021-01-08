package smartloc.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import org.robolectric.RobolectricTestRunner;

import androidx.test.core.app.ApplicationProvider;
import smartloc.exceptions.MException;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.components.taskRunner.LoopTask;
import smartloc.globals.components.taskRunner.testImplementation.EFakeTask;
import smartloc.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwner;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwnerWithSuccess;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineInput;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineVoid;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerInput;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerVoid;
import smartloc.globals.components.test_helpers.waiting_counters.WaitingThread;
import smartloc.globals.components.test_helpers.waiting_counters.WaitingUtils;
import smartloc.unitTestTools.EUnitTestException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_runAllTasks_Test {

    private FakeConfig fConfig;
    private StorageBase fStorage;

    private FakeTaskRunnerVoid runnerVoid;
    private LoopTask void_1;
    private LoopTask void_3_nReps_1_storeTime;
    private LoopTask void_4_nReps_3_storeTime_runSetter;

    private FakeTaskRunnerInput runnerInput;
    LoopTask input_1_nReps_2;
    LoopTask input_1_runSetter;
    LoopTask input_2;
    LoopTask input_3_storeTime_runSetter;

    @Spy private FakeTaskRunnerEngineVoid engineVoid;
    @Spy private FakeTaskRunnerEngineInput engineInput;
    @Spy private FakeTaskOwner taskOwner;
    @Spy private FakeTaskOwnerWithSuccess taskOwnerWithSuccess;
    @Captor private ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

    @Rule public MockitoRule mockitoRule = MockitoJUnit.rule();


    // =============================================================================================
    @Before
    public void setUp() throws Exception {
        fConfig = new FakeConfig();
        fStorage = new StorageBase(ApplicationProvider.getApplicationContext(), "TEST_STORAGE");

//        engineVoid = spy(new FakeTaskRunnerEngineVoid());
//        engineInput = spy(new FakeTaskRunnerEngineInput());
//        taskOwner = spy(new FakeTaskOwner());
//        taskOwnerWithSuccess = spy(new FakeTaskOwnerWithSuccess());

        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, engineVoid, taskOwner, taskOwnerWithSuccess);
        void_1 = runnerVoid.getOneTask(EFakeTask.VOID_1);
        void_3_nReps_1_storeTime = runnerVoid.getOneTask(EFakeTask.VOID_3_NREPS_1_STORETIME);
        void_4_nReps_3_storeTime_runSetter = runnerVoid.getOneTask(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER);

        runnerInput = new FakeTaskRunnerInput(fConfig, fStorage, engineInput, taskOwner, taskOwnerWithSuccess);
        input_1_nReps_2 = runnerInput.getOneTask(EFakeTask.INPUT_1_NREPS_2);
        input_1_runSetter = runnerInput.getOneTask(EFakeTask.INPUT_1_RUNSETTER);
        input_2 = runnerInput.getOneTask(EFakeTask.INPUT_2);
        input_3_storeTime_runSetter = runnerInput.getOneTask(EFakeTask.INPUT_3_STORETIME_RUNSETTER);
    }


    @After
    public void tearDown() throws Exception {
        fStorage = null;
        runnerVoid = null;
        runnerInput = null;
    }


    // RUNALLTASKS()
    // =============================================================================================
    @Test
    public void j04_runAllTasks__whenVoid__runsAllTasks() {
        void_1.active = true;
        void_3_nReps_1_storeTime.active = true;
        void_4_nReps_3_storeTime_runSetter.active = true;

        runnerVoid.runAllTasks(null);

        verify(taskOwnerWithSuccess, times(1)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
        verify(taskOwner, times(1)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwner, times(1)).VOID_1_action();
    }


    @Test
    public void j05_runAllTasks__whenNotVoid__runsAllTasks_withReceivedInputValue() {
        input_1_nReps_2.active = true;
        input_1_runSetter.active = true;
        input_2.active = true;
        input_3_storeTime_runSetter.active = true;

        // This stops uncontrolled run of TaskRunner
        input_1_nReps_2.nReps = 1;
        input_1_runSetter.nReps = 1;
        input_2.nReps = 1;
        input_3_storeTime_runSetter.nReps = 1;

        Integer input = 85;
        runnerInput.runAllTasks(input);

        verify(taskOwnerWithSuccess, times(1)).INPUT_3_STORETIME_RUNSETTER_action(captor.capture());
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
        int count_1 = 0;
        int count_3 = 0;
        int count_4 = 0;

        void_1.nReps = null;
        void_3_nReps_1_storeTime.nReps = null;
        void_4_nReps_3_storeTime_runSetter.nReps = null;


        // should skip tasks that are not active
        // ....................................................................

        // go 1
        void_1.active = false;
        void_3_nReps_1_storeTime.active = true;
        void_4_nReps_3_storeTime_runSetter.active = false;

        void_1.timeNextRun = 0;
        void_3_nReps_1_storeTime.timeNextRun = 0;
        void_4_nReps_3_storeTime_runSetter.timeNextRun = 0;

        count_1 += 0;
        count_3 += 1;
        count_4 += 0;
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();

        // go 2
        void_1.active = true;
        void_3_nReps_1_storeTime.active = true;
        void_4_nReps_3_storeTime_runSetter.active = false;

        void_1.timeNextRun = 0;
        void_3_nReps_1_storeTime.timeNextRun = 0;
        void_4_nReps_3_storeTime_runSetter.timeNextRun = 0;

        count_1 += 1;
        count_3 += 1;
        count_4 += 0;
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();


        // should skip tasks that have nReps!=null and nReps==0
        // ....................................................................

        // go 1
        void_1.active = true;
        void_3_nReps_1_storeTime.active = true;
        void_4_nReps_3_storeTime_runSetter.active = true;

        void_1.timeNextRun = 0;
        void_3_nReps_1_storeTime.timeNextRun = 0;
        void_4_nReps_3_storeTime_runSetter.timeNextRun = 0;

        void_1.nReps = null;
        void_3_nReps_1_storeTime.nReps = 0;
        void_4_nReps_3_storeTime_runSetter.nReps = 1;

        count_1 += 1;
        count_3 += 0;
        count_4 += 1;

        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();

        // go 2
        void_1.timeNextRun = 0;
        void_3_nReps_1_storeTime.timeNextRun = 0;
        void_4_nReps_3_storeTime_runSetter.timeNextRun = 0;

        void_3_nReps_1_storeTime.nReps = 0;
        void_4_nReps_3_storeTime_runSetter.nReps = 0;

        count_1 += 1;
        count_3 += 0;
        count_4 += 0;

        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();


        // should skip tasks whose timeNextRun is not due yet
        // ....................................................................

        void_1.active = true;
        void_3_nReps_1_storeTime.active = true;
        void_4_nReps_3_storeTime_runSetter.active = true;

        void_3_nReps_1_storeTime.nReps = 2;
        void_4_nReps_3_storeTime_runSetter.nReps = 2;

        long timeDue = System.currentTimeMillis();
        long timeNotDue = timeDue + fConfig.INTERVAL_MARGIN * 10;
        long timeExpired = timeDue - fConfig.INTERVAL_MARGIN * 10;

        // go 1
        void_1.timeNextRun = timeDue;
        void_3_nReps_1_storeTime.timeNextRun = timeExpired;
        void_4_nReps_3_storeTime_runSetter.timeNextRun = timeNotDue;
        count_1 += 1;
        count_3 += 1;
        count_4 += 0;

        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();

        // go 2
        void_1.timeNextRun = timeNotDue;
        void_3_nReps_1_storeTime.timeNextRun = timeDue;
        void_4_nReps_3_storeTime_runSetter.timeNextRun = timeNotDue;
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
        int count_1 = 0;
        int count_3 = 0;
        int count_4 = 0;

        void_1.nReps = null;
        void_3_nReps_1_storeTime.nReps = null;
        void_4_nReps_3_storeTime_runSetter.nReps = null;


        // go 1
        void_1.timeNextRun = 0;
        void_3_nReps_1_storeTime.timeNextRun = 0;
        void_4_nReps_3_storeTime_runSetter.timeNextRun = 0;

        long interval = FakeConfig.UNIT_2;
        int timeoutMs = (int) (interval + 20) * 3;
        int intervalMs = 10;
        void_1.interval = interval;
        void_3_nReps_1_storeTime.interval = interval * 3;
        void_4_nReps_3_storeTime_runSetter.interval = interval * 1000;

        WaitingThread waitingThread = WaitingUtils.justStartWaiting(timeoutMs, intervalMs);
        runnerVoid.runAllTasks(null);
        WaitingUtils.joinWaitingThread(waitingThread);
        runnerVoid.stopTaskLoop();

        count_1 += 4;
        count_3 += 2;
        count_4 += 1;
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
    }


    @Test
    public void j08_runAllTasks__whenTaskHasNReps_andGotDownToZeroReps__taskIsDisabled_andIntervalIsAdjusted() {
        int nVoid_1 = 0, nVoid_3 = 0, nAdjustStart = 0, nAdjustStop = 0, nAdjustRunning = 0;
        long expected, actual;
        WaitingThread waitingThread;
        int timeoutMs;

        // 20 ms is roughly time of running tasks which delays each call to runAllTasks
        int interval = (int) void_1.interval;
        void_4_nReps_3_storeTime_runSetter.active = false;


        // CASE 1.
        // When 2 tasks - longer and shorter - run, and the shorter finished its reps then
        // TaskRunner.loopInterval is adjusted to the remaining time of the longer tasks.interval
        // (loopInterval = longer.interval - shorter.interval)
        // ...........................................................
        // prepare TaskRunner
        // - start and stop - interval only sets in enableTask or runAllTasks
        // - check its interval
        // FakeTaskRunnerVoid starts with tasks that should set the interval to void_1.interval
        runnerVoid.startTaskLoop(null);
        runnerVoid.stopTaskLoop();
        nAdjustStart += 1;
        nAdjustStop += 2;
        verify(engineVoid, times(nAdjustStart)).startLoop(eq(null), anyLong());
        verify(engineVoid, times(nAdjustStop)).stopLoop();
//        verify(runnerVoi, times(nAdjustStart)).adjustEngineSpeedIfShould(eq(true), any(), anyLong());
        assertEquals(fConfig.DELAY_INSTANT_RUN_ONCE, runnerVoid.getLoopInterval());
        System.out.println("\n\t================\n");

        // TODO TU PRZERWAŁEM


        // prepare tasks
        // - short-interval + few-reps (this one will end - here TaskRunner should adjust interval)
        // - long-interval + more reps
        void_1.nReps = 2;
        void_3_nReps_1_storeTime.nReps = 100;

        // TIME CALCULATION:
        // (TaskRunner calls adjustEngineSpeedIfShould(true, ...) - this is how startLoop() works)
        // (at start interval = DELAY_INSTANT_RUN_INTERVAL)
        // + delay (= interval)
        // + create TimerTask (10)
        // (both tasks run)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because now void_1 is shortest)
        // (interval = void_1.interval)
        // + void_1.interval
        // (only void_1 runs, void_3 waits for its timeNextRun)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because void_1 just used-up its last nReps)
        // (new interval = void_3.interval - void_1.interval)
        // + margin < newInterval (...stop and verify here)
        timeoutMs = (int) (fConfig.DELAY_INSTANT_RUN_ONCE + 10 + void_1.interval + (int) (interval / 2));

        // run TaskRunner long enough for the few-reps task to do all its reps
        waitingThread = WaitingUtils.justStartWaiting(timeoutMs, interval / 10);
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

        actual = void_1.nReps;
        assertEquals(0, actual);
        assertFalse(void_1.active);

//        nAdjustStart += 1;
//        nAdjustRunning += 1;
//        verify(runnerVoidSpy, times(nAdjustStart)).adjustEngineSpeedIfShould(Mockito.eq(true), Mockito.any(), Mockito.anyLong());
//        Mockito.verify(runnerVoidSpy, times(nAdjustRunning)).adjustEngineSpeedIfShould(Mockito.eq(false), Mockito.any(), Mockito.anyLong());
        nAdjustStart += 3;
        nAdjustStop += 4;
        verify(engineVoid, times(nAdjustStart)).startLoop(eq(null), anyLong());
        verify(engineVoid, times(nAdjustStop)).stopLoop();


        // CASE 2
        // When 2 tasks - longer and shorter - run, and the shorter finished its reps then, and
        // enough time passed for the longer to run again, then TaskRunner.loopInterval
        // is adjusted to the longer tasks.interval.
        // (loopInterval = longer.interval)
        // ...........................................................
        // prepare TaskRunner
        // - start and stop - interval only sets in enableTask or runAllTasks
        // - check its interval
        // FakeTaskRunnerVoid starts with tasks that should set the interval to void_1.interval
        runnerVoid.startTaskLoop(null);
        runnerVoid.stopTaskLoop();
        nAdjustStart += 1;
        nAdjustStop += 2;
        verify(engineVoid, times(nAdjustStart)).startLoop(eq(null), anyLong());
        verify(engineVoid, times(nAdjustStop)).stopLoop();
//        verify(runnerVoi, times(nAdjustStart)).adjustEngineSpeedIfShould(eq(true), any(), anyLong());
        assertEquals(fConfig.DELAY_INSTANT_RUN_ONCE, runnerVoid.getLoopInterval());
        System.out.println("\n\t================\n");

        // TIME CALCULATION:
        // (TaskRunner calls adjustEngineSpeedIfShould(true, ...) - this is how startLoop() works)
        // + delay (= interval)
        // + create TimerTask (10)
        // (==> both tasks run)
        // + void_1.interval
        // (==> only void_1 runs, void_3 waits for its timeNextRun)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because void_1 just used-up its last nReps)
        // (new interval = void_3.interval - void_1.interval)
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + newInterval
        // (==> only void_3 runs, void_1 doesn't since its nReps = 0 now)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - to its shortest active LoopTask - void_3)
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + void_3.interval
        // (==> void_3 runs, TaskRunner does not adjust - no need)
        // + margin < newInterval (...stop and verify here)
        int void3Inteval = (int) void_3_nReps_1_storeTime.interval;
        int newInterval = void3Inteval - interval;
        timeoutMs = interval + 10 + interval + 10 + newInterval + 10 + void3Inteval + (int) (newInterval * 0.5);

        System.out.println("\n\t================\n\t================\n");

        // prepare TaskRunner
        // - start and stop - interval only sets in enableTask or runAllTasks
        // - check its interval
        // FakeTaskRunnerVoid starts with tasks that should set the interval to vod_1.interval
        void_1.active = true;
        void_1.nReps = null;
        void_1.timeNextRun = 0;
        void_3_nReps_1_storeTime.timeNextRun = 0;
        assertEquals(fConfig.DELAY_INSTANT_RUN_ONCE, runnerVoid.getLoopInterval());
        nAdjustStart += 1;
        System.out.println("\n\t================\n");

        // prepare tasks
        // - short-interval + few-reps (this one will end - here TaskRunner should adjust interval)
        // - long-interval + more reps
        void_1.nReps = 2;
        void_3_nReps_1_storeTime.nReps = 100;

        // run TaskRunner long enough for the few-reps task to do all its reps
        waitingThread = WaitingUtils.justStartWaiting(timeoutMs, interval / 10);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread);
        runnerVoid.stopTaskLoop();

        // verify
        // - few-reps task should have only run so many times
        // - few-reps task should have nReps = 0 afterwards
        // - TaskRunner should have adjusted interval
        // - adjustEngineSpeedIfShould called 4 times
        nVoid_1 += 2;
        verify(taskOwner, times(nVoid_1)).VOID_1_action();
        actual = void_1.nReps;
        assertEquals(0, actual);
        assertFalse(void_1.active);

        nVoid_3 += 3;
        verify(taskOwner, times(nVoid_3)).VOID_3_NREPS_1_STORETIME_action();
        expected = void_3_nReps_1_storeTime.interval;
        assertEquals(expected, runnerVoid.getLoopInterval());

//        nAdjustStart += 1;
//        nAdjustRunning += 2;
//        verify(runnerVoid, times(nAdjustStart)).adjustEngineSpeedIfShould(eq(true), any(), any());
//        verify(runnerVoid, times(nAdjustRunning)).adjustEngineSpeedIfShould(eq(false), eq(null), anyLong());
        nAdjustStart += 4;
        nAdjustStop += 5;
        verify(engineVoid, times(nAdjustStart)).startLoop(eq(null), anyLong());
        verify(engineVoid, times(nAdjustStop)).stopLoop();
    }


    @Test
    public void j09_runAllTasks__ifTaskHasStoreTime__nextTimeRun_isSavedInStorage() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, "TEST-CLASS");
    }


    @Test
    public void j10_runAllTasks__runsTasks_inOrderOfAddingTasks() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, "TEST-CLASS");
    }


    @Test
    public void j12_for_impreciseTimer__with_taskDue_10MsAfterNow__runsTheTask() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, "TEST-CLASS");
    }
}