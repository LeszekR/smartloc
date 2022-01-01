package smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestSuperclasses;

import org.junit.Before;

import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlerBox;

public class UnitTestBaseRobo_Schedulers extends UnitTestBaseRobo {

    protected SchedulerPositionedWaitingRoom waitingRoom;
    protected PacketToServerHandlerBox packetToServerHandlerBox;

    @Before
    public void setUp() {
        super.setUp();
        waitingRoom = appGraph.schedulerPositionWaitingRoom();
        packetToServerHandlerBox = appGraph.packetToServerHandlerBox();

        locStorage.clearPacketsWaitingForPosition();
    }
}
