package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.utilsForUnitTests.unitTestTools.EUnitTestException;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerIntegr_ReleasePacketsWaitingLocation_Test {

    // TODO 0: implement test

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }


    /** LOCATING AVAILABLE */
    // =============================================================================================
    @Test
    public void d02_with_locatingAvailable__LocTrackerSpeedsUpTo1s_andMainLoopRELEASEPACKETSIFTIMEOUTEXPIRED_isEnabled() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void d04_with_locatingAvailable__sendsPacketsWithNewLocation_afterMax2sec() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void d06_with_locatingAvailable_andLocProviderNeverCallsOnLocationChanged___sendsPacketsWithTimestampOnly_afterMax2sec_triggeredByMainLoopRELEASEPACKETSIFTIMEOUTEXPIRED() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /** LOCATING UNAVAILABLE */
    // =============================================================================================
    @Test
    public void f08_with_locatingUnavailable__MainLoopRELEASEPACKETSIFTIMEOUTEXPIRED_isNeverEnabled() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f10_with_locatingUnavailable_andHasFreshLocation__sendsPacketsWithTheLocation_immediately() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f12_with_locatingUnavailable_andNoFreshLocation__sendsPacketsWithTimestampOnly_immediately_andShowsDialogRestoreTracking() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }
}