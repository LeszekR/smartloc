package smartloc.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import org.robolectric.RobolectricTestRunner;

import androidx.test.core.app.ApplicationProvider;
import smartloc.exceptions.MException;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwner;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwnerWithSuccess;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineInput;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerEngineVoid;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerInput;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerVoid;
import smartloc.globals.utils.UtilsTime;
import smartloc.unitTestTools.EUnitTestException;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.spy;
import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_timeNextRun;
import static smartloc.globals.components.taskRunner.testImplementation.EFakeTask.INPUT_1_UNLIMIT_RUNSETTER;
import static smartloc.globals.components.taskRunner.testImplementation.EFakeTask.INPUT_2_NREPS_2;
import static smartloc.globals.components.taskRunner.testImplementation.EFakeTask.INPUT_2_UNLIMIT;
import static smartloc.globals.components.taskRunner.testImplementation.EFakeTask.VOID_1_UNLIMIT;
import static smartloc.globals.components.taskRunner.testImplementation.EFakeTask.VOID_3_NREPS_1;
import static smartloc.globals.components.taskRunner.testImplementation.EFakeTask.VOID_4_NREPS_3_RUNSETTER;

@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_constructor_Test {


    private final String TAG = getClass().getSimpleName();

    private FakeConfig fConfig;
    private StorageBase fStorage;
    private FakeTaskRunnerVoid runnerVoid;
    private FakeTaskRunnerInput runnerInput;

    @Spy private UtilsTime utilsTime;
    @Mock private FakeTaskRunnerEngineVoid engineVoid;
    @Mock private FakeTaskRunnerEngineInput engineInput;
    @Spy private FakeTaskOwner taskOwner;
    @Spy private FakeTaskOwnerWithSuccess taskOwnerWithSuccess;

    @Rule
    public MockitoRule mockitoRule = MockitoJUnit.rule();


    @Before
    public void setUp() throws Exception {
        fConfig = new FakeConfig();
        fStorage = new StorageBase(ApplicationProvider.getApplicationContext(), "TEST_STORAGE");
        utilsTime = spy(new UtilsTime());
    }


    @After
    public void tearDown() throws Exception {
        runnerVoid = null;
        runnerInput = null;
    }


    // TaskRunner CONSTRUCTOR test
    // ==============================================================================================
    @Test
    public void a03_createTasks() {
        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, utilsTime, engineVoid, taskOwner, taskOwnerWithSuccess);
        runnerInput = new FakeTaskRunnerInput(fConfig, fStorage, utilsTime, engineInput, taskOwner, taskOwnerWithSuccess);

        assertEquals(5, runnerVoid.getTasks().size());
        assertEquals(6, runnerInput.getTasks().size());
    }


    @Test
    public void b02_whenTaskRunnerIsCreated_firstTime__forEachTask_setsDefaultParams() {
        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, utilsTime, engineVoid, taskOwner, taskOwnerWithSuccess);
        runnerInput = new FakeTaskRunnerInput(fConfig, fStorage, utilsTime, engineInput, taskOwner, taskOwnerWithSuccess);

        long actual_v1 = runnerVoid.getOneTask(VOID_1_UNLIMIT).getTimeNextRun();
        long actual_i1 = runnerInput.getOneTask(INPUT_2_NREPS_2).getTimeNextRun();
        long actual_i2 = runnerInput.getOneTask(INPUT_1_UNLIMIT_RUNSETTER).getTimeNextRun();
        long actual_i3 = runnerInput.getOneTask(INPUT_2_UNLIMIT).getTimeNextRun();

        long expected = 0;

        assertEquals(expected, actual_v1);
        assertEquals(expected, actual_i1);
        assertEquals(expected, actual_i2);
        assertEquals(expected, actual_i3);

        // TODO add assert for: active, nReps for each task
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);    }

    @Test
    public void b02_whenTaskRunnerIsCreated_notFirstTime__forEachTask_restoresLastParams() {

        // with
        // - TaskRunner created for the first time on the phone (this will store firstAppCreation = false)
        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, utilsTime, engineVoid, taskOwner, taskOwnerWithSuccess, false);

        // mock some timeNextRuns for the tasks that would be set if the TaskRunner has worked already
        long expected_3 = 555;
        long expected_4 = 666;
        fStorage.commitLong(makeStorageId_timeNextRun(VOID_3_NREPS_1), expected_3);
        fStorage.commitLong(makeStorageId_timeNextRun(VOID_4_NREPS_3_RUNSETTER), expected_4);

        // when
        // - TaskRunner is created again at any app start after the first time
        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, utilsTime, engineVoid, taskOwner, taskOwnerWithSuccess, false);

        // then
        // - at the creation TaskRunner should have set timeNextRun to values read from Storage
        long actual_3 = runnerVoid.getOneTask(VOID_3_NREPS_1).getTimeNextRun();
        long actual_4 = runnerVoid.getOneTask(VOID_4_NREPS_3_RUNSETTER).getTimeNextRun();
        assertEquals(expected_3, actual_3);
        assertEquals(expected_4, actual_4);

        // TODO add assert for: active, nReps for each task - now all store everything
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}