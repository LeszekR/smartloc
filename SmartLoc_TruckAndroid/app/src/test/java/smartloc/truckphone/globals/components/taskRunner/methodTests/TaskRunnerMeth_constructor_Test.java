package smartloc.truckphone.globals.components.taskRunner.methodTests;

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
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestConfig;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskOwner;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskOwnerWithSuccess;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskRunnerEngineInput;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskRunnerEngineVoid;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskRunnerInput;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskRunnerVoid;
import smartloc.truckphone.globals.utils.UtilsTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.spy;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_active;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_interval;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_nReps;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_timeNextRun;
import static smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.EFakeTask.INPUT_1_UNLIMIT_RUNSETTER;
import static smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.EFakeTask.INPUT_2_NREPS_2;
import static smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.EFakeTask.INPUT_2_UNLIMIT;
import static smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.EFakeTask.VOID_1_NREPS_2;
import static smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.EFakeTask.VOID_1_UNLIMIT;
import static smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.EFakeTask.VOID_3_NREPS_1;

@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_constructor_Test {


    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private UnitTestConfig fConfig;
    private TaskRunnerStorage fStorage;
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
        fConfig = new UnitTestConfig();
        fStorage = new TaskRunnerStorage(ApplicationProvider.getApplicationContext(), "TEST_STORAGE");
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


        // TIME NEXT RUN
        // ...........................................................
        long expected = 0;

        assertEquals(expected, runnerVoid.getOneTask(VOID_1_UNLIMIT).getTimeNextRun());
        assertEquals(expected, runnerVoid.getOneTask(VOID_1_NREPS_2).getTimeNextRun());
        assertEquals(expected, runnerVoid.getOneTask(VOID_3_NREPS_1).getTimeNextRun());

        assertEquals(expected, runnerInput.getOneTask(INPUT_1_UNLIMIT_RUNSETTER).getTimeNextRun());
        assertEquals(expected, runnerInput.getOneTask(INPUT_2_NREPS_2).getTimeNextRun());
        assertEquals(expected, runnerInput.getOneTask(INPUT_2_UNLIMIT).getTimeNextRun());


        // ACTIVE
        // ...........................................................
        assertTrue(runnerVoid.getOneTask(VOID_1_UNLIMIT).isActive());
        assertFalse(runnerVoid.getOneTask(VOID_1_NREPS_2).isActive());
        assertTrue(runnerVoid.getOneTask(VOID_3_NREPS_1).isActive());

        assertFalse(runnerInput.getOneTask(INPUT_1_UNLIMIT_RUNSETTER).isActive());
        assertTrue(runnerInput.getOneTask(INPUT_2_NREPS_2).isActive());
        assertFalse(runnerInput.getOneTask(INPUT_2_UNLIMIT).isActive());


        // INTERVAL
        // ...........................................................
        assertEquals(UnitTestConfig.UNIT_1, runnerVoid.getOneTask(VOID_1_UNLIMIT).getInterval());
        assertEquals(UnitTestConfig.UNIT_1, runnerVoid.getOneTask(VOID_1_NREPS_2).getInterval());
        assertEquals(UnitTestConfig.UNIT_3, runnerVoid.getOneTask(VOID_3_NREPS_1).getInterval());

        assertEquals(UnitTestConfig.UNIT_1, runnerInput.getOneTask(INPUT_1_UNLIMIT_RUNSETTER).getInterval());
        assertEquals(UnitTestConfig.UNIT_2, runnerInput.getOneTask(INPUT_2_NREPS_2).getInterval());
        assertEquals(UnitTestConfig.UNIT_2, runnerInput.getOneTask(INPUT_2_UNLIMIT).getInterval());


        // NREPS
        // ...........................................................
        assertNull(runnerVoid.getOneTask(VOID_1_UNLIMIT).getNReps());
        int actual = runnerVoid.getOneTask(VOID_1_NREPS_2).getNReps();
        assertEquals(2, actual);
        actual = runnerVoid.getOneTask(VOID_3_NREPS_1).getNReps();
        assertEquals(1, actual);

        actual = runnerInput.getOneTask(INPUT_2_NREPS_2).getNReps();
        assertEquals(2, actual);
        assertNull(runnerInput.getOneTask(INPUT_1_UNLIMIT_RUNSETTER).getNReps());
        assertNull(runnerInput.getOneTask(INPUT_2_UNLIMIT).getNReps());
    }

    @Test
    public void b02_whenTaskRunnerIsCreated_notFirstTime__forEachTask_restoresLastParams() {

        // with
        // - TaskRunner created for the first time on the phone (this will store firstAppCreation = false)
        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, utilsTime, engineVoid, taskOwner, taskOwnerWithSuccess, false);
        runnerInput = new FakeTaskRunnerInput(fConfig, fStorage, utilsTime, engineInput, taskOwner, taskOwnerWithSuccess);


        // TIME NEXT RUN
        // ...........................................................
        long time_void_1_unlimit = 111;
        long time_void_1_nReps_2 = 22;
        long time_void_3_nReps_1 = 333;

        long time_input_1_unlimit_runsetter = 444;
        long time_input_2_nReps_2 = 55500000;
        long time_input_2_unlimit = 4;

        fStorage.saveTimeNextRun(makeStorageId_timeNextRun(VOID_1_UNLIMIT), time_void_1_unlimit);
        fStorage.saveTimeNextRun(makeStorageId_timeNextRun(VOID_1_NREPS_2), time_void_1_nReps_2);
        fStorage.saveTimeNextRun(makeStorageId_timeNextRun(VOID_3_NREPS_1), time_void_3_nReps_1);

        fStorage.saveTimeNextRun(makeStorageId_timeNextRun(INPUT_1_UNLIMIT_RUNSETTER), time_input_1_unlimit_runsetter);
        fStorage.saveTimeNextRun(makeStorageId_timeNextRun(INPUT_2_NREPS_2), time_input_2_nReps_2);
        fStorage.saveTimeNextRun(makeStorageId_timeNextRun(INPUT_2_UNLIMIT), time_input_2_unlimit);


        // ACTIVE
        // ...........................................................
        boolean active_void_1_unlimit = false;
        boolean active_void_1_nReps_2 = true;
        boolean active_void_3_nReps_1 = true;

        boolean active_input_1_unlimit_runsetter = false;
        boolean active_input_2_nReps_2 = true;
        boolean active_input_2_unlimit = true;

        fStorage.saveActive(makeStorageId_active(VOID_1_UNLIMIT), active_void_1_unlimit);
        fStorage.saveActive(makeStorageId_active(VOID_1_NREPS_2), active_void_1_nReps_2);
        fStorage.saveActive(makeStorageId_active(VOID_3_NREPS_1), active_void_3_nReps_1);

        fStorage.saveActive(makeStorageId_active(INPUT_1_UNLIMIT_RUNSETTER), active_input_1_unlimit_runsetter);
        fStorage.saveActive(makeStorageId_active(INPUT_2_NREPS_2), active_input_2_nReps_2);
        fStorage.saveActive(makeStorageId_active(INPUT_2_UNLIMIT), active_input_2_unlimit);


        // INTERVAL
        // ...........................................................
        long interval_void_1_unlimit = UnitTestConfig.UNIT_1;
        long interval_void_1_nReps_2 = UnitTestConfig.UNIT_4;
        long interval_void_3_nReps_1 = UnitTestConfig.UNIT_1;

        long interval_input_1_unlimit_runsetter = UnitTestConfig.UNIT_1;
        long interval_input_2_nReps_2 = UnitTestConfig.UNIT_1 / 2;
        long interval_input_2_unlimit = UnitTestConfig.UNIT_1 / 4;

        fStorage.saveInterval(makeStorageId_interval(VOID_1_UNLIMIT), interval_void_1_unlimit);
        fStorage.saveInterval(makeStorageId_interval(VOID_1_NREPS_2), interval_void_1_nReps_2);
        fStorage.saveInterval(makeStorageId_interval(VOID_3_NREPS_1), interval_void_3_nReps_1);

        fStorage.saveInterval(makeStorageId_interval(INPUT_1_UNLIMIT_RUNSETTER), interval_input_1_unlimit_runsetter);
        fStorage.saveInterval(makeStorageId_interval(INPUT_2_NREPS_2), interval_input_2_nReps_2);
        fStorage.saveInterval(makeStorageId_interval(INPUT_2_UNLIMIT), interval_input_2_unlimit);


        // NREPS
        // ...........................................................
        int nReps_void_1_nReps_2 = 22;
        int nReps_void_3_nReps_1 = 3;

        int nReps_input_2_nReps_2 = 55500000;

        fStorage.saveNreps(makeStorageId_nReps(VOID_1_NREPS_2), nReps_void_1_nReps_2);
        fStorage.saveNreps(makeStorageId_nReps(VOID_3_NREPS_1), nReps_void_3_nReps_1);

        fStorage.saveNreps(makeStorageId_nReps(INPUT_2_NREPS_2), nReps_input_2_nReps_2);


        // when
        // - TaskRunner is created again at any app start after the first time
        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, utilsTime, engineVoid, taskOwner, taskOwnerWithSuccess, false);
        runnerInput = new FakeTaskRunnerInput(fConfig, fStorage, utilsTime, engineInput, taskOwner, taskOwnerWithSuccess);


        // then
        // - at the creation TaskRunner should have set timeNextRun to values read from Storage
        // ...........................................................

        // TIME NEXT RUN
        assertEquals(time_void_1_unlimit, runnerVoid.getOneTask(VOID_1_UNLIMIT).getTimeNextRun());
        assertEquals(time_void_1_nReps_2, runnerVoid.getOneTask(VOID_1_NREPS_2).getTimeNextRun());
        assertEquals(time_void_3_nReps_1, runnerVoid.getOneTask(VOID_3_NREPS_1).getTimeNextRun());

        assertEquals(time_input_1_unlimit_runsetter, runnerInput.getOneTask(INPUT_1_UNLIMIT_RUNSETTER).getTimeNextRun());
        assertEquals(time_input_2_nReps_2, runnerInput.getOneTask(INPUT_2_NREPS_2).getTimeNextRun());
        assertEquals(time_input_2_unlimit, runnerInput.getOneTask(INPUT_2_UNLIMIT).getTimeNextRun());


        // ACTIVE
        // ...........................................................
        assertEquals(active_void_1_unlimit, runnerVoid.getOneTask(VOID_1_UNLIMIT).isActive());
        assertEquals(active_void_1_nReps_2, runnerVoid.getOneTask(VOID_1_NREPS_2).isActive());
        assertEquals(active_void_3_nReps_1, runnerVoid.getOneTask(VOID_3_NREPS_1).isActive());

        assertEquals(active_input_1_unlimit_runsetter, runnerInput.getOneTask(INPUT_1_UNLIMIT_RUNSETTER).isActive());
        assertEquals(active_input_2_nReps_2, runnerInput.getOneTask(INPUT_2_NREPS_2).isActive());
        assertEquals(active_input_2_unlimit, runnerInput.getOneTask(INPUT_2_UNLIMIT).isActive());


        // INTERVAL
        // ...........................................................
        assertEquals(interval_void_1_unlimit, runnerVoid.getOneTask(VOID_1_UNLIMIT).getInterval());
        assertEquals(interval_void_1_nReps_2, runnerVoid.getOneTask(VOID_1_NREPS_2).getInterval());
        assertEquals(interval_void_3_nReps_1, runnerVoid.getOneTask(VOID_3_NREPS_1).getInterval());

        assertEquals(interval_input_1_unlimit_runsetter, runnerInput.getOneTask(INPUT_1_UNLIMIT_RUNSETTER).getInterval());
        assertEquals(interval_input_2_nReps_2, runnerInput.getOneTask(INPUT_2_NREPS_2).getInterval());
        assertEquals(interval_input_2_unlimit, runnerInput.getOneTask(INPUT_2_UNLIMIT).getInterval());


        // NREPS
        // ...........................................................
        assertNull(runnerVoid.getOneTask(VOID_1_UNLIMIT).getNReps());
        int actual = runnerVoid.getOneTask(VOID_1_NREPS_2).getNReps();
        assertEquals(nReps_void_1_nReps_2, actual);
        actual = runnerVoid.getOneTask(VOID_3_NREPS_1).getNReps();
        assertEquals(nReps_void_3_nReps_1, actual);

        actual = runnerInput.getOneTask(INPUT_2_NREPS_2).getNReps();
        assertEquals(nReps_input_2_nReps_2, actual);
        assertNull(runnerInput.getOneTask(INPUT_1_UNLIMIT_RUNSETTER).getNReps());
        assertNull(runnerInput.getOneTask(INPUT_2_UNLIMIT).getNReps());
    }
}