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
public class TaskRunnerFunc_RunStopTasks_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // RUN CONSTANTLY AT INTERVALS
    // ============================================================================================
    @Test
    public void c32_tasksRun_withDifferentIntervals() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // RUN ONLY QUALIFIED TASKS
    // ============================================================================================
    @Test
    public void c33_onlyActiveTasks_run() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c34_onlyTimeDueTasks_run() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c35_only_nullNReps_and_NRepsGreaterThanZero_tasksRun() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // STOP ALL TASKS ON STOP
    // ============================================================================================
    @Test
    public void c36_whenTaskRunnerStop__allTasksStopRunning() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
