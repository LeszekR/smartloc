package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import android.graphics.Bitmap;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.features.messages.controller.Messages;
import smartloc.truckPhone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.info.infoForServer.EEventReport;
import smartloc.truckPhone.info.infoForServer.EventReport;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.controller.main.mainTaskRunner.MainTaskRunner;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Receiver;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Message;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_ConfirmMessageReception;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_ConfirmMessageView;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_EventReport;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Message;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_MessageWithImage;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_PositionReport;

/**
 * Schedules <tt>{@link Packet}</tt>s that need to get fresh <tt>{@link Position}</tt> before being sent.
 * <br><br>
 * First puts <tt>Packets</tt> in <tt>{@link LocStorage}</tt>, then activates <tt>{@link LocTracker}</tt>
 * task which will get fresh position immediately and release the packets, now complete,
 * to <tt>{@link SchedulerOutbox}</tt>.
 * <br>_________________________________________________________________________________________<br>
 * <br>
 * <tt>LocTracker</tt> activates the task in its <tt>runTaskWithFreshLoc()</tt> running the following steps:
 * <br><br>If <tt>LocTracker</tt> has fresh enough <tt>Location</tt> - then runs the
 * <tt>LoopTask.callback</tt> using this location.
 * <p><br>
 * If <tt>LocTracker</tt> has no fresh <tt>Location</tt> but can get one now:
 * <br>1. enables <tt>RELEASE_PACKETS_WITH_POSITION</tt>
 * task
 * <br>2. speeds up <tt>LocProvider</tt> to get the new location as soon as possible,
 * <br>3. the moment fresh <tt>Location</tt> is delivered by the <tt>LocProvider</tt> it calls
 * <tt>runAllTasks</tt> => which will call <tt>RELEASE_PACKETS_WITH_POSITION.callback</tt>
 * => which will set <tt>Location</tt> in every task waiting in <tt>SchedulerPositionedWaitingRoom</tt>
 * for fresh location and then call <tt>Sender</tt> to try and them all immediately.
 * <p><br>
 *     If this is not the first call and timeout of waiting for fresh location expired
 * (the timeout is set in <tt>{@link Config}.TRACK_WAIT_FOR_FRESH_LOC_MAX_DURATION</tt>)
 * and getting fresh location is still impossible - calls the <tt>LoopTask.callback</tt>
 * with <tt>Location = null</tt>.
 * <p><br>
 * If timeout has not run yet - does nothing (<tt>runTaskWithFreshLoc()</tt> will be called again by
 * <tt>{@link MainTaskRunner}</tt>).
 * <p><br>
 * Finally if it is the first call and the above conditions were not fulfilled - activates
 * waiting for fresh location by setting timeout in <tt>{@link LocStorage}</tt> and activating
 * <tt>{@link MainTaskRunner}.RELEASE_PACKETS_IF_LOCATING_RESTORED</tt> task.
 * <br><br>
 * Clients: <tt>{@link Messages}</tt>, <tt>{@link EventReport}</tt>, <tt>{@link Receiver}</tt>.
 */
@Singleton
public class SchedulerPositioned {

    private final String TAG = getClass().getSimpleName();

    private LocTracker locTracker;
    private SchedulerPositionedWaitingRoom waitingRoom;
    private PacketToServerHandler_Activate packetToServerHandler_Activate;
    private PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception;
    private PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView;
    private PacketToServerHandler_EventReport packetToServerHandler_EventReport;
    private PacketToServerHandler_Message packetToServerHandler_Message;
    private PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage;
    private PacketToServerHandler_PositionReport packetToServerHandler_PositionReport;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public SchedulerPositioned(
            @NonNull LocTracker locTracker,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull PacketToServerHandler_Activate packetToServerHandler_Activate,
            @NonNull PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception,
            @NonNull PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView,
            @NonNull PacketToServerHandler_EventReport packetToServerHandler_EventReport,
            @NonNull PacketToServerHandler_Message packetToServerHandler_Message,
            @NonNull PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage,
            @NonNull PacketToServerHandler_PositionReport packetToServerHandler_PositionReport,
            @NonNull PacketFromServerHandler_Message packetFromServerHandler_Message,
            @NonNull ServerCommandExecutor serverCommandExecutor) {

        this.locTracker = locTracker;
        this.waitingRoom = waitingRoom;
        this.packetToServerHandler_Activate = packetToServerHandler_Activate;
        this.packetToServerHandler_ConfirmMessageReception = packetToServerHandler_ConfirmMessageReception;
        this.packetToServerHandler_ConfirmMessageView = packetToServerHandler_ConfirmMessageView;
        this.packetToServerHandler_EventReport = packetToServerHandler_EventReport;
        this.packetToServerHandler_Message = packetToServerHandler_Message;
        this.packetToServerHandler_MessageWithImage = packetToServerHandler_MessageWithImage;
        this.packetToServerHandler_PositionReport = packetToServerHandler_PositionReport;

        setCircularDependencies(
                packetFromServerHandler_Message,
                serverCommandExecutor);
    }


    // MAILBOX - FOR PACKETS WAITING FOR FRESH POSITION
    // =============================================================================================
    public void scheduleEventReport(@NonNull EEventReport report) {
        Packet packet = packetToServerHandler_EventReport.build(report.getSymbol());
        scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleEventReportId(@NonNull EEventReport report, long id) {
        Packet packet = packetToServerHandler_EventReport.build(
                report.getSymbol(),
                Long.toString(id));
        scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleMessage(@NonNull String text, int textMessageID) {
        Packet packet = packetToServerHandler_Message.build(text, textMessageID);
        scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleMessage(@NonNull String text, @Nullable Bitmap photo, int textMessageID) {
        Packet packet = packetToServerHandler_MessageWithImage.build(text, photo, textMessageID);
        scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void schedulePasswordRequest(@NonNull String firebaseId) {
        Packet packet = packetToServerHandler_Activate.build(firebaseId);
        scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleConfirmedMessageReception(int textMessageID) {
        Packet packet = packetToServerHandler_ConfirmMessageReception.build(textMessageID);
        scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleConfirmedMessageView(int textMessageID) {
        Packet packet = packetToServerHandler_ConfirmMessageView.build(textMessageID);
        scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleSinglePositionReport() {
        Packet packet = packetToServerHandler_PositionReport.buildEmpty();
        scheduleWithPosition(packet);
    }


    // PRIVATE
    // =============================================================================================
    /**
     * Circular dependencies - necessary for:
     * <ul>
     * <li><tt>PacketFromServerHandler_Message</tt> to send confirmation
     * of <tt>Message</tt> reception the moment the message arrived</li>
     * <li><tt>ServerCommandExecutor</tt> to reply to <tt>singlePositionRequest</tt> from server</li>
     * </ul>
     * (and possibly others)
     *
     * @param packetFromServerHandler_Message
     * @param serverCommandExecutor
     */
    private void setCircularDependencies(
            @NonNull PacketFromServerHandler_Message packetFromServerHandler_Message,
            @NonNull ServerCommandExecutor serverCommandExecutor) {

        packetFromServerHandler_Message.setSchedulerPositioned(this);
        serverCommandExecutor.setSchedulerPositioned(this);
    }


    // ---------------------------------------------------------------------------------------------
    private void scheduleWithPosition(Packet packet) {
        waitingRoom.addPacket(packet);
        locTracker.runTaskWithFreshLoc();
    }
}
