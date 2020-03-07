package smartloc.truckPhone.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_adjustInterval_Test {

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
    public void k10__setsIntervalToMinimalOf_onlyTasksWhoShouldRun_andIgnoresTheRest() {
        // takes to calculation tasks which are active
        // ignores tasks which are not active
        // takes to calculation tasks which have no nReps
        // takes to calculation tasks which have nReps and nReps > 0
        // ignores tasks which have nReps and nReps  = 0
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void k11_adjustInterval__ifNewIntervalSameAsOld__doesNothing() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void k12__ifNewIntervalDifferent_andNoProblemsPreventingRun__callsEngineRestart_withNullProblems() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void k13_ifNewIntervalDifferent_andHasProblemsPreventingRun__callsEngineRestart_withThoseProblems() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // ENABLE-DISABLE TASKS DEPENDANT ON SUCCESS
    // =============================================================================================
    @Test
    public void h30_adjustInterval__callsSetSuccessDependantTasks() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h32_whenSuccesDependantTask_notActive_andShouldRun__enablesTheTask_andAdjustsInterval() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h34_whenSuccesDependantTask_active_andShouldRun__doesntDisableTheTask_andDoesntAdjustInterval() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h36_whenSuccesDependantTask_notActive_andFinished__doesntEnableTheTask_andDoesntAdjustInterval() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h38_whenSuccesDependantTask_active_andFinished__disablesTheTask_andAdjustsInterval() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}