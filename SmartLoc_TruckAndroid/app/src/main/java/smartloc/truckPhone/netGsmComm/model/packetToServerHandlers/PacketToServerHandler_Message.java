package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketTypeToServer;


//==================================================================================================
@Singleton
public class PacketToServerHandler_Message extends PacketToServerHandler {

    private SendStorage sendStorage;
    private LocReadSave locReadSave;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_Message(
            @NonNull SendStorage sendStorage,
            @NonNull LocReadSave locReadSave) {

        this.sendStorage = sendStorage;
        this.locReadSave = locReadSave;
    }


    // PUBLIC
    //==============================================================================================
    public Packet build(String text, int textMessageID) {
        Position position = locReadSave.getLocationForMessage();

        return new Packet(
                PacketTypeToServer.TEXT_MESSAGE,
                sendStorage.takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                position.getTime(),
                position.getLongitude(),
                position.getLatitude(),
                text);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
