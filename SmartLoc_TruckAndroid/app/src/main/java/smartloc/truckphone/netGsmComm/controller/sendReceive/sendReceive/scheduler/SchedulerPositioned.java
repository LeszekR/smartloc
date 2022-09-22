package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import android.graphics.Bitmap;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.features.messages.controller.Messages;
import smartloc.truckphone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.controller.requirements.RequirementsProblems;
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
 * <tt>LocTracker</tt> activates the task in its <tt>releasePacketsWaitingForLocation()</tt> running the following steps:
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
 * (the timeout is set in <tt>{@link Config#TIMEOUT_RELEASE_LOCATION_PACKETS_ON_TIMEOUT}</tt>)
 * and getting fresh location is still impossible - calls the <tt>LoopTask.callback</tt>
 * with <tt>Location = null</tt>.
 * <p><br>
 * If timeout has not run yet - does nothing (<tt>releasePacketsWaitingForLocation()</tt> will be called again by
 * <tt>{@link MainLoop}</tt>).
 * <p><br>
 * Finally if it is the first call and the above
 * conditions were not fulfilled - activates
 * waiting for fresh location by setting timeout in <tt>{@link LocStorage}</tt> and activating
 * <tt>{@link MainLoop}.RELEASE_LOCATION_PACKETS_ON_TIMEOUT</tt> task.
 * <br><br>
 * Clients: <tt>{@link Messages}</tt>, <tt>{@link EventReport}</tt>, <tt>{@link Receiver}</tt>.
 */
@Singleton
public class SchedulerPositioned {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private final AppState appState;
    private final Info info;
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
    public SchedulerPositioned(
            @NonNull AppState appState,
            @NonNull Info info,
            @NonNull LocTracker locTracker,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull PacketToServerHandlerBox packetToServerHandlerBox,
            @NonNull PacketFromServerHandlerBox packetFromServerHandlerBox,
            @NonNull ServerCommandExecutor serverCommandExecutor) {

        this.appState = appState;
        this.info = info;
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

    /**
     * Will update tracking status in UI but will NOT ask the user to fix possible tracking problems.
     * It must be done before calling <tt>scheduleCurrentPositionReport()</tt>.
     *
     * @see SchedulerPositioned#scheduleWithPosition(PacketToServer, boolean)
     */
    public void scheduleEventReport(@NonNull EEventReport report, boolean updateUi) {
        PacketToServer packet = packetToServerHandler_EventReport.build(report.getSymbol());
        scheduleWithPosition(packet, updateUi);
    }

    /**
     * Will update tracking status in UI but will NOT ask the user to fix possible tracking problems.
     * It must be done before calling <tt>scheduleCurrentPositionReport()</tt>.
     *
     * @see SchedulerPositioned#scheduleWithPosition(PacketToServer, boolean)
     */
    public void scheduleEventReportId(@NonNull EEventReport report, long id, boolean updateUi) {
        PacketToServer packet = packetToServerHandler_EventReport.build(
                report.getSymbol(),
                Long.toString(id));
        scheduleWithPosition(packet, updateUi);
    }

    // TODO 1: check and probably replace packetToServerHandler_Message with
    //  packetToServerHandler_MessageWithImage, and remove packetToServerHandler_MessageWithImage
    //  as redundant - or make Bitmap photo @NotNull and keep both

    /**
     * Will update tracking status in UI but will NOT ask the user to fix possible tracking problems.
     * It must be done before calling <tt>scheduleCurrentPositionReport()</tt>.
     *
     * @see SchedulerPositioned#scheduleWithPosition(PacketToServer, boolean)
     */
    public void scheduleMessage(@NonNull String text, @Nullable Bitmap photo, int textMessageID) {
        PacketToServer packet = packetToServerHandler_MessageWithImage.build(text, photo, textMessageID);
        scheduleWithPosition(packet, false);
    }

//    public void schedulePasswordRequest(@NonNull String firebaseId) {
//        PacketToServer packet = packetToServerHandler_Activate.build(firebaseId);
//        scheduleWithPosition(packet);
//    }

    /**
     * Will update tracking status in UI but will NOT ask the user to fix possible tracking problems.
     *
     * @see SchedulerPositioned#scheduleWithPosition(PacketToServer, boolean)
     */
    public void scheduleConfirmMessageReceived(int textMessageID) {
        PacketToServer packet = packetToServerHandler_ConfirmMessageReception.build(textMessageID);
        scheduleWithPosition(packet, true);
    }

    /**
     * Will update tracking status in UI but will NOT ask the user to fix possible tracking problems.
     *
     * @see SchedulerPositioned#scheduleWithPosition(PacketToServer, boolean)
     */
    public void scheduleConfirmMessageViewed(int textMessageID) {
        PacketToServer packet = packetToServerHandler_ConfirmMessageView.build(textMessageID);
        scheduleWithPosition(packet, false);
    }

    /**
     * Will update tracking status in UI but will NOT ask the user to fix possible tracking problems.
     * It must be done before calling <tt>scheduleCurrentPositionReport()</tt>.
     *
     * @see SchedulerPositioned#scheduleWithPosition(PacketToServer, boolean)
     */
    public void scheduleCurrentPositionReport() {
        PacketToServer packet = packetToServerHandler_PositionReport.buildEmpty();
        scheduleWithPosition(packet, true);
    }


    // PRIVATE
    // ==============================================================================================

    /**
     * After scheduling the <tt>Packet</tt> will also update tracking status in UI.
     * <br><br>
     * Apart from calls from {@link EventReport#sendEventPosition(EEventReport, boolean)}
     * it will not harass the user with the dialog asking to fix possible tracking problems here.
     * The user will be asked to fix them independently in {@link Reminders} called regularly
     * from {@link MainLoop}.
     * <br><br>
     * Only{@link EventReport#sendEventPosition(EEventReport, boolean)} will show the user dialog calling to
     * fix the problems before scheduling its {@link PacketToServer} as this request clearly
     * communicates to the user the wish from its superiors to provide current location.
     */
    private void scheduleWithPosition(PacketToServer packet, boolean updateUi) {
        waitingRoom.addPacket(packet);
        final RequirementsProblems allProblems = appState.checkAllRequirements();
        locTracker.releasePacketsWaitingForLocation(allProblems.locatingProblems);
        if (updateUi)
            info.updateUiAll(allProblems);
//            info.updateUiAllNoDialog(allProblems);
    }

    private boolean isPositionRequest(@NotNull PacketToServer packet) {
        return packet.getEPacketToServer().equals(EPacketToServer.POSITION_REPORT);
    }
}
