package smartloc.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.exceptions.MException;
import smartloc.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_SetTaskEnableParams_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }

    // SET TASK INTERVAL()
    // ==============================================================================================
    //
    /** TESTED IN: {@link smartloc.globals.components.taskRunner.functionalityTests.TaskRunnerFunc_selfSetNextRun_Test#a03_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure()} */
//    @Test
//    public void g16_setTaskInterval__changesLoopTaskInterval_andAdjustsInterval() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }


    // SET TASK ACTIVE
    // ==============================================================================================
    @Test
    public void o40_setTaskActive__whenTaskRunnerRunning__inactiveTask_startsRunning() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    @Test
    public void o41_setTaskActive__whenTaskRunnerRunning__activeTask_keepsRunning() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}