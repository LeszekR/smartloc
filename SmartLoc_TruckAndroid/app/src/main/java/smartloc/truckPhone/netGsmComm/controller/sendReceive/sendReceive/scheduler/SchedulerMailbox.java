package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import android.graphics.Bitmap;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmMessageReception;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmMessageView;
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
            @NonNull PacketToServerHandler_Message packetToServerHandler_Message,
            @NonNull PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage,
            @NonNull PacketToServerHandler_PositionReport packetToServerHandler_PositionReport) {


        this.schedulerOutbox = schedulerOutbox;
        this.schedulerPositioned = schedulerPositioned;
//        this.packetHandlers = packetHandlers;
        this.packetToServerHandler_Activate = packetToServerHandler_Activate;
        this.packetToServerHandler_ConfirmMessageReception = packetToServerHandler_ConfirmMessageReception;
        this.packetToServerHandler_ConfirmMessageView = packetToServerHandler_ConfirmMessageView;
        this.packetToServerHandler_Message = packetToServerHandler_Message;
        this.packetToServerHandler_MessageWithImage = packetToServerHandler_MessageWithImage;
        this.packetToServerHandler_PositionReport = packetToServerHandler_PositionReport;
    }


    // INBOX
    // =============================================================================================
    public void savePosition(@NonNull Position position) {
        Packet packet = packetToServerHandler_PositionReport.build(
                position.getTime(),
                position.getLongitude(),
                position.getLatitude());
        schedulerOutbox.schedule(packet, false);
    }

    //----------------------------------------------------------------------------------------------
    public void singlePositionRequest(@NonNull Position position) {
        Packet packet = packetToServerHandler_PositionReport.build(
                position.getTime(),
                position.getLongitude(),
                position.getLatitude());

        schedulerOutbox.schedule(packet, false);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleMessage(String text, int textMessageID) {
        Packet packet = packetToServerHandler_Message.build(text, textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleMessage(String text, Bitmap photo, int textMessageID) {
        Packet packet = packetToServerHandler_MessageWithImage.build(text, photo, textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void schedulePasswordRequest(String firebaseId) {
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
