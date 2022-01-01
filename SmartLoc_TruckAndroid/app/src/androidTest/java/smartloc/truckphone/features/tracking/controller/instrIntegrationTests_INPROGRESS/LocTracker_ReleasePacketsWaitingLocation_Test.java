package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTracker_ReleasePacketsWaitingLocation_Test extends InstrTestBase_LocTracker {

    // TODO 0: implement tests

    /** LOCATING AVAILABLE */
    // =============================================================================================
    @Test
    public void d02_with_locatingAvailable__LocTrackerSpeedsUpTo1s_andMainLoopRELEASEPACKETSIFTIMEOUTEXPIRED_isEnabled() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void d04_with_locatingAvailable__sendsPacketsWithNewLocation_afterMax2sec() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void d06_with_locatingAvailable_andLocReceiverNeverCallsOnLocationChanged___sendsPacketsWithTimestampOnly_afterMax2sec_triggeredByMainLoopRELEASEPACKETSIFTIMEOUTEXPIRED() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /** LOCATING UNAVAILABLE */
    // =============================================================================================
    @Test
    public void f08_with_locatingUnavailable__MainLoopRELEASEPACKETSIFTIMEOUTEXPIRED_isNeverEnabled() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f10_with_locatingUnavailable_andHasFreshLocation__sendsPacketsWithTheLocation_immediately() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f12_with_locatingUnavailable_andNoFreshLocation__sendsPacketsWithTimestampOnly_immediately_andShowsDialogRestoreTracking() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}