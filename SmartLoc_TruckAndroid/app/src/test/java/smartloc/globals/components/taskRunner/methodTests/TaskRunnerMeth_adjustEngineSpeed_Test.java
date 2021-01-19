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
import smartloc.info.infoForPhoneUser.controller.problems.Problems;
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
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_adjustEngineSpeed_Test {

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
    @Captor private ArgumentCaptor<Integer> acInteger;
    @Captor private ArgumentCaptor<ProblemArr> acProblemArr;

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


    /**
     * adjustEngineSpeed_ifShould()
     */
    // =============================================================================================
    @Test
    public void c10__setsIntervalToMinimalOf_onlyTasksWhoShouldRun_andIgnoresTheRest() {
        doNothing().when(engineVoid).startLoop(any(), anyLong());
        long exp;

        // takes to calculation all tasks which are active
        // ignores tasks which are not active
        exp = 2;
        TestUtils.prepTask(false, 5, 0, 1, void_1);
        TestUtils.prepTask(true, 5, 0, exp, void_3_nReps_1_storeTime);
        TestUtils.prepTask(true, 5, 0, 3, void_4_nReps_3_storeTime_runSetter);
        runnerVoid.adjustEngineSpeedIfShould(true, null, 100L);
        assertEquals(exp, runnerVoid.getLoopInterval());

        // takes to calculation tasks which have no nReps
        exp = 3;
        TestUtils.prepTask(false, 5, 0, 1, void_1);
        TestUtils.prepTask(true, null, 0, exp, void_3_nReps_1_storeTime);
        TestUtils.prepTask(true, 5, 0, 4, void_4_nReps_3_storeTime_runSetter);
        runnerVoid.adjustEngineSpeedIfShould(true, null, 100L);
        assertEquals(exp, runnerVoid.getLoopInterval());

        // ...........................................................
        // (DO NOT ASSERT THIS - the task should be NOT ACTIVE):
        // ignores tasks which have nReps and nReps  = 0
        // takes to calculation tasks which have nReps and nReps > 0
    }


    @Test
    public void c11_ifNewIntervalSameAsOld__doesNothing_andEngineKeepsRunning() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        doReturn(true).when(engineVoid).isRunning();
        long exp;

        // with - loopInterval = 2
        exp = 2;
        TestUtils.prepTask(false, null, 0, 1, void_1);
        TestUtils.prepTask(true, null, 0, exp, void_3_nReps_1_storeTime);
        TestUtils.prepTask(true, null, 0, 3, void_4_nReps_3_storeTime_runSetter);
        runnerVoid.adjustEngineSpeedIfShould(true, null, 100L);
        assertEquals(exp, runnerVoid.getLoopInterval());
        verify(engineVoid, times(1)).restartLoop(any(), anyLong());

        // when
        // - some task deactivated, other activated - but new interval same as TaskRunner.loopInterval
        // - adjustEngineSpeedIfShould with forceRestart = false
        TestUtils.prepTask(true, null, 0, exp, void_1);
        TestUtils.prepTask(false, null, 0, 1, void_3_nReps_1_storeTime);
        TestUtils.prepTask(true, null, 0, 3, void_4_nReps_3_storeTime_runSetter);
        runnerVoid.adjustEngineSpeedIfShould(false, null, 100L);

        // then - interval not changed, engine not restarted
        assertEquals(exp, runnerVoid.getLoopInterval());
        verify(engineVoid, times(1)).restartLoop(any(), anyLong());
    }


    @Test
    public void c12__ifNewIntervalDifferent_andNoProblemsPreventingRun__callsEngineRestart_withNullProblems() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        long expInterval;
        final boolean noForceRestart;
        final ProblemArr nullProblems;

        // with - loopInterval = 0, engine running
        expInterval = 0;
        assertEquals(expInterval, runnerVoid.getLoopInterval());
        doReturn(true).when(engineVoid).isRunning();

        // when - new loopInterval different = 2, ProblemArr = null
        noForceRestart = false;
        nullProblems = null;
        expInterval = 2;
        TestUtils.prepTask(false, null, 0, 1, void_1);
        TestUtils.prepTask(true, null, 0, expInterval, void_3_nReps_1_storeTime);
        TestUtils.prepTask(true, null, 0, 3, void_4_nReps_3_storeTime_runSetter);

        runnerVoid.adjustEngineSpeedIfShould(noForceRestart, nullProblems, 100L);

        // then
        assertEquals(expInterval, runnerVoid.getLoopInterval());
        verify(engineVoid, times(1)).restartLoop(eq(null), anyLong());
    }


    @Test
    public void c13_ifNewIntervalDifferent_andHasProblemsPreventingRun__callsEngineRestart_withThoseProblems() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        long expInterval;
        final boolean noForceRestart;
        ProblemArr problems;

        // with - loopInterval = 0, engine running
        expInterval = 0;
        assertEquals(expInterval, runnerVoid.getLoopInterval());
        doReturn(true).when(engineVoid).isRunning();

        // when - new loopInterval different = 2, ProblemArr = null
        noForceRestart = false;
        problems = new ProblemArr();
        problems.add(Problems.NETWORK_OFF);
        problems.add(Problems.PASSWORD_MISSING);
        expInterval = 2;
        TestUtils.prepTask(false, null, 0, 1, void_1);
        TestUtils.prepTask(true, null, 0, expInterval, void_3_nReps_1_storeTime);
        TestUtils.prepTask(true, null, 0, 3, void_4_nReps_3_storeTime_runSetter);

        runnerVoid.adjustEngineSpeedIfShould(noForceRestart, problems, 100L);

        // then - calls restartLoop() once, passes problems to it
        assertEquals(expInterval, runnerVoid.getLoopInterval());
        verify(engineVoid, times(1)).restartLoop(acProblemArr.capture(), eq(expInterval));
        assertEquals(problems, acProblemArr.getValue());
    }


    /**
     * ENABLE-DISABLE TASKS DEPENDANT ON SUCCESS
     */
    // =============================================================================================
    @Test
    public void h30_calls_setSuccessDependantTasks() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        runnerVoid = spy(runnerVoid);

        runnerVoid.adjustEngineSpeedIfShould(false, null, 0L);
        verify(runnerVoid, times(1)).setSuccessDependantTasks();
    }


    @Test
    public void h32_whenSuccesDependantTask_notActive_andShouldRun__enablesTheTask_andAdjustsInterval() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());
        TestUtils.prepTask(true, null, 0, 3, void_1);
        TestUtils.prepTask(true, null, 0, 5, void_3_nReps_1_storeTime);

        // with
        long oldInterval = 3L;
        long newInterval = 2L;
        runnerVoid.setLoopInterval(oldInterval);
        final boolean notActive = false;
        TestUtils.prepTask(notActive, null, 0, newInterval, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, true);

        assertFalse(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(oldInterval, runnerVoid.getLoopInterval());

        // when
        runnerVoid.adjustEngineSpeedIfShould(false, null, 0L);

        // then
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(newInterval, runnerVoid.getLoopInterval());
    }


    @Test
    public void h34_whenSuccesDependantTask_active_andShouldRun__doesntDisableTheTask_and_doesntAdjustEngineSpeed() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());

        // with
        long otherInterval = 3L;
        long expInterval = 2L;
        runnerVoid.setLoopInterval(expInterval);
        assertEquals(expInterval, runnerVoid.getLoopInterval());

        final boolean yesActive = true;
        TestUtils.prepTask(yesActive, null, 0, otherInterval, void_1);
        TestUtils.prepTask(yesActive, null, 0, otherInterval, void_3_nReps_1_storeTime);
        TestUtils.prepTask(yesActive, null, 0, expInterval, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, true);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);

        // when
        runnerVoid.adjustEngineSpeedIfShould(false, null, 0L);

        // then
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(expInterval, runnerVoid.getLoopInterval());
    }


    @Test
    public void h36_whenSuccesDependantTask_notActive_andFinished__doesntEnableTheTask_and_doesntAdjustEngineSpeed() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());

        // with
        long otherInterval = 3L;
        long expInterval = 2L;
        runnerVoid.setLoopInterval(otherInterval);
        assertEquals(otherInterval, runnerVoid.getLoopInterval());

        final boolean yesActive = true;
        final boolean notActive = false;
        TestUtils.prepTask(yesActive, null, 0, otherInterval, void_1);
        TestUtils.prepTask(yesActive, null, 0, otherInterval, void_3_nReps_1_storeTime);
        TestUtils.prepTask(notActive, null, 0, expInterval, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);
        assertFalse(void_4_nReps_3_storeTime_runSetter.active);

        // when
        runnerVoid.adjustEngineSpeedIfShould(false, null, 0L);

        // then
        assertFalse(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(otherInterval, runnerVoid.getLoopInterval());
    }


    @Test
    public void h38_whenSuccesDependantTask_active_andFinished__disablesTheTask_andAdjustsInterval() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());

        // with
        long otherInterval = 3L;
        long expInterval = 2L;
        runnerVoid.setLoopInterval(expInterval);
        assertEquals(expInterval, runnerVoid.getLoopInterval());

        final boolean yesActive = true;
        final boolean notActive = false;
        TestUtils.prepTask(yesActive, null, 0, otherInterval, void_1);
        TestUtils.prepTask(yesActive, null, 0, otherInterval, void_3_nReps_1_storeTime);
        TestUtils.prepTask(yesActive, null, 0, expInterval, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);
        assertTrue(void_4_nReps_3_storeTime_runSetter.active);

        // when
        runnerVoid.adjustEngineSpeedIfShould(false, null, 0L);

        // then
        assertFalse(void_4_nReps_3_storeTime_runSetter.active);
        assertEquals(otherInterval, runnerVoid.getLoopInterval());
    }


    @Test
    public void h44_with_taskTimeNextRun_closerThanMinInterval__adjustsSpeed_toRunAtTheTaskTimeNextRun() {
        WaitingThread waitingThread;
        int timeoutMs;
        long expected;
        int void1Interval = (int) void_1.interval;
        int void3Interval = (int) void_3_nReps_1_storeTime.interval;
        void_4_nReps_3_storeTime_runSetter.active = false;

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
        void_1.nReps = 2;
        void_3_nReps_1_storeTime.nReps = 100;

        // TIME CALCULATION:
        // (TaskRunner calls adjustEngineSpeedIfShould(true, ...) - this is how startLoop() works)
        // + create TimerTask (10)
        // + DELAY_INSTANT_RUN_INTERVAL
        // (both tasks run)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because now void_1 is shortest)
        // + create TimerTask (10)
        // + void_1.interval
        // (only void_1 runs, void_3 waits for its timeNextRun)
        // (TaskRunner calls adjustEngineSpeedIfShould(false, ...) - because void_1 just used-up its last nReps)
        // (new interval = void_3.interval - void_1.interval)
        // + create TimerTask (10)
        // + margin < newInterval
        // (... now stop and verify loopInterval should be = void_3.interval - void_1.interval)
        timeoutMs = (int) (10 + fConfig.DELAY_INSTANT_RUN_ONCE +
                10 + void1Interval +
                10 + void1Interval);

        // run TaskRunner long enough for the few-reps task to do all its reps
        waitingThread = WaitingUtils.justStartWaiting(timeoutMs, void1Interval / 10);
        runnerVoid.startTaskLoop(null);
        WaitingUtils.joinWaitingThread(waitingThread);
        runnerVoid.stopTaskLoop();

        // - TaskRunner.interval = longActiveTask.interval - shortFinishedTask.interval
        assertTrue(runnerVoid.getLoopInterval() > void_1.interval);
        assertTrue(runnerVoid.getLoopInterval() < (void_3_nReps_1_storeTime.interval - void_1.interval));
    }


    @Test
    public void h46_with_engineSpeedAdjustedToClosestNextRun__afterRun_adjustsSpeed_toMinInterval() {
        WaitingThread waitingThread;
        int timeoutMs;
        int interval = (int) void_1.interval;

        void_4_nReps_3_storeTime_runSetter.active = false;
        taskOwnerWithSuccess.getShouldRunMap().put(void_4_nReps_3_storeTime_runSetter.id, false);

        // TIME CALCULATION:
        // (TaskRunner calls adjustloopInterval - this is how startLoop() works)
        // + delay (= interval)
        // + create TimerTask (10)
        // (==> both tasks run)
        // + void_1.interval
        // (==> only void_1 runs, void_3 waits for its timeNextRun)
        // (TaskRunner adjusts loopInterval - because void_1 just used-up its last nReps)
        // (new interval = void_3.interval - void_1.interval)
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + newInterval
        // (==> only void_3 runs, void_1 doesn't since its nReps = 0 now)
        // (TaskRunner adjusts interval - to its shortest active LoopTask - void_3)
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
        // - check its interval now - should be short
        // FakeTaskRunnerVoid starts with tasks that should set the interval to vod_1.interval
        runnerVoid.startTaskLoop(null);
        runnerVoid.stopTaskLoop();
        assertEquals(fConfig.DELAY_INSTANT_RUN_ONCE, runnerVoid.getLoopInterval());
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
        // - adjustInterval() should have been called 2 times
        // - TaskRunner.loopInterval = full interfal of the remaining task (no longer just part of it calculated as nextRun)
        assertEquals(void_3_nReps_1_storeTime.interval, runnerVoid.getLoopInterval());
    }


    @Test
    public void h48_with_taskTimeNextRunExpired__engineInterval_isNotLessThan_DELAY_INSTANT_RUN_ONCE() {
        doNothing().when(engineVoid).restartLoop(any(), anyLong());

        // with
        long delayInstantRun = fConfig.DELAY_INSTANT_RUN_ONCE;
        long otherInterval = FakeConfig.UNIT_3;
        runnerVoid.setLoopInterval(otherInterval);
        assertEquals(otherInterval, runnerVoid.getLoopInterval());

        final boolean yesActive = true;
        final long timeNow = 100L;
        TestUtils.prepTask(yesActive, null, timeNow - 1, otherInterval, void_1);
        TestUtils.prepTask(yesActive, null, timeNow * 100, otherInterval, void_3_nReps_1_storeTime);
        TestUtils.prepTask(yesActive, null, timeNow * 100, otherInterval, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        // when
        runnerVoid.adjustEngineSpeedIfShould(false, null, timeNow);

        // then
        assertEquals(delayInstantRun, runnerVoid.getLoopInterval());
    }

    @Test
    public void h50_whenAllTasksDeactivate__engineStops() {
        // with
        TestUtils.prepTask(true, 2, 0, FakeConfig.UNIT_2, void_1);
        TestUtils.prepTask(true, 1, 0, FakeConfig.UNIT_2, void_3_nReps_1_storeTime);
        TestUtils.prepTask(false, null, 0, FakeConfig.UNIT_4, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);

        // when

        // TIME CALCULATION:
        // (TaskRunner calls adjustloopInterval - this is how startLoop() works)
        // + create TimerTask (10)
        // + delay (= DELAY_INSTANT_RUN_ONCE)
        // (==> both tasks run, void_3 deactivates since nReps finished)
        // (TaskRunner adjusts loopInterval - from instant run to void_1.interval)
        // + create TimerTask on TaskRunnerEngine restart (10)
        // + void_1.interval
        // (==> only void_1 runs, and deactivates since nReps finished)
        // (TaskRunner stops engine - no active tasks left)
        // + some margin (...stop and verify here)
        final int interval = (int) void_1.interval;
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