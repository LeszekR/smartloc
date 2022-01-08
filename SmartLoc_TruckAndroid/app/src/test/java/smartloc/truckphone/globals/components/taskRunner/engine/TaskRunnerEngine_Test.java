package smartloc.truckphone.globals.components.taskRunner.engine;

import org.junit.Before;
import org.junit.Rule;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestConfig;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskOwner;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskOwnerWithSuccess;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner.FakeTaskRunnerVoid;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;

import static org.mockito.Mockito.spy;

public class TaskRunnerEngine_Test {

    private UnitTestConfig fConfig;
    private TaskRunnerStorage fStorage;

    private FakeTaskRunnerVoid runnerVoid;
    private LoopTask void_1;

    @Spy private UtilsTime utilsTime;
    @Spy private MainLoopEngine mainLoopEngineSpy;
    @Spy private FakeTaskOwner taskOwner;
    @Spy private FakeTaskOwnerWithSuccess taskOwnerWithSuccess;

    @Captor private ArgumentCaptor<Integer> captor;

    @Rule
    public MockitoRule mockitoRule = MockitoJUnit.rule();


    // ==============================================================================================
    @Before
    public void setUp() throws Exception {
        fConfig = new UnitTestConfig();
        fStorage = new TaskRunnerStorage(ApplicationProvider.getApplicationContext(), "TEST_STORAGE");
        utilsTime = spy(new UtilsTime());

        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, utilsTime, mainLoopEngineSpy, taskOwner, taskOwnerWithSuccess);
    }
}