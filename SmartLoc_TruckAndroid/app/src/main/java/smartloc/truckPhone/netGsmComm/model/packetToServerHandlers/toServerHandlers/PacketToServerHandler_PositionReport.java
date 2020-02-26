package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerFactory;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class PacketToServerHandler_PositionReport extends PacketToServerHandler {

    private SendStorage sendStorage;
    private PacketToServerFactory packetFactory;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_PositionReport(
            @NonNull SendStorage sendStorage,
            @NonNull PacketToServerFactory packetFactory) {

        this.sendStorage = sendStorage;
        this.packetFactory = packetFactory;
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @NonNull
    public Packet build(@NonNull Position position) {
        return packetFactory.get(
                EPacketTypeToServer.POSITION_REPORT,
                position.getTime(),
                position.getLongitude(),
                position.getLatitude());
    }

    //----------------------------------------------------------------------------------------------
    public Packet buildEmpty() {
        return packetFactory.get(EPacketTypeToServer.POSITION_REPORT);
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

        return packetFactory.get(EPacketTypeToServer.POSITION_REPORT, timeAndCoords);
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
