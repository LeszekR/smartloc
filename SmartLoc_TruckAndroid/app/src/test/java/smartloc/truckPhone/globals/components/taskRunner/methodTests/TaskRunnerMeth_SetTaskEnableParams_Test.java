package smartloc.truckPhone.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;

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
    // =============================================================================================
    @Test
    public void g16_setTaskInterval__changesLoopTaskInterval_andAdjustsInterval() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // SET TASK ACTIVE
    // =============================================================================================
    @Test
    public void o40_setTaskActive__whenTaskRunnerRunning__inactiveTask_startsRunning() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void o41_setTaskActive__whenTaskRunnerRunning__activeTask_keepsRunning() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}