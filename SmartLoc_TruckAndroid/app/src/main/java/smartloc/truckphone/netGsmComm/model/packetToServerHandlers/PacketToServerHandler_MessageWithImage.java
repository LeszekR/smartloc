package smartloc.truckphone.netGsmComm.model.packetToServerHandlers;

import android.graphics.Bitmap;

import java.io.ByteArrayOutputStream;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.netGsmComm.model.BinaryDataWrapper;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerFactory;


@Singleton
public class PacketToServerHandler_MessageWithImage extends PacketToServerHandler {

    private final PacketToServerFactory packetToServerFactory;


    @Inject
    public PacketToServerHandler_MessageWithImage(
            @NonNull PacketToServerFactory packetToServerFactory) {

        this.packetToServerFactory = packetToServerFactory;
    }

    @NonNull
    public PacketToServer build(String text, @Nullable Bitmap photo, int textMessageID) {
        PacketToServer packet = packetToServerFactory.getWithEmptyCoords(
                EPacketToServer.MESSAGE_WITH_IMAGE,
                String.valueOf(textMessageID),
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

    @Override
    public boolean tryAbsorb(PacketToServer packet, PacketToServer otherPacket) {
        return false;
    }
}
