package smartloc.truckphone.features.tracking.controller.instrFunctionalTests;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTracker_SavePositions_Test extends InstrTestBase_LocTracker {

    // TODO 0: implement tests

    // SAVING POSITIONS
    // =============================================================================================
    @Test
    public void d02_withTrackingPossible__savesPositionAtRegularInterval() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    // SPEED UP TRACKING
    // =============================================================================================
    @Test
    public void f04_speedUpTracking__makesPositionSaveFast() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f06_speedUpTracking__slowsDown_afterPrestetTime() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f08_speedUpTracking__slowsDown_afterTimeout() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}