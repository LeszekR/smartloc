package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerFactory;


//==================================================================================================
@Singleton
public class PacketToServerHandler_Message extends PacketToServerHandler {

    private PacketToServerFactory packetToServerFactory;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_Message(
            @NonNull PacketToServerFactory packetToServerFactory) {

        this.packetToServerFactory = packetToServerFactory;
    }


    // PUBLIC
    //==============================================================================================
    public Packet build(String text, int textMessageID) {
        return packetToServerFactory.getWithEmptyCoords(
                EPacketToServer.MESSAGE,
                String.valueOf(textMessageID),
                text);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
