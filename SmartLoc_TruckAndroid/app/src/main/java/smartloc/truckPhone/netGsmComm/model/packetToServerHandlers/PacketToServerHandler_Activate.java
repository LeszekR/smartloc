package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketFactory;


//==================================================================================================
@Singleton
public class PacketToServerHandler_Activate extends PacketToServerHandler {

    private SendStorage sendStorage;
    private PacketFactory packetFactory;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_Activate(
            @NonNull SendStorage sendStorage,
            @NonNull PacketFactory packetFactory) {

        this.sendStorage = sendStorage;
        this.packetFactory = packetFactory;
    }

    // PUBLIC
    //==============================================================================================
    public Packet build(String firebaseId) {

        return packetFactory.get(
                EPacketTypeToServer.ACTIVATE,
                sendStorage.takeNextInternalPacketID(),
                firebaseId);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
