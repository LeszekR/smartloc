package smartloc.driver.communication.packetToServerHandlers;

import android.graphics.Bitmap;

import java.io.ByteArrayOutputStream;
import java.util.List;

import smartloc.driver.tracking.trackingTools.Position;
import smartloc.driver.main.Main;
import smartloc.driver.utils.Util;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;
import smartloc.driver.utils.BinaryDataWrapper;
import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;


//==================================================================================================
public class PacketToServerHandler_TextMessageWithImage extends PacketToServerHandler {


    // PUBLIC
    //==============================================================================================
    public static Packet build(String text, Bitmap photo, int textMessageID) {
        Position position = LocationReadSave_receiver.getLocationForMessage();

        Packet packet = new Packet(PacketTypeToServer.TEXT_MESSAGE_WITH_IMAGE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                String.valueOf(Util.getCurrentTimestamp()),
                position != null ? position.getLongitude() : "",
                position != null ? position.getLatitude() : "",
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
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        return false;
    }
}
