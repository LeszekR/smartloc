package smartloc.driver.communication.packetToServerHandlers;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.communication.compression.Compressor;
import smartloc.driver.communication.compression.CompressorTools;
import smartloc.driver.main.Main;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;
import smartloc.driver.tracking.trackingTools.Position;
import smartloc.driver.utils.MyLog;


//==================================================================================================
public class PacketToServerHandler_ReportPosition extends PacketToServerHandler {


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    public static Packet build(String timestamp, String longitude, String latitude) {
        return new Packet(
                PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                timestamp,
                longitude,
                latitude);
    }

    //----------------------------------------------------------------------------------------------
    public static Packet build(List<Packet> packets) {

        List<String> vars = new ArrayList<>();

        for (Packet packet : packets) {
            if( packet == null ) {
                MyLog.e(LOG_TAG, "One of the packets we tried to send was null.");
                continue;
            }
            vars.addAll(packet.getVars());
        }
//        String compressedPositions = Compressor.compressPositionPackets(packets);

        return new Packet(
                PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                vars);
    }

    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        packet.getVars().addAll(otherPacket.getVars()); // just append all timestamp/longitude/latitude entries
        Main.getInstance().getPersistentData().getPacketsToSend().remove(otherPacket);
        return true;
    }
}
