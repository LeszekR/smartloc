package smartloc.truckPhone.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.Mock;
import org.robolectric.RobolectricTestRunner;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunner;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.BuildTestRunner;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskOwner;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskOwnerWithSuccess;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerInput;
import smartloc.truckPhone.globals.components.taskRunner.testImplementation.FakeTaskRunnerVoid;
import smartloc.truckPhone.main.controller.main.Main;

import static org.junit.Assert.assertEquals;
import static smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask.INPUT_time_1_NREPS;
import static smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask.INPUT_time_1_RUNSETTER;
import static smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask.INPUT_time_2;
import static smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask.VOID_time_1;
import static smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask.VOID_time_3_NREPS_STORETIME;
import static smartloc.truckPhone.globals.components.taskRunner.testImplementation.EFakeTask.VOID_time_4_NREPS_STORETIME_RUNSETTER;

// =================================================================================================
@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_Constructor_Test {

    private Main main = ApplicationProvider.getApplicationContext();
    private FakeConfig fConfig = new FakeConfig();
    private StorageBase fStorage;
    private FakeTaskRunnerVoid runnerVoid;
    private FakeTaskRunnerInput runnerInput;

    @Mock
    private FakeTaskOwner taskOwner;
    @Mock
    private FakeTaskOwnerWithSuccess taskOwnerWithSuccess;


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


    // CONSTRUCTOR
    // =============================================================================================
    @Test
    public void a03_createTasks() {
        runnerVoid = BuildTestRunner.getVoid(
                fConfig, fStorage, taskOwner, taskOwnerWithSuccess);
        runnerInput = BuildTestRunner.getInput(
                fConfig, fStorage, taskOwner, taskOwnerWithSuccess);

        assertEquals(4, runnerVoid.getTaskArr().size());
        assertEquals(5, runnerInput.getTaskArr().size());
    }

//    // ---------------------------------------------------------------------------------------------
//    @Test
//    public void a05_addNewTask() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void b02_whenTaskRunnerIsCreated__forEachStoreTimeTask_restoresTimeNextRun() {
        long expected_3 = 555;
        long expected_4 = 666;

        TaskRunner.setTaskTimeNext(VOID_time_3_NREPS_STORETIME, fStorage, expected_3);
        TaskRunner.setTaskTimeNext(VOID_time_4_NREPS_STORETIME_RUNSETTER, fStorage, expected_4);

        runnerVoid = BuildTestRunner.getVoid(
                fConfig, fStorage, taskOwner, taskOwnerWithSuccess);

        long actual_3 = runnerVoid.getOneTask(VOID_time_3_NREPS_STORETIME).timeNextRun;
        long actual_4 = runnerVoid.getOneTask(VOID_time_4_NREPS_STORETIME_RUNSETTER).timeNextRun;

        assertEquals(expected_3, actual_3);
        assertEquals(expected_4, actual_4);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void b04_whenTaskRunnerIsCreated__forEachNoStoreTimeTask_setsTimeMinus1() {
        runnerVoid = BuildTestRunner.getVoid(fConfig, fStorage, taskOwner, taskOwnerWithSuccess);
        runnerInput = BuildTestRunner.getInput(fConfig, fStorage, taskOwner, taskOwnerWithSuccess);

        long actual_v1 = runnerVoid.getOneTask(VOID_time_1).timeNextRun;
        long actual_i1 = runnerInput.getOneTask(INPUT_time_1_NREPS).timeNextRun;
        long actual_i2 = runnerInput.getOneTask(INPUT_time_1_RUNSETTER).timeNextRun;
        long actual_i3 = runnerInput.getOneTask(INPUT_time_2).timeNextRun;

        long expected = -1;

        assertEquals(expected, actual_v1);
        assertEquals(expected, actual_i1);
        assertEquals(expected, actual_i2);
        assertEquals(expected, actual_i3);
    }
}