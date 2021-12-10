package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import android.location.Location;

import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import io.reactivex.Scheduler;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerUtil;

/**
 * Releases <tt>{@link PacketToServer}s</tt> waiting for fresh <tt>Location</tt>.
 * <br>
 * The moment new <tt>Location</tt> comes from implementation of <tt>LocProvider</tt> -
 * <tt>SchedulerPositionedWaitingRoom</tt> calls <tt>{@link Scheduler}</tt> to schedule them all for
 * immediate sending to server.
 */
@Singleton
public class SchedulerPositionedWaitingRoom implements ILoopTaskSuccessChecker {

    private final String TAG = getClass().getSimpleName();

    private final LocStorage locStorage;
    private final SchedulerOutbox schedulerOutbox;
    private final Sender sender;
    private final PacketToServerUtil packetToServerUtil;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public SchedulerPositionedWaitingRoom(
            @NonNull LocStorage locStorage,
            @NonNull SchedulerOutbox schedulerOutbox,
            @NonNull Sender sender,
            @NonNull PacketToServerUtil packetToServerUtil) {

        this.locStorage = locStorage;
        this.schedulerOutbox = schedulerOutbox;
        this.sender = sender;
        this.packetToServerUtil = packetToServerUtil;
    }


    // ILoopTaskSuccessChecker
    // =============================================================================================
    public boolean hasSuccess(IELoopTask id) {
        return isEmpty();
    }


    // PUBLIC
    // ==============================================================================================
    void addPacket(@NonNull PacketToServer packet) {
        // We do not want multiple position requests to be sent with the same position - one will
        // suffice all waiting people. After several quick requests only one will return.
        if (isPositionRequest(packet) && hasPositionRequestWaiting())
            return;
        locStorage.addPacketToWaitingRoom(packet);
    }

    private boolean hasPositionRequestWaiting() {
        for (PacketToServer packet : locStorage.getPacketsWaitingForPosition())
            if (isPositionRequest(packet))
                return true;
        return false;
    }

    public boolean isEmpty() {
        return locStorage.getPacketsWaitingForPosition().isEmpty();
    }

    /**
     * 1. Adds <tt>Position</tt> to each of waiting <tt>Packets</tt>.
     * <br>
     * 2. Schedules every <tt>Packet</tt> for sending. (With exception: in case <tt>Location</tt> is
     * <tt>null</tt> all <tt>singlePositionRequest PacketS</tt> will be removed - sending them makes no sense.
     * In such situation <tt>LocTracker</tt> will have scheduled <tt>EventReport.LOCATING_UNAVAILABLE</tt>.)
     * <br>
     * 3. Repeats steps 1-2 until <tt>queue</tt> is empty what guarantees scheduling all <tt>Packets</tt>
     * that arrived asynchronously while previous ones were being processed.
     * <br>
     * 4. Sends all packets immediately with <tt>Sender</tt>.
     *
     * @param location fresh <tt>Location</tt> just arrived from <tt>LocProvider</tt> implementation.
     */
    public void sendAllPackets(@Nullable Location location) {

        // Packets may be added to waiting room while we were sending previous batch.
        // If that happens then once sendAllPackets finished LocTracker will check its task
        // RELEASE_PACKETS_WAITING_FOR_POSITION's runSetter (namely SchedulerPositionedWaitingRoom),
        // for success. There will be no success there since the SchedulerPositionedWaitingRoom
        // reports it only when it is empty of waiting packets. As a result
        // RELEASE_PACKETS_WAITING_FOR_POSITION will not be disabled and will run again to
        // send newly arrived packets.

        Set<PacketToServer> packets;

        synchronized (new AtomicBoolean()) {
            packets = locStorage.getPacketsWaitingForPosition();
            locStorage.clearPacketsWaitingForPosition();
        }

        for (PacketToServer packet : packets)
            schedulePacket(packet, location);

        sender.trySendScheduledPackets();
    }

    private void schedulePacket(@NonNull PacketToServer packet, @Nullable Location location) {

        if (location != null)
            packetToServerUtil.setPositionInPacket(packet, location);

            // location is null => Packets that are created to carry position to server are thrown away
        else if (isPositionRequest(packet))
            // TODO 9: if the office users state the need for info that currently location is unavailable
            //  then create method "private PacketToServer getLocationUnavailableMsgPacket()"
            //  and schedule such packet here - possibly with full list of problems preventing
            //  locating. This message will show in the office's browser UI. Use just ordinary
            //  message packet filling it with short info and list of problems for the office
            //  to know the phone status and be able to advice the driver what to do.
            return;

        // If location is null then packet will be sent with no coords and timestamp of its creation.
        // Don't send Packets to the server here yet - you will at the end of sendAllPackets,
        // that is why tryToSendImmediately=false here.
        schedulerOutbox.schedule(packet, false);
    }

    /**
     * Checks if <code>packet</code> is of type <tt>POSITION_REPORT</tt> - which is response to
     * server <tt>singlePositionRequest</tt>.
     * <br><br>
     * If the <tt>Packet</tt> results from server's <tt>singlePositionRequest</tt> and the
     * <tt>Location</tt> is <tt>null</tt> then it makes no sense to send the packet.
     * <br>In such situation {@link MainLoop} should have scheduled
     * <tt>{@link EventReport}-{@link EEventReport#LOCATING_UNAVAILABLE}
     * informing the office that getting
     * fresh location is impossible at the moment.
     *
     * @param packet <tt>{@link PacketToServer}</tt> to check for type
     * @return <tt>true</tt>: packet that should deliver fresh <tt>{@link Position}</tt> to server
     */
    private boolean isPositionRequest(PacketToServer packet) {
        return packet.getEPacketToServer().equals(EPacketToServer.POSITION_REPORT);
    }
}
