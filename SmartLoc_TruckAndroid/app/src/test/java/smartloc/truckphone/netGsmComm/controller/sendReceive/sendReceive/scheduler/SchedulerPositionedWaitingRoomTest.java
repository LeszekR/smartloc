package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import org.junit.Ignore;
import org.junit.Test;

import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_EventReport;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBaseRobo_Schedulers;
import smartloc.truckphone.toolsForUnitTests.unitTestUtils.EUnitTestException;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SchedulerPositionedWaitingRoomTest extends UnitTestBaseRobo_Schedulers {

    // TODO 0: finish the tests

    /**
     * SUCCESS CHECKER
     */
    @Test  // READY
    public void wt01_hasSuccess() {
        assertTrue(waitingRoom.hasSuccess(ELocTask.RELEASE_PACKETS_WITH_LOCATION));

        final PacketToServerHandler_EventReport packetToServerHandler =
                (PacketToServerHandler_EventReport) packetToServerHandlerBox.get(EPacketToServer.EVENT_REPORT);
        final PacketToServer packet = packetToServerHandler.build(EEventReport.LOCATING_OFF.getSymbol());
        locStorage.addPacketToWaitingRoom(packet);

        assertFalse(waitingRoom.hasSuccess(ELocTask.RELEASE_PACKETS_WITH_LOCATION));
    }


    /**
     * ADD PACKETS
     */
    @Test  // TODO 0: make test
    public void wt01_addPacket() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test  // TODO 0: make test
    public void wt02_with_positionRequestPacket_waiting__neverAddsAnother() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test  // TODO 0: make test
    public void isEmpty() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * RELEASE PACKETS
     */
    @Test  // TODO 0: make test
    public void wt03_with_freshLocation__releases_allPackets_withTheLocation() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test  // TODO 0: make test
    public void wt04_with_nullLocation__releases_nonPositionRequestPackets_withTimestampNoCoords() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Ignore("Ingore until SchedulerPositionedWaitingRoom.schedulePacket() implements sending position-unavailable message")
    @Test  // TODO 2: make test
    public void wt05_with_nullLocation__replaces_positionRequestPackets_withEventLocationUnavailable() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test  // TODO 0: make test
    public void wt06_duringReleasingPackets__whenNewPacketIsAddedAsynchronously__itIsSentWithTheSameLocation_immediately() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * RELEASE AFTER APP KILLED AND RESTORED
     */
    @Test  // TODO 0: make test
    public void wt07_with_appJustKilled__releases__allWithReceivedLocation() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test  // TODO 0: make test
    public void wt08_with_appLongKilled__releases__positionRequestWithReceivedLocation_othersWithNullLocation() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }
}