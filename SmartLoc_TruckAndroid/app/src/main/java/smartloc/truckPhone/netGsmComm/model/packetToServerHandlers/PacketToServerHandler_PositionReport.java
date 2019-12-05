package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import android.support.annotation.NonNull;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketTypeToServer;
import smartloc.truckPhone.utils.debugTools.MyLog;

import java.util.ArrayList;
import java.util.List;


//==================================================================================================
public class PacketToServerHandler_PositionReport extends PacketToServerHandler {


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    public static Packet build(String timestamp, String longitude, String latitude) {
        return new Packet(
                PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getStorageSend().takeNextInternalPacketID(),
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
                Main.getInstance().getStorageSend().takeNextInternalPacketID(),
                timeAndCoords);
    }

    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(@NonNull Packet packet, @NonNull Packet otherPacket) {
        packet.getVars().addAll(otherPacket.getVars()); // just append all timestamp/longitude/latitude orderElements
        Main.getInstance().getStorageSend().getPacketsToSend().remove(otherPacket);
        return true;
    }
}
