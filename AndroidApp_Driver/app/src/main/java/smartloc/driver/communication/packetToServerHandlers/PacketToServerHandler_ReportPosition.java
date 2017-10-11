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
                timestamp, longitude, latitude);
    }

//    //----------------------------------------------------------------------------------------------
//    public static Packet build(Set<Position> positions) {
//        List<String> vars = new ArrayList<>();
//
//        for (Position position : positions) {
//            if (position == null) {
//                MyLog.e(LOG_TAG, "One of the positions we tried to send was null.");
//                continue;
//            }
//
//            vars.add(position.getTime() / 1000);
//            vars.add(position.getLongitude());
//            vars.add(position.getLatitude());
//        }
//
//        return new Packet(
//                PacketTypeToServer.REPORT_POSITION,
//                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
//                vars);
//    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, List<String> otherPacketVars) {
        packet.getVars().addAll(otherPacketVars); // just append all timestamp/longitude/latitude entries
        return true;
    }
}
