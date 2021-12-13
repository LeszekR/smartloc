package smartloc.truckphone.features.tracking.controllerTest.locTrackerTest.integrationTests_UNIMPLEMENTED;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.unitTestImplementations.unitTestSuperclasses.UnitTestBaseRobo_LocTracker;
import smartloc.truckphone.unitTestTools.EUnitTestException;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerIntegr_StartStopSpeed_Test extends UnitTestBaseRobo_LocTracker {

    private final String TAG = getClass().getSimpleName();


    /** SAVING POSITIONS */
    // =============================================================================================
    @Test
    public void d01_withTrackingPossible__savesPositionAtRegularInterval() {
        long interval = fConfig.INTERVAL_TRACKING_IMMEDIATE;
    }

    /** SPEEDUPTRACKING() */
    // =============================================================================================
    @Test
    public void d02_speedUpTracking__speedsUpSavingPosition() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /** SLOWDOWNTRACKING() */
    // =============================================================================================
    @Test
    public void f04_slowDownTracking__slowsDownSavingPosition() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /** STARTTASKLOOP() - STOPTASKLOOP() */
    // =============================================================================================
    @Test
    public void h06_stopTaskLoop__stopsBothLocProviders() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void h08_startTaskLoop__whenGPSAvailable__startsLocProviderGPS() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    @Test
    public void h10_startLoop__whenGPSUnavailable__startsLocProviderNET() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }
}