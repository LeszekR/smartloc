package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.communication.packet.Packet;


//==================================================================================================
public abstract class PacketToServerHandler {

    protected static final String LOG_TAG = "PacketHandler_TO";


    // PUBLIC
    //==============================================================================================
    public abstract boolean tryAbsorb(Packet packet, List<String> otherPacketVars);
}
