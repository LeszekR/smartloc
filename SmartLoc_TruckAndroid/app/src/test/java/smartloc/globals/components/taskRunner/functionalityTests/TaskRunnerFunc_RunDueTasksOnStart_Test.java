package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.exceptions.MException;
import smartloc.unitTestTools.EUnitTestException;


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
    public void c28_whenTaskRunnerCreated__tasksWithNoStoreTime_runImmediately() {
        // TODO test with UiAutomator - turn app off => on
//        when created TaskRunner then all tasks with no storeTime run
//        when created TaskRunner then all tasks with storeTime run if time due
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    @Test
    public void c29_whenTaskRunnerCreated__storeTimeTasks_dontRunUnlessDue() {
        // TODO test with UiAutomator - turn app off => on
//        when stopped and started TaskRunner then only tasks with timeNextRun expired run   others dont
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    /** TESTED IN: {@link TaskRunnerFunc_nReps_Test#c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun} - case 3 */
//    @Test
//    public void c30_whenStopAndStart__tasksWithNoStoreTime_dontRunUnlessDue() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }

    /** TESTED IN: {@link TaskRunnerFunc_nReps_Test#c12_withOnlySomeNRepsLeft__whenTaskRunnerRestarts__onlyRemainingRepsRun} - case 3 */
//    @Test
//    public void c31_whenStopAndStart__storeTimeTasks_dontRunUnlessDue() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }
}
