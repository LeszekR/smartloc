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
public class TaskRunnerFunc_ForceRestart_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // FORCE RESTART
    // ============================================================================================
    @Test
    public void c04_activeTask__whenEnabledWithNReps_andNoForceRestart__doesntChangeNReps_onlyFinishesPrevSetOfReps() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c05_activeTask__whenEnabledWithNReps_andForceRestart__changesNReps() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c06_activeTask__whenEnabledWithForceRestart__restartsEngine() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
