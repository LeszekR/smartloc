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
public class TaskRunnerFunc_SetTaskEnableParams_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // SET TASK PARAMS
    // ============================================================================================
    @Test
    public void c15_whenSetTaskInterval__taskIntervalIsChanged() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c16_activateTask__doesNotCalladjustEngineSpeed_ifShould() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c17_activateTask__makesTaskActive() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
