package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.exceptions.MException;
import smartloc.unitTestTools.EUnitTestException;


public class TaskRunnerFunc_AdjustRestart_Test extends TaskRunnerFunc {


    // SAVE RESOURCES - ONLY ADJUST INTERVAL WHEN NECESSARY, ONLY RESTART WHEN NECESSARY
    // ============================================================================================
    @Test
    public void c20_whenNewIntervalSame__adjustEngineSpeed__intervalIsNotChanged() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c22_whenEnable_andNewIntervalDifferentFromOld__thenIntervalIsAdjusted() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c23_whenDisable_andNewIntervalDifferentFromOld__thenIntervalIsAdjusted() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c24_when_IntervalUnchanged__then_adjustEngineSpeed_doesntCallRestart() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c25_intervalIsDefinedOnlyBy_active_andGreaterThanZeroNReps_tasks() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
