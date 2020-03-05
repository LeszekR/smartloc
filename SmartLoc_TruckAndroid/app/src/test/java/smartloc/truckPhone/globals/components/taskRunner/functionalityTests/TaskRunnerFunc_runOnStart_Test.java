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
public class TaskRunnerFunc_runOnStart_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // RUN INSTANTLY IF RUNONSTART
    // ============================================================================================
    @Test
    public void c07_runOnStart_withNoForceRestart__doesntRunTaskInstantly() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c08_runOnStart_withForceRestart__runsTaskInstantly() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c09_withVoid_enabledWithRunOnStart__runsImmediately() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c10_withNotVoid__enabledWithRunOnStart__runsMaxAfter2S_andWithNewValue() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
