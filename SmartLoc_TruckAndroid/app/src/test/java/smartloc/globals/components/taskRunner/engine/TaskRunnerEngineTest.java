package smartloc.globals.components.taskRunner.engine;

import org.junit.Before;
import org.junit.Rule;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

import androidx.test.core.app.ApplicationProvider;
import smartloc.globals.components.taskRunner.LoopTask;
import smartloc.globals.components.taskRunner.TaskRunnerStorage;
import smartloc.globals.components.taskRunner.testImplementation.FakeConfig;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwner;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskOwnerWithSuccess;
import smartloc.globals.components.taskRunner.testImplementation.FakeTaskRunnerVoid;
import smartloc.globals.utils.UtilsTime;
import smartloc.main.controller.main.mainLoop.MainLoopEngine;

import static org.mockito.Mockito.spy;

public class TaskRunnerEngineTest {

    private FakeConfig fConfig;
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
        fConfig = new FakeConfig();
        fStorage = new TaskRunnerStorage(ApplicationProvider.getApplicationContext(), "TEST_STORAGE");
        utilsTime = spy(new UtilsTime());

        runnerVoid = new FakeTaskRunnerVoid(fConfig, fStorage, utilsTime, mainLoopEngineSpy, taskOwner, taskOwnerWithSuccess);
    }
}