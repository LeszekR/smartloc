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
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Message;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_MessageWithImage;

@Singleton
public class SchedulerMailbox {


    private final String TAG = getClass().getSimpleName();

    private SchedulerOutbox schedulerOutbox;
    private SchedulerPositioned schedulerPositioned;
    private PacketToServerHandler_PositionReport packetToServerHandler_PositionReport;
    private PacketToServerHandler_Message packetToServerHandler_Message;
    private PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage;
    private PacketToServerHandler_Activate packetToServerHandler_Activate;
    private PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception;
    private PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public SchedulerMailbox(
            @NonNull SchedulerOutbox schedulerOutbox,
            @NonNull SchedulerPositioned schedulerPositioned,
            @NonNull PacketToServerHandler_PositionReport packetToServerHandler_PositionReport,
            @NonNull PacketToServerHandler_Message packetToServerHandler_Message,
            @NonNull PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage,
            @NonNull PacketToServerHandler_Activate packetToServerHandler_Activate,
            @NonNull PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception,
            @NonNull PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView) {

        this.schedulerOutbox = schedulerOutbox;
        this.schedulerPositioned = schedulerPositioned;
        this.packetToServerHandler_PositionReport = packetToServerHandler_PositionReport;
        this.packetToServerHandler_Message = packetToServerHandler_Message;
        this.packetToServerHandler_MessageWithImage = packetToServerHandler_MessageWithImage;
        this.packetToServerHandler_Activate = packetToServerHandler_Activate;
        this.packetToServerHandler_ConfirmMessageReception = packetToServerHandler_ConfirmMessageReception;
        this.packetToServerHandler_ConfirmMessageView = packetToServerHandler_ConfirmMessageView;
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
    public void scheduleTextMessage(String text, int textMessageID) {
        Packet packet = packetToServerHandler_Message.build(text, textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleTextMessage(String text, Bitmap photo, int textMessageID) {
        Packet packet = packetToServerHandler_MessageWithImage.build(text, photo, textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void schedulePasswordRequest(String firebaseId) {
        Packet packet = packetToServerHandler_Activate.build(firebaseId);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleConfirmedTextMessageReception(int textMessageID) {
        Packet packet = packetToServerHandler_ConfirmMessageReception.build(textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleConfirmedTextMessageView(int textMessageID) {
        Packet packet = packetToServerHandler_ConfirmMessageView.build(textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }
}
