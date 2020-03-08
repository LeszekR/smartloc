package smartloc.truckPhone.features.tracking.controllerTest.locTrackerTest.methodTests;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;


// =================================================================================================
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerMeth_setSuccessCheckingTasks_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }


    // CHECK PACKETS WAITING FOR POSITION ON START
    // ============================================================================================
    @Test
    public void d02_with_hasPacketsWaitingPosition_RELEASEPACKETSWAITING_isActive__doesntDeactivateIt() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void d04_with_noPacketsWaitingPosition_RELEASEPACKETSWAITING_isActive__deactivatesIt() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void f06_with_hasPacketsWaitingPosition_andLocTrackerIsStarted__RELEASEPACKETSWAITING_isActivated() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void f08_with_noPacketsWaitingPosition_andLocTrackerIsStarted__RELEASEPACKETSWAITING_isNOTActivated() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // CHECK PACKETS WAITING FOR POSITION IN adjustEngineSpeed_ifShould
    // =============================================================================================
    @Test
    public void l14_adjustEngineSpeed_ifShould_whenHasPacketsWaitForPosition__enables_RELEASE_PACKETS_task() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void l15_adjustEngineSpeed_ifShould_whenHasPacketsWaitForPosition__doesntDisable_RELEASE_PACKETS_task() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void l16_adjustEngineSpeed_ifShould_whenZeroPacketsWaitForPosition__doesntEnable_RELEASE_PACKETS_task() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void l21_adjustEngineSpeed_ifShould_whenZeroPacketsWaitForPosition__disables_RELEASE_PACKETS_task() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}