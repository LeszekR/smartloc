package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import org.robolectric.RobolectricTestRunner;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestConfig;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.EFakeTask;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskOwner;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskOwnerWithSuccess;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskRunnerEngineInput;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskRunnerEngineVoid;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskRunnerInput;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskRunnerVoid;

import static org.mockito.Mockito.spy;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.prepTask;

@Ignore("base class for others to inherit and run tests, ignore here to stop showing red during tests")
@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class UnitTestBase_TaskRunner {

    protected final String TAG = getClass().getSimpleName();

    // possible problems
//    PERMISSION_LOC_OFF,
//    RODO_DENIED,
//    NETWORK_LONG_OFF,
//    SIGNAL_LOST,
//    ORDER_ON_TRACKING_OFF,
//    TRACKING_OFF,
//    GPS_OFF,
//    SWITCH_TO_GPS

    protected UnitTestConfig fConfig;
    protected TaskRunnerStorage fStorage;

    protected FakeTaskRunnerVoid runnerVoid;
    protected LoopTask void_1_unlimit;
    protected LoopTask void_1_nReps_2;
    protected LoopTask void_2_single_runSetter;
    protected LoopTask void_3_nReps_1;
    protected LoopTask void_4_nReps_3_runSetter;
    protected LoopTask void_4_permanent;

    protected FakeTaskRunnerInput runnerInput;
    protected LoopTask input_1_unlimit;
    protected LoopTask input_1_unlimit_runSetter;
    protected LoopTask input_1_nReps_9_runSetter;
    protected LoopTask input_2_nReps_2;
    protected LoopTask input_2_unlimit;
    protected LoopTask input_2_single_runSetter;

    protected FakeTaskRunnerEngineVoid engineVoid;
    protected FakeTaskRunnerEngineInput engineInput;

    @Spy protected UtilsTime utilsTime;
    @Spy protected FakeTaskOwner taskOwner;
    @Spy protected FakeTaskOwnerWithSuccess taskOwnerWithSuccess;
    @Captor protected ArgumentCaptor<Integer> acInteger1;
    @Captor protected ArgumentCaptor<Integer> acInteger3;
    @Captor protected ArgumentCaptor<ProblemArr> acProblemArr;

    @Rule public MockitoRule mockitoRule = MockitoJUnit.rule();

    protected int delayInstant;
    protected WaitingThread waitingThread_A, waitingThread_B, waitingThread_C, waitingThread_D;
    protected int interval1, interval2, interval3, interval4, waitInterval;
    protected int timeoutMs_A, timeoutMs_B, timeoutMs_C, timeoutMs_D;
    protected int timeNewTimerTask, /*timeRestartEngine,*/ timeRunTasks;
    protected int nVoid1, nVoid2, nVoid3, nVoid4;
    protected int nInput1, nInput1_rs, nInput2, nInput3, nInput4;
    protected int nStartLoop;


    @Before
    public void setUp() {
        fConfig = new UnitTestConfig();
        fStorage = new TaskRunnerStorage(ApplicationProvider.getApplicationContext(), "TEST_STORAGE");

        utilsTime = spy(new UtilsTime());
        engineVoid = spy(new FakeTaskRunnerEngineVoid(fConfig));
        engineVoid.setThisEngine(engineVoid);
        engineInput = spy(new FakeTaskRunnerEngineInput(fConfig));
        engineInput.setThisEngine(engineInput);

        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, utilsTime, engineVoid, taskOwner, taskOwnerWithSuccess);
        void_1_unlimit = runnerVoid.getOneTask(EFakeTask.VOID_1_UNLIMIT);
        void_1_nReps_2 = runnerVoid.getOneTask(EFakeTask.VOID_1_NREPS_2);
        void_2_single_runSetter = runnerVoid.getOneTask(EFakeTask.VOID_2_SINGLE_RUNSETTER);
        void_3_nReps_1 = runnerVoid.getOneTask(EFakeTask.VOID_3_NREPS_1);
        void_4_nReps_3_runSetter = runnerVoid.getOneTask(EFakeTask.VOID_4_NREPS_3_RUNSETTER);

        runnerInput = new FakeTaskRunnerInput(fConfig, fStorage, utilsTime, engineInput, taskOwner, taskOwnerWithSuccess);
        input_1_unlimit = runnerInput.getOneTask(EFakeTask.INPUT_1_UNLIMIT);
        input_1_unlimit_runSetter = runnerInput.getOneTask(EFakeTask.INPUT_1_UNLIMIT_RUNSETTER);
        input_1_nReps_9_runSetter = runnerInput.getOneTask(EFakeTask.INPUT_1_NREPS_9_RUNSETTER);
        input_2_nReps_2 = runnerInput.getOneTask(EFakeTask.INPUT_2_NREPS_2);
        input_2_unlimit = runnerInput.getOneTask(EFakeTask.INPUT_2_UNLIMIT);
        input_2_single_runSetter = runnerInput.getOneTask(EFakeTask.INPUT_2_SINGLE_RUNSETTER);

        prepTask(fConfig, false, 0, void_1_unlimit);
        prepTask(fConfig, false, 0, 0, void_1_nReps_2);
        prepTask(fConfig, false, 0, 0, void_2_single_runSetter);
        prepTask(fConfig, false, 0, 0, void_3_nReps_1);
        prepTask(fConfig, false, 0, 0, void_4_nReps_3_runSetter);

        prepTask(fConfig, false, 0, input_1_unlimit);
        prepTask(fConfig, false, 0, input_1_unlimit_runSetter);
        prepTask(fConfig, false, 0, 0, input_1_nReps_9_runSetter);
        prepTask(fConfig, false, 0, 0, input_2_nReps_2);
        prepTask(fConfig, false, 0, input_2_unlimit);
        prepTask(fConfig, false, 0, 0, input_2_single_runSetter);

        prepTask(fConfig, false, 0, input_2_single_runSetter);

        delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        timeNewTimerTask = 10;
        timeRunTasks = 3;
        interval1 = (int) UnitTestConfig.UNIT_1;
        interval2 = interval1 * 2;
        interval3 = interval1 * 3;
        interval4 = interval1 * 4;
        waitInterval = interval1 / 20;

        nVoid1 = nVoid2 = nVoid3 = nVoid4 = 0;
        nInput1 = nInput1_rs = nInput2 = nInput3 = nInput4 = 0;
        nStartLoop = 0;
    }


    @After
    public void tearDown() {
        runnerVoid.stop();
        runnerInput.stop();
        fStorage = null;
        runnerVoid = null;
        runnerInput = null;
    }
}
