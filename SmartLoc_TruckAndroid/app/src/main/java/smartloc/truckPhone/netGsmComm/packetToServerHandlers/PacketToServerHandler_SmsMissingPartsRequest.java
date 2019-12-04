package smartloc.truckPhone.netGsmComm.packetToServerHandlers;

import smartloc.truckPhone.netGsmComm.packet.Packet;


//==================================================================================================
public class PacketToServerHandler_SmsMissingPartsRequest extends PacketToServerHandler {


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
