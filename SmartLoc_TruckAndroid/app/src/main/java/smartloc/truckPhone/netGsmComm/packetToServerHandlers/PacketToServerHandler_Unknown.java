package smartloc.truckPhone.netGsmComm.packetToServerHandlers;

import smartloc.truckPhone.netGsmComm.packet.Packet;


//==================================================================================================
public class PacketToServerHandler_Unknown extends PacketToServerHandler {


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
