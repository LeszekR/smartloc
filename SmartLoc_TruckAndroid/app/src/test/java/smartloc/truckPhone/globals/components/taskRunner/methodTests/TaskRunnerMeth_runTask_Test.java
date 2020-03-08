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
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.BuildTestRunner;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskOwner;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskOwnerWithSuccess;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerInput;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerVoid;
import smartloc.truckPhone.main.controller.main.Main;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask.INPUT_time_3_STORETIME_RUNSETTER;
import static smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask.VOID_time_1;

// =================================================================================================
@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_runTask_Test {

    private Main main = ApplicationProvider.getApplicationContext();
    private FakeConfig fConfig = new FakeConfig();
    private StorageBase fStorage;
    private FakeTaskRunnerVoid runnerVoid;
    private FakeTaskRunnerInput runnerInput;

    @Spy
    private FakeTaskOwner taskOwner;
    @Mock
    private FakeTaskOwnerWithSuccess taskOwnerWithSuccess;
    @Captor
    private ArgumentCaptor<Integer> captor;

    @Rule
    public MockitoRule mockitoRule = MockitoJUnit.rule();


    // =============================================================================================
    @Before
    public void setUp() throws Exception {
        fStorage = BuildTestRunner.createFakeStorage(main);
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
        runnerVoid = BuildTestRunner.getVoid(fConfig, fStorage, taskOwner, taskOwnerWithSuccess);
        runnerVoid.runTask(VOID_time_1, null);
        verify(taskOwner, times(1)).VOID_time_1_action();
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h03_runTask__whenNotVoid__runsSingleTask_withValuePassedHere() {
        runnerInput = BuildTestRunner.getInput(fConfig, fStorage, taskOwner, taskOwnerWithSuccess);

        Integer input = 3;
        runnerInput.runTask(INPUT_time_3_STORETIME_RUNSETTER, input);

        verify(taskOwnerWithSuccess, times(1))
                .INPUT_time_3_STORETIME_RUNSETTER_action(captor.capture());

        assertEquals(input, captor.getValue());
    }
}