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
import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskOwner;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskOwnerWithSuccess;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineInput;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineVoid;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerInput;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerVoid;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask.INPUT_3_STORETIME_RUNSETTER;
import static smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask.VOID_1;

// =================================================================================================
@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_runTask_Test {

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


    // RUNTASK()
    // =============================================================================================
    @Test
    public void h02_runTask__whenVoid__runsSingleTask() {
        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, engineVoid, taskOwner, taskOwnerWithSuccess);
        runnerVoid.runTask(VOID_1, null);
        verify(taskOwner, times(1)).VOID_1_action();
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h03_runTask__whenNotVoid__runsSingleTask_withValuePassedHere() {
        runnerInput = new FakeTaskRunnerInput(fConfig, fStorage, engineInput, taskOwner, taskOwnerWithSuccess);

        Integer input = 3;
        runnerInput.runTask(INPUT_3_STORETIME_RUNSETTER, input);

        verify(taskOwnerWithSuccess, times(1)).INPUT_3_STORETIME_RUNSETTER_action(captor.capture());
        assertEquals(input, captor.getValue());
    }
}