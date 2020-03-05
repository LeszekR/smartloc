package smartloc.truckPhone.globals.components.taskRunner.functionalityTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;


// =================================================================================================
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerFunc_selfSetNextRun_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // SELFSETNEXTRUN + NREPS TASKS KEEP RUNNING AFTER FAILURE
    // ============================================================================================
    @Test
    public void c37_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c38_taskWith_selfSetNextRun_andNReps__stopsAfterSuccess() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
