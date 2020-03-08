package smartloc.truckPhone.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_runAllTasks_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }

    // RUNALLTASKS()
    // =============================================================================================
    @Test
    public void j04_runAllTasks__whenVoid__runsAllTasks() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j05_runAllTasks__whenNotVoid__runsAllTasks_withReceivedInputValue() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j06_runAllTasks__runsOnlyTasks_thatQualifyForRunning_andSkipsAllTheRest() {
        // should skip tasks that are not active
        // should skip tasks that have nReps and nReps==0
        // should skip all tasks that have timeNextruns and it is not due yet
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j07_runAllTasks__runsTasksAtDifferent_individuallySet_intervals() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j08_runAllTasks__whenTaskHasNReps_andGotDownToZeroReps__theTaskIsDisabled_andIntervalIsAdjusted() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j09_runAllTasks__ifTaskHasStoreTime__nextTimeRun_isSavedInStorage() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j10_runAllTasks__runsTasks_inOrderOfAddingTasks() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);

    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j12_for_impreciseClock__with_taskDue_10MsAfterNow__runsTheTask() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}