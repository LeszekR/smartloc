package smartloc.truckPhone.communication.packetToServerHandlers;

import java.util.List;

import smartloc.truckPhone.communication.packet.Packet;


//==================================================================================================
public class PacketToServerHandler_MissingSmsPartsRequest extends PacketToServerHandler {


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacketVars) {
        return false;
    }
}
