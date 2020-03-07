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
public class LocTrackerMeth_StartStopSpeed_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }

    // SPEEDUPTRACKING()
    // ============================================================================================
    @Test
    public void d02_speedUpTracking__speedsUpSavingPosition() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // SLOWDOWNTRACKING()
    // ============================================================================================
    @Test
    public void f04_slowDownTracking__slowsDownSavingPosition() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // STARTTASKLOOP() - STOPTASKLOOP()
    // ============================================================================================
    @Test
    public void h06_stopTaskLoop__stopsBothLocProviders() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h08_startTaskLoop__whenGPSAvailable__startsLocProviderGPS() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h10_startLoop__whenGPSUnavailable__startsLocProviderNET() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}