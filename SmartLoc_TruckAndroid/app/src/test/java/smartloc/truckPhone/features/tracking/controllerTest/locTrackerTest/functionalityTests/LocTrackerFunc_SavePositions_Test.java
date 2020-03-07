package smartloc.truckPhone.features.tracking.controllerTest.locTrackerTest.functionalityTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.unitTestTools.EUnitTestException;


// =================================================================================================
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerFunc_SavePositions_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // SAVIG POSITIONS
    // ============================================================================================
    @Test
    public void d02_withTrackingPossible__savesPositionAtRegularInterval() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // SPEED UP TRACKING
    // ============================================================================================
    @Test
    public void f04_speedUpTracking__makesPositionSaveFast() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void f06_speedUpTracking__slowsDown_afterTimeout() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

}