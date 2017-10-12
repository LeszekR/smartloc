package smartloc.driver.communication.packetToServerHandlers;

import java.util.List;

import smartloc.driver.communication.compression.CompressorTools;
import smartloc.driver.main.Main;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;


//==================================================================================================
public class PacketToServerHandler_ReportPosition extends PacketToServerHandler {


    //----------------------------------------------------------------------------------------------
    public static Packet build(String timestamp, String longitude, String latitude) {
        return new Packet(
                PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                timestamp,
                longitude,
                latitude);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        packet.getVars().addAll(otherPacketVars); // just append all timestamp/longitude/latitude entries
        return true;
    }
}
