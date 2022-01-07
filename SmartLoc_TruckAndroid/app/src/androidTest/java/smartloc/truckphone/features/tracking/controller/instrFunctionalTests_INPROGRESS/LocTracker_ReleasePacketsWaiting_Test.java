package smartloc.truckphone.features.tracking.controller.instrFunctionalTests_INPROGRESS;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_LocTracker;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.EInstrTestException;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LocTracker_ReleasePacketsWaiting_Test extends InstrTestBase_LocTracker {

    // TODO 0: implement tests

    @Test
    public void b02_when_packetsWaiting_andAppStops__allPackets_areReleasedImmediately() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void b04_when_trackingOn_andPacketsWaiting__when_trackingStopped__packetsAreReleased_immediately_withLastGoodLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void b06_when_trackingOff_andPacketWithPositionScheduled__packetIsReleased_immediately_withNullLocation() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}