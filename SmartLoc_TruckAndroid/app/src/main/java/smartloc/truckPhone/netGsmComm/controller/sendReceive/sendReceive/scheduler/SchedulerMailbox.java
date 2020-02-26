package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import android.graphics.Bitmap;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.info.infoForServer.EEventReport;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_Message;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmMessageReception;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmMessageView;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_EventReport;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Message;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_MessageWithImage;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_PositionReport;


// =================================================================================================
@Singleton
public class SchedulerMailbox {


    private final String TAG = getClass().getSimpleName();

    private SchedulerOutbox schedulerOutbox;
    private SchedulerPositioned schedulerPositioned;
    //    private PacketToServerHandlers packetHandlers;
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
    public SchedulerMailbox(
            @NonNull SchedulerOutbox schedulerOutbox,
            @NonNull SchedulerPositioned schedulerPositioned,
//            @NonNull PacketToServerHandlers packetHandlers) {
            @NonNull PacketToServerHandler_Activate packetToServerHandler_Activate,
            @NonNull PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception,
            @NonNull PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView,
            @NonNull PacketToServerHandler_EventReport packetToServerHandler_EventReport,
            @NonNull PacketToServerHandler_Message packetToServerHandler_Message,
            @NonNull PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage,
            @NonNull PacketToServerHandler_PositionReport packetToServerHandler_PositionReport,

            @NonNull PacketFromServerHandler_Message packetFromServerHandler_Message,
            @NonNull ServerCommandExecutor serverCommandExecutor) {


        this.schedulerOutbox = schedulerOutbox;
        this.schedulerPositioned = schedulerPositioned;
//        this.packetHandlers = packetHandlers;
        this.packetToServerHandler_Activate = packetToServerHandler_Activate;
        this.packetToServerHandler_ConfirmMessageReception = packetToServerHandler_ConfirmMessageReception;
        this.packetToServerHandler_ConfirmMessageView = packetToServerHandler_ConfirmMessageView;
        this.packetToServerHandler_EventReport = packetToServerHandler_EventReport;
        this.packetToServerHandler_Message = packetToServerHandler_Message;
        this.packetToServerHandler_MessageWithImage = packetToServerHandler_MessageWithImage;
        this.packetToServerHandler_PositionReport = packetToServerHandler_PositionReport;

        setCircularDependencies(packetFromServerHandler_Message, serverCommandExecutor);
    }


    // ---------------------------------------------------------------------------------------------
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
        // Circular dependencies - necessary for:

        // ... packetFromServerHandler_Message.setSchedulerMailbox to send confirmation
        // of Message reception the moment the message arrived
        packetFromServerHandler_Message.setSchedulerMailbox(this);

        // ...ServerCommandExecutor to reply to server's singlePositionRequest 
        // (and possibly others)
        serverCommandExecutor.setSchedulerMailbox(this);
    }


    // INBOX - PACKETS WITH POSITION ALREADY PROVIDED
    // =============================================================================================
    public void savePosition(@NonNull Position position) {
        Packet packet = packetToServerHandler_PositionReport.build(position);
        schedulerOutbox.schedule(packet, false);
    }


    // INBOX - PACKETS WAITING FOR POSITION TO BE SET
    // =============================================================================================
    public void scheduleEventReport(@NonNull EEventReport report) {
        Packet packet = packetToServerHandler_EventReport.build(report.getSymbol());
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleEventReportId(@NonNull EEventReport report, long id) {
        Packet packet = packetToServerHandler_EventReport.build(
                report.getSymbol(),
                Long.toString(id));
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleMessage(@NonNull String text, int textMessageID) {
        Packet packet = packetToServerHandler_Message.build(text, textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleMessage(@NonNull String text, @Nullable Bitmap photo, int textMessageID) {
        Packet packet = packetToServerHandler_MessageWithImage.build(text, photo, textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void schedulePasswordRequest(@NonNull String firebaseId) {
        Packet packet = packetToServerHandler_Activate.build(firebaseId);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleConfirmedMessageReception(int textMessageID) {
        Packet packet = packetToServerHandler_ConfirmMessageReception.build(textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleConfirmedMessageView(int textMessageID) {
        Packet packet = packetToServerHandler_ConfirmMessageView.build(textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleSinglePositionReport() {
        Packet packet = packetToServerHandler_PositionReport.buildEmpty();
        schedulerPositioned.scheduleWithPosition(packet);
    }
}
