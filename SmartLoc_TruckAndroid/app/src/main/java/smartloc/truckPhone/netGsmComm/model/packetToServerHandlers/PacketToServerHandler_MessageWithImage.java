package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import android.graphics.Bitmap;

import java.io.ByteArrayOutputStream;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketTypeToServer;
import smartloc.truckPhone.utils.BinaryDataWrapper;


//==================================================================================================
@Singleton
public class PacketToServerHandler_MessageWithImage extends PacketToServerHandler {

    private SendStorage sendStorage;
    private LocReadSave locReadSave;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_MessageWithImage(
            @NonNull SendStorage sendStorage,
            @NonNull LocReadSave locReadSave) {

        this.sendStorage = sendStorage;
        this.locReadSave = locReadSave;
    }


    // PUBLIC
    //==============================================================================================
    @NonNull
    public Packet build(String text, @Nullable Bitmap photo, int textMessageID) {
        Position position = locReadSave.getLocationForMessage();

        Packet packet = new Packet(
                PacketTypeToServer.TEXT_MESSAGE_WITH_IMAGE,
                sendStorage.takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                position.getTime(),
                position.getLongitude(),
                position.getLatitude(),
                text);

        if (photo != null) {
            ByteArrayOutputStream byteOS = new ByteArrayOutputStream();
            photo.compress(Bitmap.CompressFormat.JPEG, 100, byteOS);
            byte[] data = byteOS.toByteArray();

            String name = Integer.toString(textMessageID);
            String filename = textMessageID + ".jpg";

            packet.setBinaryData(new BinaryDataWrapper(name, filename, data));
        }

        return packet;
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
