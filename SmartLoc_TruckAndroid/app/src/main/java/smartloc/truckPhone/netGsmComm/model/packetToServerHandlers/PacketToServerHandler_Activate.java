package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;


//==================================================================================================
@Singleton
public class PacketToServerHandler_Activate extends PacketToServerHandler {

    private SendStorage sendStorage;
    private LocReadSave locReadSave;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_Activate(
            @NonNull SendStorage sendStorage,
            @NonNull LocReadSave locReadSave) {

        this.sendStorage = sendStorage;
        this.locReadSave = locReadSave;
    }

    // PUBLIC
    //==============================================================================================
    public Packet build(String firebaseId) {

        Position position = locReadSave.getLocationForMessage();

        return new Packet(
                EPacketTypeToServer.ACTIVATE,
                sendStorage.takeNextInternalPacketID(),
                position.getTime(),
                position.getLongitude(),
                position.getLatitude(),
                firebaseId);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
