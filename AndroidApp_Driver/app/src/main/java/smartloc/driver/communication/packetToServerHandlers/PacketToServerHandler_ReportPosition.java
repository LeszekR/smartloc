package smartloc.driver.communication.packetToServerHandlers;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.communication.compression.Compressor;
import smartloc.driver.communication.compression.CompressorTools;
import smartloc.driver.main.Main;
import smartloc.driver.communication.packet.Packet;
import smartloc.driver.communication.packet.PacketTypeToServer;
import smartloc.driver.communication.packet.Position;
import smartloc.driver.utils.MyLog;


//==================================================================================================
public class PacketToServerHandler_ReportPosition extends PacketToServerHandler {


    //----------------------------------------------------------------------------------------------
    public static Packet build(long timestamp, double longitude, double latitude) {
//        return new Packet(PacketTypeToServer.REPORT_POSITION,
//                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
//                CompressorTools.prepareTimestamp(String.valueOf(timestamp)),
//                CompressorTools.prepareCoordinate(String.valueOf(longitude)),
//                CompressorTools.prepareCoordinate(String.valueOf(latitude)));
        return new Packet(PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(timestamp),
                CompressorTools.prepareCoordinate(String.valueOf(longitude)),
                CompressorTools.prepareCoordinate(String.valueOf(latitude)));
    }

    //----------------------------------------------------------------------------------------------
    public static Packet build(Set<Position> positions) {
        List<String> vars = new ArrayList<>();

        for (Position position : positions) {
            if (position == null) {
                MyLog.e(LOG_TAG, "One of the positions we tried to send was null.");
                continue;
            }

            vars.add(String.valueOf(position.getTime() / 1000));
            vars.add(String.valueOf(position.getLongitude()));
            vars.add(String.valueOf(position.getLatitude()));
        }

        return new Packet(
                PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                vars);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        packet.getVars().addAll(otherPacketVars); // just append all timestamp/longitude/latitude entries
        return true;
    }
}
