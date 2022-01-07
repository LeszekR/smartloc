package smartloc.truckphone.features.tracking.controller.instrFunctionalTests_INPROGRESS;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTracker_SavePositions_Test extends InstrTestBase_LocTracker {

    // TODO 0: implement tests

    /** SAVING POSITIONS */
    // =============================================================================================
    @Test
    public void d02_withTrackingPossible__savesPositionAtRegularInterval() {
        // TODO 3: only implement this test WHEN THE WHOLE APP IS IMPLEMENTED - integration tests
        //  of LocTracker should be all ready, this is to test full app functionality of saving positions
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /** SPEED UP TRACKING */
    // =============================================================================================
    @Test
    public void f04_speedUpTracking__makesPositionSaveFast() {
        // TODO 3: only implement this test WHEN THE WHOLE APP IS IMPLEMENTED - integration tests
        //  of LocTracker should be all ready, this is to test full app functionality of saving positions
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f06_speedUpTracking__slowsDown_afterPresetTime() {
        // TODO 3: only implement this test WHEN THE WHOLE APP IS IMPLEMENTED - integration tests
        //  of LocTracker should be all ready, this is to test full app functionality of saving positions
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f08_speedUpTracking__slowsDown_afterTimeout() {
        // TODO 3: only implement this test WHEN THE WHOLE APP IS IMPLEMENTED - integration tests
        //  of LocTracker should be all ready, this is to test full app functionality of saving positions
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}