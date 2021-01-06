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
import smartloc.globals.components.taskRunner.TaskEnableParams;
import smartloc.globals.components.taskRunner.testImplementation.EFakeTask;
import smartloc.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwner;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwnerWithSuccess;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineInput;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineVoid;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerInput;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerVoid;
import smartloc.globals.components.test_helpers.waiting_counters.WaitingUtils;
import smartloc.unitTestTools.EUnitTestException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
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
    @Captor private ArgumentCaptor<Integer> captor;

    @Rule public MockitoRule mockitoRule = MockitoJUnit.rule();


    // =============================================================================================
    @Before
    public void setUp() throws Exception {
//        assert Config.INTERVAL_MARGIN == FakeConfig.UNIT_1;
        fConfig = new FakeConfig();
        fConfig.fakeConfigPrep();
        assert fConfig.INTERVAL_MARGIN == FakeConfig.UNIT_1;
        fStorage = new StorageBase(ApplicationProvider.getApplicationContext(), "TEST_STORAGE");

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
        int timeoutMs = (int) (interval * 1.1);
        int intervalMs = timeoutMs / 4;
        void_1.interval = interval;
        void_3_nReps_1_storeTime.interval = interval * 3;
        void_4_nReps_3_storeTime_runSetter.interval = interval * 1000;

        runnerVoid.runAllTasks(null);
        WaitingUtils.justBlockAndWait(timeoutMs, intervalMs);
        runnerVoid.runAllTasks(null);
        WaitingUtils.justBlockAndWait(timeoutMs, intervalMs);
        runnerVoid.runAllTasks(null);
        WaitingUtils.justBlockAndWait(timeoutMs, intervalMs);
        runnerVoid.runAllTasks(null);

        count_1 += 4;
        count_3 += 2;
        count_4 += 1;
        verify(taskOwner, times(count_1)).VOID_1_action();
        verify(taskOwner, times(count_3)).VOID_3_NREPS_1_STORETIME_action();
        verify(taskOwnerWithSuccess, times(count_4)).VOID_4_NREPS_3_STORETIME_RUNSETTER_action();
    }


    @Test
    public void j08_runAllTasks__whenTaskHasNReps_andGotDownToZeroReps__theTaskIsDisabled_andIntervalIsAdjusted() {
        int count_1 = 0;
        int count_3 = 0;
        int count_4 = 0;

        void_1.nReps = 0;  // any not-null value - until nReps is null you cannot enableTask with non-null nReps

        TaskEnableParams taskEnableParams = TaskEnableParams.builder().nReps(1).build();
        runnerVoid.disableTask(EFakeTask.VOID_1);  // changing nReps on active task does not immediately adjust TaskRunner.interval
        runnerVoid.enableTask(EFakeTask.VOID_1, taskEnableParams);  // here TaskRunner.interval is adjusted

        // active LoopTask has interval = 1 hence TaskRunner also has interval = 1 (its the shortest among tasks now)
        assertTrue(void_1.active);
        assertEquals(1, (int) void_1.nReps);
        assertEquals(FakeConfig.UNIT_1, runnerVoid.getLoopInterval());

        // TODO TU PRZERWAŁEM: TaskRunner wywołuje się nierytmicznie
        // run TaskRunner long enough for shortest task to be called
        int timeoutMs = (int) (void_1.interval * 1.5);
        int intervalMs = timeoutMs / 4;
        runnerVoid.startTaskLoop(null);
        WaitingUtils.justBlockAndWait(timeoutMs, intervalMs);
        runnerVoid.stopTaskLoop();

        // now:
        // - LoopTask should be inactive - nReps have been used-up
        // - TaskRunner.interval should be adjusted to next shortest LoopTask.interval
        verify(taskOwner, times(1)).VOID_1_action();
        assertEquals(0, (int) void_1.nReps);
        assertEquals((int) void_3_nReps_1_storeTime.interval, runnerVoid.getLoopInterval());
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