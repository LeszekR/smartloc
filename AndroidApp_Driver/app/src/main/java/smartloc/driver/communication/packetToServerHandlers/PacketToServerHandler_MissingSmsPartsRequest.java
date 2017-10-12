package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.communication.packet.Packet;


//==================================================================================================
public class PacketToServerHandler_MissingSmsPartsRequest extends PacketToServerHandler {


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        return false;
    }
}
