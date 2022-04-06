package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestSuperclasses;

import org.junit.Before;
import org.junit.Ignore;

import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlerBox;

@Ignore("base class for others to inherit and run tests, ignore here to stop showing red during tests")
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
