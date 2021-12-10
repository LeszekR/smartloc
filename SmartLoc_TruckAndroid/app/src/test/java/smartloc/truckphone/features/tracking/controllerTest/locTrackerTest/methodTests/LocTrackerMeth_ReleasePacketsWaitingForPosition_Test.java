package smartloc.truckphone.features.tracking.controllerTest.locTrackerTest.methodTests;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.unitTestTools.EUnitTestException;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTrackerMeth_ReleasePacketsWaitingForPosition_Test {

    // TODO 0: implement test

    private final String TAG = getClass().getSimpleName();

    @Before
    public void setUp() throws Exception {
    }


    /** DISABLE RELEASE_PACKETS_WAITING_FOR_POSITION */
    // =============================================================================================
    @Test
    public void d02_with_hasPacketsWaitingPosition_andRELEASEPACKETSWAITING_isActive__doesntDeactivateIt() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void d04_with_noPacketsWaitingPosition_RELEASEPACKETSWAITING_isActive__itsDeactivated_andIntervalSlowsDown() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /** ENABLE RELEASE_PACKETS_WAITING_FOR_POSITION */
    // =============================================================================================
    @Test
    public void f06_when_packetsWaitingPosition_scheduled_andLocTracker_killedBeforeReleasePackets_andLocTracker_created__RELEASEPACKETSWAITING_runsImmediately() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f08_when_noPacketsWaitingPosition_scheduled_andLocTracker_killedBeforeReleasePackets_andLocTracker_created__RELEASEPACKETSWAITING_isNotEnabled() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }
}