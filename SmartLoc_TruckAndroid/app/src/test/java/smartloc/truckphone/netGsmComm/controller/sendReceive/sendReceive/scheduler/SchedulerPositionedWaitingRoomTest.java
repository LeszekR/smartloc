package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import org.junit.Test;

import smartloc.truckphone.features.tracking.controller.ELocTask;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_EventReport;
import smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestSuperclasses.UnitTestBaseRobo_Schedulers;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SchedulerPositionedWaitingRoomTest extends UnitTestBaseRobo_Schedulers {

    // TODO 0: finish the tests

    @Test
    public void hasSuccess() {
        assertTrue(waitingRoom.hasSuccess(ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION));

        final PacketToServerHandler_EventReport packetToServerHandler =
                (PacketToServerHandler_EventReport) packetToServerHandlerBox.get(EPacketToServer.EVENT_REPORT);
        final PacketToServer packet = packetToServerHandler.build(EEventReport.LOCATING_OFF.getSymbol());
        locStorage.addPacketToWaitingRoom(packet);

        assertFalse(waitingRoom.hasSuccess(ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION));
    }

    @Test
    public void addPacket() {
    }

    @Test
    public void isEmpty() {
    }

    @Test
    public void sendAllPackets() {
    }
}