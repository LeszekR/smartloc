package smartloc.truckPhone.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import org.robolectric.RobolectricTestRunner;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskOwner;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskOwnerWithSuccess;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineInput;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineVoid;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerInput;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerVoid;
import smartloc.truckPhone.unitTestTools.EUnitTestException;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;


// =================================================================================================
@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_runAllTasks_Test {

    private FakeConfig fConfig;
    private StorageBase fStorage;
    private FakeTaskRunnerVoid runnerVoid;
    private FakeTaskRunnerInput runnerInput;

    @Mock private FakeTaskRunnerEngineVoid engineVoid;
    @Mock private FakeTaskRunnerEngineInput engineInput;
    @Spy private FakeTaskOwner taskOwner;
    @Spy private FakeTaskOwnerWithSuccess taskOwnerWithSuccess;
    @Captor private ArgumentCaptor<Integer> captor;

    @Rule public MockitoRule mockitoRule = MockitoJUnit.rule();


    // =============================================================================================
    @Before
    public void setUp() throws Exception {
        fConfig = new FakeConfig();
        fStorage = new StorageBase(ApplicationProvider.getApplicationContext(), "TEST_STORAGE");
    }

    // ---------------------------------------------------------------------------------------------
    @After
    public void tearDown() throws Exception {
        runnerVoid = null;
        runnerInput = null;
    }


    // RUNALLTASKS()
    // =============================================================================================
    @Test
    public void j04_runAllTasks__whenVoid__runsAllTasks() {
        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, engineVoid, taskOwner, taskOwnerWithSuccess);

        runnerVoid.enableTask(EFakeTask.VOID_4_NREPS_STORETIME_RUNSETTER, null);
        runnerVoid.enableTask(EFakeTask.VOID_3_NREPS_STORETIME, null);
        runnerVoid.enableTask(EFakeTask.VOID_1, null);

        runnerVoid.runAllTasks(null);

        verify(taskOwnerWithSuccess, atLeast(1)).VOID_4_NREPS_STORETIME_RUNSETTER_action();
        verify(taskOwner, atLeast(1)).VOID_3_NREPS_STORETIME_action();
        verify(taskOwner, atLeast(1)).VOID_1_action();
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j05_runAllTasks__whenNotVoid__runsAllTasks_withReceivedInputValue() {
        runnerInput = new FakeTaskRunnerInput(fConfig, fStorage, engineInput, taskOwner, taskOwnerWithSuccess);

        runnerInput.enableTask(EFakeTask.INPUT_3_STORETIME_RUNSETTER, null);
        runnerInput.enableTask(EFakeTask.INPUT_2, null);
        runnerInput.enableTask(EFakeTask.INPUT_1_RUNSETTER, null);
        runnerInput.enableTask(EFakeTask.INPUT_1_NREPS, null);

        Integer input = 85;
        runnerInput.runAllTasks(input);

        verify(taskOwnerWithSuccess, atLeast(1)).INPUT_3_STORETIME_RUNSETTER_action(captor.capture());
        assertEquals(input, captor.getValue());

        verify(taskOwner, atLeast(1)).INPUT_2_action(captor.capture());
        assertEquals(input, captor.getValue());

        verify(taskOwnerWithSuccess, atLeast(1)).INPUT_1_RUNSETTER_action(captor.capture());
        assertEquals(input, captor.getValue());

        verify(taskOwner, atLeast(1)).INPUT_1_NREPS_action(captor.capture());
        assertEquals(input, captor.getValue());
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j06_runAllTasks__runsOnlyTasks_thatQualifyForRunning_andSkipsAllTheRest() {
        // should skip tasks that are not active
        // should skip tasks that have nReps and nReps==0
        // should skip all tasks that have timeNextruns and it is not due yet
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, "TEST-CLASS");
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j07_runAllTasks__runsTasksAtDifferent_individuallySet_intervals() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, "TEST-CLASS");
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j08_runAllTasks__whenTaskHasNReps_andGotDownToZeroReps__theTaskIsDisabled_andIntervalIsAdjusted() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, "TEST-CLASS");
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j09_runAllTasks__ifTaskHasStoreTime__nextTimeRun_isSavedInStorage() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, "TEST-CLASS");
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j10_runAllTasks__runsTasks_inOrderOfAddingTasks() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, "TEST-CLASS");
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j12_for_impreciseClock__with_taskDue_10MsAfterNow__runsTheTask() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, "TEST-CLASS");
    }
}