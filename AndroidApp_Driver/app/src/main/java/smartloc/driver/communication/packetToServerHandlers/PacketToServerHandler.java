package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.communication.Packet;

public abstract class PacketToServerHandler {

    //Constants
    protected static final String LOG_TAG = "PacketHandler";

    public abstract boolean tryAbsorb(Packet packet, List<String> otherPacketVars);
}
