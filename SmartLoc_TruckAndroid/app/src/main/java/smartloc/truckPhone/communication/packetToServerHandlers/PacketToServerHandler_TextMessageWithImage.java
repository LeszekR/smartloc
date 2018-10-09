package smartloc.truckPhone.communication.packetToServerHandlers;

import android.graphics.Bitmap;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import java.io.ByteArrayOutputStream;

import smartloc.truckPhone.tracking.Position;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.communication.packet.Packet;
import smartloc.truckPhone.communication.packet.PacketTypeToServer;
import smartloc.truckPhone.utils.BinaryDataWrapper;
import smartloc.truckPhone.tracking.LocationReadSave;


//==================================================================================================
public class PacketToServerHandler_TextMessageWithImage extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    @NonNull
    public static Packet build(String text, @Nullable Bitmap photo, int textMessageID) {
        Position position = LocationReadSave.getLocationForMessage();

        Packet packet = new Packet(
                PacketTypeToServer.TEXT_MESSAGE_WITH_IMAGE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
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
    public boolean tryAbsorb(Packet packet, Packet otherPacketVars) {
        return false;
    }
}
