package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerFactory;


//==================================================================================================
@Singleton
public class PacketToServerHandler_Activate extends PacketToServerHandler {

    private PacketToServerFactory packetToServerFactory;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_Activate(
            @NonNull PacketToServerFactory packetToServerFactory) {

        this.packetToServerFactory = packetToServerFactory;
    }

    // PUBLIC
    //==============================================================================================
    public Packet build(String firebaseId) {

        return packetToServerFactory.getWithEmptyCoords(
                EPacketToServer.ACTIVATE,
                firebaseId);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
