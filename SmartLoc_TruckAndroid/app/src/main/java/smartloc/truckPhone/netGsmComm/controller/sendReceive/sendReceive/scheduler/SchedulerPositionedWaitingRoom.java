package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import android.location.Location;

import java.util.Iterator;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;


// =================================================================================================
/**
 * Holds queue with <tt>Packets</tt> waiting for fresh <tt>Location</tt>.
 * <br>
 * The moment new <tt>Location</tt> comes from implementation of <tt>LocProvider</tt> -
 * <tt>SchedulerPositionedWaitingRoom</tt> calls <tt>Scheduler</tt> to schedule them all for
 * immediate sending to server.
 */
@Singleton
public class SchedulerPositionedWaitingRoom {

    private final String TAG = getClass().getSimpleName();

    private SchedulerOutbox schedulerOutbox;
    private Sender sender;
    private PacketUtil packetUtil;
    private LinkedBlockingQueue<Packet> queue = new LinkedBlockingQueue<>();


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public SchedulerPositionedWaitingRoom(
            @NonNull SchedulerOutbox schedulerOutbox,
            @NonNull Sender sender,
            @NonNull PacketUtil packetUtil) {

        this.schedulerOutbox = schedulerOutbox;
        this.sender = sender;
        this.packetUtil = packetUtil;

        // TODO
        //  1. Add storage for packets waiting for position.
        //  2. Restore them at app restart in case app stopped before location came here.
        //  3. Probably some of the waiting packets should still be sent and some may be discarded -
        //  define that too.
    }


    // PUBLIC
    // =============================================================================================
    public void addPacket(@NonNull Packet packet) {
        queue.offer(packet);
    }

    //----------------------------------------------------------------------------------------------
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    //----------------------------------------------------------------------------------------------
    /**
     * 1. Adds <tt>Position</tt> to each of waiting <tt>Packets</tt>.
     * <br>
     * 2. Each consecutive <tt>Packet</tt> int the queue gets incrementally bigger timestamp to
     * keep in the system original order the <tt>Packets</tt> were scheduled in.
     * <br>
     * 3. Schedules every <tt>Packet</tt> for sending.
     * <br>
     * 4. Repeats steps 1-3 until <tt>queue</tt> is empty what guarantees scheduling all <tt>Packets</tt>
     * that arrived asynchronously while previous ones were being processed.
     * <br>
     * 5. Sends all packets immediately with <tt>Sender</tt>.
     * @param location fresh <tt>Location</tt> just arrived from <tt>LocProvider</tt> implementation.
     */
    public void scheduleAllPackets(@Nullable Location location) {

        if (queue.isEmpty())
            return;

        LinkedBlockingQueue<Packet> releaseQueue = new LinkedBlockingQueue<>();
        Iterator<Packet> iterator;
        Packet packet;
        int increment = 0;

        while (!queue.isEmpty()) {

            synchronized (new AtomicBoolean()) {
                queue.drainTo(releaseQueue);
            }

            iterator = releaseQueue.iterator();

            while (iterator.hasNext()) {
                packet = iterator.next();
                packetUtil.setPositionInPacket(packet, location); //, increment++);
                schedulerOutbox.schedule(packet, false);  // don't send here yet - you will at the end here
            }
            releaseQueue.clear();
        }

        // TODO move sending Packets with Positions to other thread ?
        sender.trySendScheduledPackets();
    }
}
