package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import android.graphics.Bitmap;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.features.messages.controller.Messages;
import smartloc.truckphone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Receiver;
import smartloc.truckphone.netGsmComm.model.packet.EPacketFromServer;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandlerBox;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_Message;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlerBox;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmMessageReception;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmMessageView;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_EventReport;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_MessageWithImage;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_PositionReport;

/**
 * Schedules <tt>{@link PacketToServer}</tt>s that need to get fresh <tt>{@link Position}</tt> before being sent.
 * <br><br>
 * First puts <tt>Packets</tt> in <tt>{@link LocStorage}</tt>, then activates <tt>{@link LocTracker}</tt>
 * task which will get fresh position immediately and release the packets, now complete,
 * to <tt>{@link SchedulerOutbox}</tt>.
 * <br>_________________________________________________________________________________________<br>
 * <br>
 * <tt>LocTracker</tt> activates the task in its <tt>releasePacketsWaitingForPosition()</tt> running the following steps:
 * <br><br>If <tt>LocTracker</tt> has fresh enough <tt>Location</tt> - then runs the
 * <tt>LoopTask.callback</tt> using this location.
 * <p><br>
 * If <tt>LocTracker</tt> has no fresh <tt>Location</tt> but can get one now:
 * <br>1. enables <tt>RELEASE_PACKETS_WITH_POSITION</tt>
 * task
 * <br>2. speeds up <tt>LocReceiver</tt> to get the new location as soon as possible,
 * <br>3. the moment fresh <tt>Location</tt> is delivered by the <tt>LocReceiver</tt> it calls
 * <tt>runAllTasks</tt> => which will call <tt>RELEASE_PACKETS_WITH_POSITION.callback</tt>
 * => which will set <tt>Location</tt> in every task waiting in <tt>SchedulerPositionedWaitingRoom</tt>
 * for fresh location and then call <tt>Sender</tt> to try and them all immediately.
 * <p><br>
 * If this is not the first call and timeout of waiting for fresh location expired
 * (the timeout is set in <tt>{@link Config#TIMEOUT_RELEASE_PACKETS_WITH_LOCATION}</tt>)
 * and getting fresh location is still impossible - calls the <tt>LoopTask.callback</tt>
 * with <tt>Location = null</tt>.
 * <p><br>
 * If timeout has not run yet - does nothing (<tt>releasePacketsWaitingForPosition()</tt> will be called again by
 * <tt>{@link MainLoop}</tt>).
 * <p><br>
 * Finally if it is the first call and the above
 * conditions were not fulfilled - activates
 * waiting for fresh location by setting timeout in <tt>{@link LocStorage}</tt> and activating
 * <tt>{@link MainLoop}.RELEASE_PACKETS_IF_TIMEOUT_EXPIRED</tt> task.
 * <br><br>
 * Clients: <tt>{@link Messages}</tt>, <tt>{@link EventReport}</tt>, <tt>{@link Receiver}</tt>.
 */
