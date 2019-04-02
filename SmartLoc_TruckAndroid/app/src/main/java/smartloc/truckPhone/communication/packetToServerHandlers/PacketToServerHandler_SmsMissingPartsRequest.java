package smartloc.truckPhone.communication.packetToServerHandlers;

import smartloc.truckPhone.communication.packet.Packet;


//==================================================================================================
public class PacketToServerHandler_SmsMissingPartsRequest extends PacketToServerHandler {


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacketVars) {
        return false;
    }
}
