package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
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

import static org.mockito.Mockito.spy;
import static smartloc.unitTestTools.TestUtils.prepTask;

@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class TaskRunnerFunc {

    protected final String TAG = getClass().getSimpleName();


    protected FakeConfig fConfig;
    protected StorageBase fStorage;

    protected FakeTaskRunnerVoid runnerVoid;
    protected LoopTask void_1;
    protected LoopTask void_3_nReps_1_storeTime;
    protected LoopTask void_4_nReps_3_storeTime_runSetter;

    protected FakeTaskRunnerInput runnerInput;
    LoopTask input_1_nReps_2;
    LoopTask input_1_runSetter;
    LoopTask input_2;
    LoopTask input_3_storeTime_runSetter;

    @Spy protected UtilsTime utilsTime;
    @Spy protected FakeTaskRunnerEngineVoid engineVoid;
    @Spy protected FakeTaskRunnerEngineInput engineInput;
    @Spy protected FakeTaskOwner taskOwner;
    @Spy protected FakeTaskOwnerWithSuccess taskOwnerWithSuccess;
    @Captor protected ArgumentCaptor<Integer> acInteger;
    @Captor protected ArgumentCaptor<ProblemArr> acProblemArr;

    @Rule public MockitoRule mockitoRule = MockitoJUnit.rule();

    protected int delayInstant;
    protected int timeNewTimerTask;
    protected int timeRestartEngine;
    protected int timeRunTasks;
    protected int interval1, interval3, interval4, waitInterval;
    protected WaitingThread waitingThread_SHORT, waitingThread_MID, waitingThread_MID_2, waitingThread_LONG;
    protected int timeoutMs_SHORT, timeoutMs_MID, timeoutMs_MID_2, timeoutMs_LONG;
    protected int nVoid1, nVoid3, nVoid4, nStartLoop;


    // =============================================================================================
    @Before
    public void setUp() {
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

        prepTask(false, null, 0, FakeConfig.UNIT_4, void_4_nReps_3_storeTime_runSetter);
        taskOwnerWithSuccess.getShouldRunMap().put(EFakeTask.VOID_4_NREPS_3_STORETIME_RUNSETTER, false);
//        // Necessary for the fakeTaskOwnerWithSuccess not to throw when asked if void_4 should stop
//        taskOwnerWithSuccess.getShouldRunMap().put(void_4_nReps_3_storeTime_runSetter.id, true);

        delayInstant = (int) fConfig.DELAY_INSTANT_RUN_ONCE;
        timeNewTimerTask = 10;
        timeRestartEngine = timeNewTimerTask + delayInstant;
        timeRunTasks = 5;
        interval1 = (int) FakeConfig.UNIT_1;
        interval3 = interval1 * 3;
        interval4 = interval1 * 4;
        waitInterval = interval1 / 10;

        nVoid1 = 0;
        nVoid3 = 0;
        nVoid4 = 0;
        nStartLoop = 0;
    }


    @After
    public void tearDown() {
        fStorage = null;
        runnerVoid = null;
        runnerInput = null;
    }
}
