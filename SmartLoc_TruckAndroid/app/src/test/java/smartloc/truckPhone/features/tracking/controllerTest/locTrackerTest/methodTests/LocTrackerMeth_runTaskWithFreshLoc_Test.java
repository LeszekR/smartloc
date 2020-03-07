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
public class LocTrackerMeth_runTaskWithFreshLoc_Test {

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }



    // SEND PACKETS WITH FRESH POSITION WHENEVER POSSIBLE
    // ============================================================================================    @Test
    @Test
    public void d02_with_trackingON_hasFreshLocation__sendsPacketsWithTheLocation() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void d04_with_trackingON_NOFreshLocation_andCanGetNewOne__afterMax2s_sendsPacketsWithNewLocation() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // WAIT FOR THE USER TO SOLVE PROBLEMS BEFORE SENDING NULL POSITION
    // ============================================================================================    @Test
    @Test
    public void f06_with_trackingOFF_hasPositionRequest__callsInfo_askTrackingUpdateStatus() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void f08_with_trackingON_hasNoFreshLocation_cantGetNew__callsInfo_askTrackingUpdateStatus() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // KEEP TRYING TO GET FRESH LOCATION IF - BEFORE IT CAME - TRACKING WAS STOPPED - AND RESTARTED
    // ============================================================================================    @Test
    @Test
    public void h10_with_askedUserForTracking__LocTracker_callsRunTaskWithFreshLoc_every2s() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h12_with_askedUserForTracking__MainLoop_callsRunTaskWithFreshLoc_after15s_every15s() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h14_with_askedUserForTracking__when_trackingTurnedOff__callsRunTaskWithFreshLoc_every15s() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h16_with_askedUserForTracking__when_trackingTurnedOffAndOn__callsRunTaskWithFreshLoc_within15s() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void h18_with_askedUserForTracking_andLessThan5MinTrackingEnabled__sendsPacketsWithFreshLocation_within2s() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // SEND WITH NULL POSITION IF GETTING FRESH ONE QUICKLY ENOUGH IS IMPOSSIBLE
    // ============================================================================================    @Test
    @Test
    public void j20_with_trackingOFF_NOPositionRequest__sendsPacketsWithNullLocation_immediately() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j22_with_askedUserForTracking_and5MinPassed__sendsPacketsWithNullLocation() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }

    // ---------------------------------------------------------------------------------------------
    @Test
    public void j24_with_askedUserForTracking_andTrackingTurnedOff_5MinPassed_trackingON__sendsAllWaitingPackets_withNullLocation_withiin15S() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }


    // DUMP SINGLE-POSITION PACKETS IF CAN'T GET FRESH LOCATION NOW
    // ============================================================================================    @Test
    public void l26_with_isSendingWithNullLocation__singlePositionRequestPackets_areDumped() {
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}