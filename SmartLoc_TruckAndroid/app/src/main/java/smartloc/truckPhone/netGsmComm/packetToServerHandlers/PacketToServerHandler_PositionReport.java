package smartloc.truckPhone.netGsmComm.packetToServerHandlers;

import android.support.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.packet.Packet;
import smartloc.truckPhone.netGsmComm.packet.PacketTypeToServer;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
public class PacketToServerHandler_PositionReport extends PacketToServerHandler {


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    public static Packet build(String timestamp, String longitude, String latitude) {
        return new Packet(
                PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getStorage().takeNextInternalPacketID(),
                timestamp,
                longitude,
                latitude);
    }

    //----------------------------------------------------------------------------------------------
    public static Packet build(List<Packet> packets) {

        List<String> timeAndCoords = new ArrayList<>();

        for (Packet packet : packets) {
            if( packet == null ) {
                MyLog.e(LOG_TAG, "One of the packets we tried to send was null.");
                continue;
            }
            timeAndCoords.addAll(packet.getVars());
        }

        return new Packet(
                PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getStorage().takeNextInternalPacketID(),
                timeAndCoords);
    }

    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(@NonNull Packet packet, @NonNull Packet otherPacket) {
        packet.getVars().addAll(otherPacket.getVars()); // just append all timestamp/longitude/latitude orderElements
        Main.getInstance().getStorage().getPacketsToSend().remove(otherPacket);
        return true;
    }
}
