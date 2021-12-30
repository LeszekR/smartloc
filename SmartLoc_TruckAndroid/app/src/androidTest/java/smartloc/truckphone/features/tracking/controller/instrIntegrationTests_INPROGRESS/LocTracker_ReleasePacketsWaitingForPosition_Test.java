package smartloc.truckphone.features.tracking.controller.instrIntegrationTests_INPROGRESS;

import org.junit.Test;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;


public class LocTracker_ReleasePacketsWaitingForPosition_Test extends InstrTestBase_LocTracker {

    // TODO 0: implement tests


    // TU PRZERWAŁEM
    // use:
    // http://robolectric.org/extending/
    // https://www.vogella.com/tutorials/Robolectric/article.html
    // https://stackoverflow.com/questions/7250086/how-does-exactly-custom-shadow-objects-work-in-robolectric


    /** DISABLE TASK "RELEASE_PACKETS_WAITING_FOR_POSITION" */
    // =============================================================================================
    @Test
    public void d02_with_hasPacketsWaitingPosition_andRELEASEPACKETSWAITING_isActive__doesntDeactivateIt() {
        locTrackerSpy.releasePacketsWaitingForPosition();
    }

    @Test
    public void d04_with_noPacketsWaitingPosition_RELEASEPACKETSWAITING_isActive__itsDeactivated_andIntervalSlowsDown() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    /** ENABLE TASK "RELEASE_PACKETS_WAITING_FOR_POSITION" */
    // =============================================================================================
    @Test
    public void f06_when_packetsWaitingPosition_scheduled_andLocTracker_killedBeforeReleasePackets_andLocTracker_created__RELEASEPACKETSWAITING_runsImmediately() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void f08_when_noPacketsWaitingPosition_scheduled_andLocTracker_killedBeforeReleasePackets_andLocTracker_created__RELEASEPACKETSWAITING_isNotEnabled() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}