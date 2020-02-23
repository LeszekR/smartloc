package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import android.location.Location;

import java.util.Iterator;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;


// =================================================================================================
/**
 * Keeps queue with <tt>Packets</tt> waiting for fresh <tt>Position</tt>.
 * <br>
 * The moment new <tt>Position</tt> comes from implementation of <tt>LocProvider</tt> -
 * <tt>SchedulerPositionedWaitingRoom</tt> calls <tt>Sender</tt> to send them immediately.
 */
@Singleton
public class SchedulerPositionedWaitingRoom {

    private final String TAG = getClass().getSimpleName();

    private SchedulerOutbox scheduler;
    private Sender sender;
    private LinkedBlockingQueue<Packet> queue = new LinkedBlockingQueue<>();


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public SchedulerPositionedWaitingRoom(
            SchedulerOutbox schedulerOutbox,
            Sender sender) {

        this.scheduler = schedulerOutbox;
        this.sender = sender;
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
     * @param location new <tt>Location</tt> from <tt>LocProvider</tt> implementation.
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
                setPosition(packet, location, increment);
                increment++;
                scheduler.schedule(packet, false);
            }
            releaseQueue.clear();
        }

        // TODO should sending Packets with Positions be sent to other thread ?
        sender.trySendScheduledPackets();
    }


    // PRIVATE
    // =============================================================================================
    /**
     * Adds new <tt>Position</tt> to each <tt>Packet</tt>,
     * <br>Makes each <tt>Position.timestamp</tt> incrementally bigger for each packet to keep
     * in the system the order of their arrival.
     * @param packet <tt>Packet</tt> waiting for new <tt>Position</tt>
     * @param location freshly received <tt>Location</tt>
     * @param increment small addition to <tt>Packet's timestamp</tt> that keeps it in order with others
     */
    private void setPosition(@NonNull Packet packet, @Nullable Location location, int increment) {
        // makes Position.timestamp incrementally bigger for each packet to keep the order of their arrival in the system
        // adds the position to each packet
        // TODO implement setPosition to enable release of Packetes waiting for Position
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "setPosition", TAG);
    }
}
