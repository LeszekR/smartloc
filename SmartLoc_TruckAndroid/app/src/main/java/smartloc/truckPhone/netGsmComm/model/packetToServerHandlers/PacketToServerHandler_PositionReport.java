package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.netGsmComm.model.packet.PacketFactory;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class PacketToServerHandler_PositionReport extends PacketToServerHandler {

    private SendStorage sendStorage;
    private PacketFactory packetFactory;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_PositionReport(
            @NonNull SendStorage sendStorage,
            @NonNull PacketFactory packetFactory) {

        this.sendStorage = sendStorage;
        this.packetFactory = packetFactory;
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @NonNull
    public Packet build(String timestamp, String longitude, String latitude) {
        return packetFactory.get(
                EPacketTypeToServer.POSITION_REPORT,
                sendStorage.takeNextInternalPacketID(),
                timestamp,
                longitude,
                latitude);
    }

    //----------------------------------------------------------------------------------------------
    public Packet buildEmpty() {
        return packetFactory.get(
                EPacketTypeToServer.POSITION_REPORT,
                sendStorage.takeNextInternalPacketID());
    }

    //----------------------------------------------------------------------------------------------
    @NonNull
    public Packet build(List<Packet> packets) {

        List<String> timeAndCoords = new ArrayList<>();

        for (Packet packet : packets) {
            if( packet == null ) {
                MyLog.e(LOG_TAG, "One of the packets we tried to send was null.");
                continue;
            }
            timeAndCoords.addAll(packet.getVars());
        }

        return packetFactory.get(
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
