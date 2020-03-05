package smartloc.truckPhone.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_SetTaskNextRun_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // =============================================================================================
    @Test
    public void o45_taskWithSelfSetNextRun__whenDoesntSetTaskNetRun__doesntChange_NReps_norTimeNext() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void o46_taskWithSelfSetNextRun__whenSetsTaskNextRun__changes_NReps_andTimeNext_andEventuallyStops() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void o47_taskWithoutSelfSetNextRun_andNRepsOne__stopsAfterRun() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}