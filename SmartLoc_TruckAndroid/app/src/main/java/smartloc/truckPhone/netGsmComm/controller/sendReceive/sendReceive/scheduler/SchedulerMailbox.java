package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import android.graphics.Bitmap;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmTextMessageReception;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmTextMessageView;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_TextMessage;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_TextMessageWithImage;

@Singleton
public class SchedulerMailbox {


    private final String TAG = getClass().getSimpleName();

    private SchedulerOutbox schedulerOutbox;
    private SchedulerPositioned schedulerPositioned;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public SchedulerMailbox(
            SchedulerOutbox schedulerOutbox,
            SchedulerPositioned schedulerPositioned) {

        this.schedulerOutbox = schedulerOutbox;
        this.schedulerPositioned = schedulerPositioned;
    }


    // INBOX
    // =============================================================================================
    public void savePosition(@NonNull Position position) {

        Packet packet = PacketToServerHandler_PositionReport.build(
                position.getTime(),
                position.getLongitude(),
                position.getLatitude());

        schedulerOutbox.schedule(packet, false);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleTextMessage(String text, int textMessageID) {
        Packet packet = PacketToServerHandler_TextMessage.build(text, textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleTextMessage(String text, Bitmap photo, int textMessageID) {
        Packet packet = PacketToServerHandler_TextMessageWithImage.build(text, photo, textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void schedulePasswordRequest(String firebaseId) {
        Packet packet = PacketToServerHandler_Activate.build(firebaseId);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleConfirmedTextMessageReception(int textMessageID) {
        Packet packet = PacketToServerHandler_ConfirmTextMessageReception.build(textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }

    //----------------------------------------------------------------------------------------------
    public void scheduleConfirmedTextMessageView(int textMessageID) {
        Packet packet = PacketToServerHandler_ConfirmTextMessageView.build(textMessageID);
        schedulerPositioned.scheduleWithPosition(packet);
    }
}
