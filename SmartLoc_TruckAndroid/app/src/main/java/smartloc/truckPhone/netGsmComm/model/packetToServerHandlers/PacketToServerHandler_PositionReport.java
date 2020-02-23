package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class PacketToServerHandler_PositionReport extends PacketToServerHandler {
    
    private SendStorage sendStorage;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_PositionReport(@NonNull SendStorage sendStorage) {
        this.sendStorage = sendStorage;
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    public Packet build(String timestamp, String longitude, String latitude) {
        return new Packet(
                EPacketTypeToServer.POSITION_REPORT,
                sendStorage.takeNextInternalPacketID(),
                timestamp,
                longitude,
                latitude);
    }

    //----------------------------------------------------------------------------------------------
    public Packet build(List<Packet> packets) {

        List<String> timeAndCoords = new ArrayList<>();

        for (Packet packet : packets) {
            if( packet == null ) {
                MyLog.e(LOG_TAG, "One of the packets we tried to send was null.");
                continue;
            }
            timeAndCoords.addAll(packet.getVars());
        }

        return new Packet(
                EPacketTypeToServer.POSITION_REPORT,
                sendStorage.takeNextInternalPacketID(),
                timeAndCoords);
    }

    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(@NonNull Packet packet, @NonNull Packet otherPacket) {
        packet.getVars().addAll(otherPacket.getVars()); // just append all timestamp/longitude/latitude orderElements
        sendStorage.getPacketsToSend().remove(otherPacket);
        return true;
    }
}
