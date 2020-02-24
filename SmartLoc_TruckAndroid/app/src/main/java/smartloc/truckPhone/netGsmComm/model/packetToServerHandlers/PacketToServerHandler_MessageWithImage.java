package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import android.graphics.Bitmap;

import java.io.ByteArrayOutputStream;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketFactory;
import smartloc.truckPhone.utils.BinaryDataWrapper;


//==================================================================================================
@Singleton
public class PacketToServerHandler_MessageWithImage extends PacketToServerHandler {

    private SendStorage sendStorage;
    private PacketFactory packetFactory;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_MessageWithImage(
            @NonNull SendStorage sendStorage,
            @NonNull PacketFactory packetFactory) {

        this.sendStorage = sendStorage;
        this.packetFactory = packetFactory;
    }


    // PUBLIC
    //==============================================================================================
    @NonNull
    public Packet build(String text, @Nullable Bitmap photo, int textMessageID) {
        Packet packet = packetFactory.get(
                EPacketTypeToServer.MESSAGE_WITH_IMAGE,
                sendStorage.takeNextInternalPacketID(),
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


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
