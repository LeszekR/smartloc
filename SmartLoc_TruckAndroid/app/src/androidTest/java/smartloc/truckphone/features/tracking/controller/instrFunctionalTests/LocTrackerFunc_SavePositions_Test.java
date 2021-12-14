package smartloc.truckphone.features.tracking.controller.instrFunctionalTests;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.utilsForUnitTests.unitTestTools.EUnitTestException;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerFunc_SavePositions_Test {

    // TODO 2: implement test

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    // SAVING POSITIONS
    // =============================================================================================
    @Test
    public void d02_withTrackingPossible__savesPositionAtRegularInterval() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    // SPEED UP TRACKING
    // =============================================================================================
    @Test
    public void f04_speedUpTracking__makesPositionSaveFast() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void f06_speedUpTracking__slowsDown_afterTimeout() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

}