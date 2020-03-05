package smartloc.truckPhone.globals.components.taskRunner.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TaskRunnerMeth_UnFinishedTasks_Test {

    private final String TAG = getClass().getSimpleName();


    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }



    // ENABLE-DISABLE UNFINISHED TASKS
    // =============================================================================================
    @Test
    public void l14_enableUnfinishedTasks_whenHasPacketsWaitForPosition__enables_RELEASE_PACKETS_task() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void l16_enableUnfinishedTasks_whenZeroPacketsWaitForPosition__doesntEnable_RELEASE_PACKETS_task() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void l20_disableFinishedTasks_whenHasPacketsWaitForPosition__doesntDisable_RELEASE_PACKETS_task() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void l21_disableFinishedTasks_whenZeroPacketsWaitForPosition__disables_RELEASE_PACKETS_task() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}