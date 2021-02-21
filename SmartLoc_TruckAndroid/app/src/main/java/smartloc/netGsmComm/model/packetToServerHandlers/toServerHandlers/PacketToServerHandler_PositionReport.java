package smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.features.tracking.model.Position;
import smartloc.netGsmComm.model.SendStorage;
import smartloc.netGsmComm.model.packet.EPacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServer;
import smartloc.netGsmComm.model.packetToServerHandlers.PacketToServerFactory;
import smartloc.utils.debugTools.MyLog;


@Singleton
public class PacketToServerHandler_PositionReport extends PacketToServerHandler {

    private final SendStorage sendStorage;
    private final PacketToServerFactory packetFactory;


    // CONSTRUCTOR
    // ==============================================================================================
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
    public PacketToServer build(@NonNull Position position) {
        return packetFactory.get(
                EPacketToServer.POSITION_REPORT,
                position.getTime(),
                position.getLongitude(),
                position.getLatitude());
    }

    public PacketToServer buildEmpty() {
        return packetFactory.get(EPacketToServer.POSITION_REPORT);
    }

    @NonNull
    public PacketToServer build(List<PacketToServer> packets) {

        List<String> timeAndCoords = new ArrayList<>();

        for (PacketToServer packet : packets) {
            if( packet == null ) {
                MyLog.e(LOG_TAG, "One of the packets we tried to send was null.");
                continue;
            }
            timeAndCoords.addAll(packet.getVars());
        }

        return packetFactory.get(EPacketToServer.POSITION_REPORT, timeAndCoords);
    }

    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(@NonNull PacketToServer packet, @NonNull PacketToServer otherPacket) {
        packet.getVars().addAll(otherPacket.getVars()); // just append all timestamp/longitude/latitude orderElements
        sendStorage.getPacketsToSend().remove(otherPacket);
        return true;
    }
}
