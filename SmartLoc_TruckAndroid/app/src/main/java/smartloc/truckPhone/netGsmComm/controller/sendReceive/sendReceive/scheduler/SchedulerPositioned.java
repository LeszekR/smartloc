package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import android.graphics.Bitmap;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.features.messages.controller.MessageUtility;
import smartloc.truckPhone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.info.infoForServer.EEventReport;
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
//     * <li><tt>MessageUtility</tt> to send new Message to server</li>
     * </ul>
     * (and possibly others)
     *
     * @param packetFromServerHandler_Message
     * @param serverCommandExecutor
//     * @param messageUtility
     */
    private void setCircularDependencies(
            @NonNull PacketFromServerHandler_Message packetFromServerHandler_Message,
            @NonNull ServerCommandExecutor serverCommandExecutor,
            @NonNull MessageUtility messageUtility) {

        packetFromServerHandler_Message.setSchedulerPositioned(this);
        serverCommandExecutor.setSchedulerPositioned(this);
//        messageUtility.setSchedulerPositioned(this);
    }


    // ---------------------------------------------------------------------------------------------
    private void scheduleWithPosition(Packet packet) {
        waitingRoom.addPacket(packet);
        locTracker.runTaskWithFreshLoc();
    }
}
