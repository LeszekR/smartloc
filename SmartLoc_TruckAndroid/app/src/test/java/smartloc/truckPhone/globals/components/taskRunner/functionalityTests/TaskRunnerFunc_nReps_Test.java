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
public class TaskRunnerFunc_nReps_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // TASK WITH NREPS RUNS ONLY NREPS
    // ============================================================================================
    @Test
    public void c11_afterNReps__taskDeactivates() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c13_withOnlySomeNRepsLeft__whenTaskRunnerCreated__onlyRemainingRepsRun_() {
        // TODO implement : notCreatedYet:StoreReps
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c14_taskWithNReps1__runsOnlyOnce_andDisablesItself() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
