package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.communication.Packet;

public class PacketToServerHandler_ReportPosition extends PacketToServerHandler {
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        packet.getVars().addAll(otherPacketVars); // just append all timestamp/longitude/latitude entries
        return true;
    }
}
