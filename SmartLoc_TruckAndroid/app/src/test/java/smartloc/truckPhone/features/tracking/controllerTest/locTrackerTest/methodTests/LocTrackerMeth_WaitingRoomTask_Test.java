package smartloc.truckPhone.features.tracking.controllerTest.locTrackerTest.methodTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;


// =================================================================================================
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerMeth_WaitingRoomTask_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // disableFinishedTasks()
    // =============================================================================================
    @Test
    public void d02_with_hasPacketsWaitingPosition_RELEASE_PACKETS_WAITING_isActive__doesntDeactivateIt() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void d04_with_noPacketsWaitingPosition_RELEASE_PACKETS_WAITING_isActive__deactivatesIt() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // enableFinishedTasks()
    // =============================================================================================
    @Test
    public void f06_with_hasPacketsWaitingForPosition_andLocTrackerIsStarted__RELEASE_PACKETS_WAITING_isActivated() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void f08_with_noPacketsWaitingForPosition_andLocTrackerIsStarted__RELEASE_PACKETS_WAITING_isNOTActivated() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}