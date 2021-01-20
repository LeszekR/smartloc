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
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.components.taskRunner.LoopTask;
import smartloc.globals.components.taskRunner.testImplementation.EFakeTask;
import smartloc.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwner;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwnerWithSuccess;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineInput;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineVoid;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerInput;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerVoid;
import smartloc.globals.utils.UtilsTime;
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


@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_runAllTasks_Test {

    private final String TAG = getClass().getSimpleName();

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

    @Spy private UtilsTime utilsTime;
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
        utilsTime = spy(new UtilsTime());

        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, utilsTime, engineVoid, taskOwner, taskOwnerWithSuccess);
        void_1 = runnerVoid.getOneTask(EFakeTask.VOID_1);
        void_3_nReps_1_storeTime = runnerVoid.getOneTask(EFakeTask.VOID_3_NREPS_1_STORETIME);
        void_4_nReps_3_storeTime_runSetter = runnerVoid.getOneTask(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER);

        runnerInput = new FakeTaskRunnerInput(fConfig, fStorage, utilsTime, engineInput, taskOwner, taskOwnerWithSuccess);
        input_1_nReps_2 = runnerInput.getOneTask(EFakeTask.INPUT_1_NREPS_2);
        input_1_runSetter = runnerInput.getOneTask(EFakeTask.INPUT_1_RUNSETTER);
        input_2 = runnerInput.getOneTask(EFakeTask.INPUT_2);
        input_3_storeTime_runSetter = runnerInput.getOneTask(EFakeTask.INPUT_3_STORETIME_RUNSETTER);

        // Necessary for the fakeTaskOwnerWithSuccess not to throw when asked if void_4 should stop
        taskOwnerWithSuccess.getShouldRunMap().put(void_4_nReps_3_storeTime_runSetter.id, true);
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
        doNothing().when(engineVoid).startLoop(any(), anyLong());
        void_1.active = true;
        void_3_nReps_1_storeTime.active = true;
        void_4_nReps_3_storeTime_runSetter.active = true;

        // Necessary for the fakeTaskOwnerWithSuccess not to throw when asked if void_4 should stop
        taskOwnerWithSuccess.getShouldRunMap().put(void_4_nReps_3_storeTime_runSetter.id, false);

        runnerVoid.runAllTasks(null);

        verify(taskOwnerWithSuccess, times(1)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
        verify(taskOwner, times(1)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwner, times(1)).VOID_1_action();
    }


    @Test
    public void j05_runAllTasks__whenNotVoid__runsAllTasks_withReceivedInputValue() {
        doNothing().when(engineVoid).startLoop(any(ProblemArr.class), anyLong());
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
        doNothing().when(engineVoid).startLoop(any(ProblemArr.class), anyLong());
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
        void_1.nReps = null;
        void_3_nReps_1_storeTime.nReps = null;
        void_4_nReps_3_storeTime_runSetter.nReps = null;

        void_1.timeNextRun = 0;
        void_3_nReps_1_storeTime.timeNextRun = 0;
        void_4_nReps_3_storeTime_runSetter.timeNextRun = 0;

        long interval = FakeConfig.UNIT_2;
        void_1.interval = interval;
        void_3_nReps_1_storeTime.interval = interval * 3;
        void_4_nReps_3_storeTime_runSetter.interval = interval * 1000;

        // TIME CALCULATION
        int intervalMs = 10;
        int timeoutMs = (int) (
                // (TaskRunner calls adjustEngineSpeedIfShould(true, ...) - this is how startLoop() works)
                // (at start interval = DELAY_INSTANT_RUN_INTERVAL)
                // (create TimerTask  = 10)
                10 + fConfig.DELAY_INSTANT_RUN_ONCE
                        // (=> 1:all tasks run)
                        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - setting loopInterval to void_1)
                        // (create TimerTask  = 10)
                        + 10 + void_1.interval
                        // (=> 2:void_1 runs)
                        // (TaskRunner DOES NOT call adjustEngineSpeedIfShould(false, ...) - loopInterval remains = void_1.interval)
                        + void_1.interval
                        // (=> 3:void_1 runs)
                        + void_1.interval
                        // (=> 4:void_1 runs, 2:void_3 runs)
                        + void_1.interval
                        // (=> 5:void_1 runs)
                        // (test margin < void_1.interval ...stop and verify here)
                        + void_1.interval / 2);

        WaitingThread waitingThread = WaitingUtils.justStartWaiting(timeoutMs, intervalMs);
        runnerVoid.runAllTasks(null);
        WaitingUtils.joinWaitingThread(waitingThread);
        runnerVoid.stopTaskLoop();

        // TODO TU PRZERWAŁEM - test RED

        verify(taskOwner, times(5)).VOID_1_action();
        verify(taskOwner, times(2)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(1)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
    }


    @Test
    public void j08_runAllTasks__whenTaskHasNReps_andGotDownToZeroReps__taskIsDisabled_andIntervalIsAdjusted() {
        int nVoid_1 = 0, nVoid_3 = 0, nAdjustStart = 0;
        long expected, actual;
        int timeoutMs;
        WaitingThread waitingThread;

        int void1Interval = (int) void_1.interval;
        int void3Interval = (int) void_3_nReps_1_storeTime.interval;
        void_4_nReps_3_storeTime_runSetter.active = false;
        taskOwnerWithSuccess.getShouldRunMap().put(void_4_nReps_3_storeTime_runSetter.id, false);


        System.out.println("\n\t== case 1 ==============================\n");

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
        verify(engineVoid, times(nAdjustStart)).startLoop(eq(null), anyLong());
        assertEquals(fConfig.DELAY_INSTANT_RUN_ONCE, runnerVoid.getLoopInterval());

        // prepare tasks
        // - short-interval + few-reps (this one will end - here TaskRunner should adjust interval)
        // - long-interval + more reps
        void_1.nReps = 2;
        void_3_nReps_1_storeTime.nReps = 100;
        System.out.println("\n\t================\n");

        // TIME CALCULATION:
        // (TaskRunner calls adjustEngineSpeedIfShould(true, ...) - this is how startLoop() works)
        // (at start interval = DELAY_INSTANT_RUN_INTERVAL)
        // + create TimerTask (10)
        // + DELAY_INSTANT_RUN_INTERVAL
        // (both tasks run)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because now void_1 is shortest)
        // + create TimerTask (10)
        // + void_1.interval
        // (only void_1 runs, void_3 waits for its timeNextRun)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because void_1 just used-up its last nReps)
        // (new interval = void_3.interval - void_1.interval)
        // + margin < newInterval (...stop and verify here)
        timeoutMs = (int) (10 + fConfig.DELAY_INSTANT_RUN_ONCE +
                10 + void_1.interval +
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

        actual = void_1.nReps;
        assertEquals(0, actual);
        assertFalse(void_1.active);

        nAdjustStart += 3;
        verify(engineVoid, times(nAdjustStart)).startLoop(any(), anyLong());
//        verify(engineVoid, times(nAdjustStart)).startLoop(eq(null), anyLong());


        System.out.println("\n\n\t== case 2 ==============================\n");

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
        TestUtils.prepTask(true, null, 0, void_1.interval, void_1);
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
        // + void_1.interval
        // (==> only void_1 runs, void_3 waits for its timeNextRun)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because void_1 just used-up its last nReps)
        // + create TimerTask (10)
        // + void_3.interval - void_1.interval
        // (==> only void_3 runs, void_1 doesn't since its nReps = 0 now)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - to its shortest active LoopTask - void_3)
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + void_3.interval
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
        void_1.nReps = 2;
        void_3_nReps_1_storeTime.nReps = 100;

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
        actual = void_1.nReps;
        assertEquals(0, actual);
        assertFalse(void_1.active);

        nVoid_3 += 3;
        verify(taskOwner, times(nVoid_3)).VOID_3_NREPS_1_STORETIME_action();
        expected = void_3_nReps_1_storeTime.interval;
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
        task.nReps = null;
        taskStorageId = FakeTaskRunnerVoid.getTaskStorageId(task.id);
        taskTime = fStorage.readLong(taskStorageId);
        assertEquals(-1, taskTime);  // StorageBase returns default -1 if long has not been saved yet

        runnerVoidSpy.runAllTasks(null);

        verify(taskOwner, times(1)).VOID_3_NREPS_1_STORETIME_action();
//        verify(taskOwnerWithSuccess, times(1)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
        verify(runnerVoidSpy, times(1)).adjustEngineSpeedIfShould(eq(false), eq(null), acLong.capture());

        taskTime = fStorage.readLong(taskStorageId);
        assertTrue(taskTime > 0);

        final long expected = acLong.getValue() + task.interval;
        assertEquals(expected, taskTime);
    }


    @Test
    public void j10_runAllTasks__runsTasks_inOrderOfAddingTasks() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        doNothing().when(engineVoid).restartLoop(eq(null), anyLong());
        void_3_nReps_1_storeTime.nReps = null;
        void_4_nReps_3_storeTime_runSetter.nReps = null;

        // go 1
        System.out.println("\n\n==== go 1 ============\n");
        // ...........................................................
        FakeTaskOwner.getTasksList().clear();
        runnerVoid.runAllTasks(null);
        assertEquals(void_1.id, FakeTaskOwner.getTasksList().poll());
        assertEquals(void_3_nReps_1_storeTime.id, FakeTaskOwner.getTasksList().poll());
        assertEquals(void_4_nReps_3_storeTime_runSetter.id, FakeTaskOwner.getTasksList().poll());
        assert FakeTaskOwner.getTasksList().isEmpty();

        // go 2
        System.out.println("\n\n==== go 2 ============\n");
        // ...........................................................
        runnerVoid.getTasks().clear();
        runnerVoid.addVoid_4(null);
        runnerVoid.addVoid_3(null);
        runnerVoid.addVoid_1(null);
        runnerVoid.addVoid_3(null);
        runnerVoid.addVoid_4(null);

        runnerVoid.runAllTasks(null);

        assertEquals(void_4_nReps_3_storeTime_runSetter.id, FakeTaskOwner.getTasksList().poll());
        assertEquals(void_3_nReps_1_storeTime.id, FakeTaskOwner.getTasksList().poll());
        assertEquals(void_1.id, FakeTaskOwner.getTasksList().poll());
        assertEquals(void_3_nReps_1_storeTime.id, FakeTaskOwner.getTasksList().poll());
        assertEquals(void_4_nReps_3_storeTime_runSetter.id, FakeTaskOwner.getTasksList().poll());
    }


    @Test
    public void j12_for_impreciseTimer__with_taskDue_10MsAfterNow__runsTheTask() {
        long mockTime = 1000L;
        doReturn(mockTime).when(utilsTime).nowMillis();
        assertEquals(mockTime, utilsTime.nowMillis());

        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        doReturn(true).when(engineVoid).isRunning();

        // 1. task.timeNextRun is MORE than Config.INTERVAL_MARGIN later than now()
        // ...........................................................
        System.out.println("\n\n\t==== task not due (should NOT run) =====\n");
        void_1.timeNextRun = mockTime + fConfig.INTERVAL_MARGIN + 1;
        assertTrue(mockTime < void_1.timeNextRun);
        runnerVoid.runAllTasks(null);
        verify(taskOwner, never()).VOID_1_action();


        // 2. task.timeNextRun is more than now() - but LESS than Config.INTERVAL_MARGIN later 
        // ...........................................................
        System.out.println("\n\n\t==== task not due, but by less than margin (should run) =====\n");
        void_1.timeNextRun = mockTime + fConfig.INTERVAL_MARGIN - 1;
        assertTrue(mockTime < void_1.timeNextRun);
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(1)).VOID_1_action();


        // 3. task.timeNextRun just now
        // ...........................................................
        System.out.println("\n\n\t==== task due exactly now (should run) =====\n");
        void_1.timeNextRun = mockTime;
        assertEquals(mockTime, void_1.timeNextRun);
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(2)).VOID_1_action();


        // 3. task.timeNextRun already passed 
        // ...........................................................
        System.out.println("\n\n\t==== task timeNextRun has passed some time ago (should run) =====\n");
        void_1.timeNextRun = mockTime - 1;
        assertTrue(mockTime > void_1.timeNextRun);
        runnerVoid.runAllTasks(null);
        verify(taskOwner, times(3)).VOID_1_action();
    }
}