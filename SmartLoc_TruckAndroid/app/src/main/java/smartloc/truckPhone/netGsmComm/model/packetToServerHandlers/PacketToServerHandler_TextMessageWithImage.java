package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import android.graphics.Bitmap;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketTypeToServer;
import smartloc.truckPhone.utils.BinaryDataWrapper;

import java.io.ByteArrayOutputStream;


//==================================================================================================
public class PacketToServerHandler_TextMessageWithImage extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    @NonNull
    public static Packet build(String text, @Nullable Bitmap photo, int textMessageID) {
        Position position = LocReadSave.getLocationForMessage();

        Packet packet = new Packet(
                PacketTypeToServer.TEXT_MESSAGE_WITH_IMAGE,
                Main.getInstance().getStorageSend().takeNextInternalPacketID(),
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
