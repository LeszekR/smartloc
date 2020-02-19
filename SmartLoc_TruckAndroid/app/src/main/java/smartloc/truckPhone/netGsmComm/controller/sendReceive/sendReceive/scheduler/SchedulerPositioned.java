package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;

/**
 * Schedules <tt>Packets</tt> that need to get fresh <tt>Position</tt> before being sent.
 * <br><br>
 * First puts <tt>Packets</tt> in waiting queue, then activates <tt>LocTracker</tt> task
 * which will get fresh position immediately and release the packets, now complete,
 * to <tt>SchedulerOutbox</tt>.
 * <br><br>
 * Clients: <tt>Messages</tt>, <tt>EventReport</tt>, <tt>Receiver</tt>.
 */
@Singleton
public class SchedulerPositioned {

    private final String TAG = getClass().getSimpleName();

    private LocTracker locTracker;
    private SchedulerPositionedWaitingRoom waitingRoom;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public SchedulerPositioned(
            LocTracker locTracker,
            SchedulerPositionedWaitingRoom waitingRoom) {

        this.locTracker = locTracker;
        this.waitingRoom = waitingRoom;
    }


    // PUBLIC
    // =============================================================================================
    public void scheduleWithPosition(Packet packet) {
        waitingRoom.addPacket(packet);
        locTracker.runTaskWithFreshLoc();
    }
}
