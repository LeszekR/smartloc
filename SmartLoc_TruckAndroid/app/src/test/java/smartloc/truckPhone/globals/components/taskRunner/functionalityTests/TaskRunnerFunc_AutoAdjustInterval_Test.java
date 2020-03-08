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
public class TaskRunnerFunc_AutoadjustEngineSpeed_ifShould_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // INTERVAL ADJUSTS AUTOMATICALLY
    // ============================================================================================
    @Test
    public void c26_whenNRepsTask_GetsDownToZero__adjustEngineSpeed_ifShouldIsCalled() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c27_whenSelfSetNextRunTask_turnsItselfOff__adjustEngineSpeed_ifShouldIsCalled() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
