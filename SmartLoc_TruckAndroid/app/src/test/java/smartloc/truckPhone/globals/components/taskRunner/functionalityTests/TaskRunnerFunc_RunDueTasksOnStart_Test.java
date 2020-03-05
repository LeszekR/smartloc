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
public class TaskRunnerFunc_RunDueTasksOnStart_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // ON CREATE AND ON START RUN IMMEDIATELY EXPIRED TIME TASKS
    // ============================================================================================
    @Test
    public void c28_whenTasrRunnerCreated__tasksWithoutSaveTime_runImmediately() {
//        when created TaskRunner then all tasks with no saveTime run
//        when created TaskRunner then all tasks with saveTime run if time due
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c29_whenTaskRunnerCreated__saveTimeTasks_dontRunUnlessDue() {
//        when stopped and started TaskRunner then only tasks with timeNextRun expired run   others dont
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c30_whenStopAndStart__TasksWithoutSaveTime_dontRunUnlessDue() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c31_whenStopAndStart__saveTimeTasks_dontRunUnlessDue() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
