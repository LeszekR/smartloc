package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.exceptions.MException;
import smartloc.unitTestTools.EUnitTestException;


public class TaskRunnerFunc_selfSetNextRun_Test extends TaskRunnerFunc {

    // SELFSETNEXTRUN + NREPS TASKS KEEP RUNNING AFTER FAILURE
    // ============================================================================================
    @Test
    public void c37_taskWith_selfSetNextRun_andNReps__keepsRunningAfterFailure() {
        // TODO TU PRZERWAŁEM
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c38_taskWith_selfSetNextRun_andNReps__stopsAfterSuccess() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
