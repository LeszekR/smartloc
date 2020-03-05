package smartloc.truckPhone.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_AdjustInterval_Test {

    private final String TAG = getClass().getSimpleName();


    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // ADJUSTINTERVAL()
    // =============================================================================================
    @Test
    public void l10_adjustInterval__callsDisableFinishedTasks() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void k11_adjustInterval__setsIntervalToMinimalOf_onlyTasksWhoShouldRun_andIgnoresTheRest() {
        // takes to calculation tasks which are active
        // ignores tasks which are not active
        // takes to calculation tasks which have no nReps
        // takes to calculation tasks which have nReps and nReps > 0
        // ignores tasks which have nReps and nReps  = 0
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void k12_adjustInterval__ifNewIntervalDifferent_andNoProblemsPreventingRun__callsEngineRestart_withNullProblems() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void k13_adjustInterval__ifNewIntervalDifferent_andHasProblemsPreventingRun__callsEngineRestart_withThoseProblems() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}