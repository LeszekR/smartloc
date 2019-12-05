package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import smartloc.truckPhone.netGsmComm.model.packet.Packet;


//==================================================================================================
public class PacketToServerHandler_Unknown extends PacketToServerHandler {


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
