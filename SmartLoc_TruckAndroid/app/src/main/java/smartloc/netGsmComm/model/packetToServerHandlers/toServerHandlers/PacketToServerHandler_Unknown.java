package smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.netGsmComm.model.packet.Packet;


@Singleton
public class PacketToServerHandler_Unknown extends PacketToServerHandler {


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public PacketToServerHandler_Unknown() {}


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