@Singleton
public class SchedulerPositioned {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private final LocTracker locTracker;
    private final SchedulerPositionedWaitingRoom waitingRoom;
    private final PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception;
    private final PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView;
    private final PacketToServerHandler_EventReport packetToServerHandler_EventReport;
    private final PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage;
    private final PacketToServerHandler_PositionReport packetToServerHandler_PositionReport;
    //    private final PacketToServerHandler_Activate packetToServerHandler_Activate;
    //    private final PacketToServerHandler_Message packetToServerHandler_Message;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public SchedulerPositioned(
            @NonNull LocTracker locTracker,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull PacketToServerHandlerBox packetToServerHandlerBox,
            @NonNull PacketFromServerHandlerBox packetFromServerHandlerBox,
            @NonNull ServerCommandExecutor serverCommandExecutor) {

        this.locTracker = locTracker;
        this.waitingRoom = waitingRoom;
        this.packetToServerHandler_ConfirmMessageReception =
                (PacketToServerHandler_ConfirmMessageReception) packetToServerHandlerBox
                        .get(EPacketToServer.CONFIRMED_MESSAGE_RECEPTION);
        this.packetToServerHandler_ConfirmMessageView =
                (PacketToServerHandler_ConfirmMessageView) packetToServerHandlerBox
                        .get(EPacketToServer.CONFIRMED_MESSAGE_VIEW);
        this.packetToServerHandler_EventReport =
                (PacketToServerHandler_EventReport) packetToServerHandlerBox
                        .get(EPacketToServer.EVENT_REPORT);
        this.packetToServerHandler_MessageWithImage =
                (PacketToServerHandler_MessageWithImage) packetToServerHandlerBox
                        .get(EPacketToServer.MESSAGE_WITH_IMAGE);
        this.packetToServerHandler_PositionReport =
                (PacketToServerHandler_PositionReport) packetToServerHandlerBox
                        .get(EPacketToServer.POSITION_REPORT);

//        this.packetToServerHandler_Activate = packetToServerHandler_Activate;
//        this.packetToServerHandler_Message = packetToServerHandler_Message;

//        this.packetToServerHandler_ConfirmMessageReception = packetToServerHandler_ConfirmMessageReception;
//        this.packetToServerHandler_ConfirmMessageView = packetToServerHandler_ConfirmMessageView;
//        this.packetToServerHandler_EventReport = packetToServerHandler_EventReport;
//        this.packetToServerHandler_MessageWithImage = packetToServerHandler_MessageWithImage;
//        this.packetToServerHandler_PositionReport = packetToServerHandler_PositionReport;

        // Circular dependencies - necessary for:
        // - PacketFromServerHandler_Message to send confirmation of Message reception the
        //   moment the message arrived
        // - ServerCommandExecutor to reply to singlePositionRequest from server
        ((PacketFromServerHandler_Message) packetFromServerHandlerBox
                .getHandlerFromServer(EPacketFromServer.MESSAGE)).setSchedulerPositioned(this);
        serverCommandExecutor.setSchedulerPositioned(this);
    }


    // MAILBOX - FOR PACKETS WAITING FOR FRESH POSITION
    // ==============================================================================================
    public void scheduleEventReport(@NonNull EEventReport report) {
        PacketToServer packet = packetToServerHandler_EventReport.build(report.getSymbol());
        scheduleWithPosition(packet);
    }

    public void scheduleEventReportId(@NonNull EEventReport report, long id) {
        PacketToServer packet = packetToServerHandler_EventReport.build(
                report.getSymbol(),
                Long.toString(id));
        scheduleWithPosition(packet);
    }

    // TODO 9: now if problems prevent getting current position - new message will not be sent
    //  immediately because the app will wait Config.TRACK_WAIT_FOR_FRESH_LOC_TIMEOUT for the user
    //  to fix the problems. Only when the problems are fixed or timeout expired the message will be
    //  sent. If this causes unwelcome delays in sending messages (some of them should be sent
    //  asap while the timeout is several minutes) then add code sending messages immediately with
    //  null position if fresh one is not available.
    public void scheduleMessage(@NonNull String text, @Nullable Bitmap photo, int textMessageID) {
        PacketToServer packet = packetToServerHandler_MessageWithImage.build(text, photo, textMessageID);
        scheduleWithPosition(packet);
    }

//    public void schedulePasswordRequest(@NonNull String firebaseId) {
//        PacketToServer packet = packetToServerHandler_Activate.build(firebaseId);
//        scheduleWithPosition(packet);
//    }

    public void scheduleConfirmMessageReceived(int textMessageID) {
        PacketToServer packet = packetToServerHandler_ConfirmMessageReception.build(textMessageID);
        scheduleWithPosition(packet);
    }

    public void scheduleConfirmMessageViewed(int textMessageID) {
        PacketToServer packet = packetToServerHandler_ConfirmMessageView.build(textMessageID);
        scheduleWithPosition(packet);
    }

    public void scheduleCurrentPositionReport() {
        PacketToServer packet = packetToServerHandler_PositionReport.buildEmpty();
        scheduleWithPosition(packet);
    }


    // PRIVATE
    // ==============================================================================================
    private void scheduleWithPosition(PacketToServer packet) {
        waitingRoom.addPacket(packet);
        locTracker.releasePacketsWaitingForPosition();
    }
}
