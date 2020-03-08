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
public class TaskRunnerFunc_AdjustRestart_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // SAVE RESOURCES - ONLY ADJUST INTERVAL WHEN NECESSARY, ONLY RESTART WHEN NECESSARY
    // ============================================================================================
    @Test
    public void c20_whenNewIntervalSame__adjustEngineSpeed_ifShould__intervalIsNotChanged() {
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
    public void c24_whenIntervalUnchanged__thenadjustEngineSpeed_ifShouldDoesntCallRestart() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c25_intervalIsDefinedOnlyBy_active_andGreaterThanZeroNReps_tasks() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
