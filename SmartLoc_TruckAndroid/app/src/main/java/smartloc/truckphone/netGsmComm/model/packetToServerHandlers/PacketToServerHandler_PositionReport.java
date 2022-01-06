package smartloc.truckphone.netGsmComm.model.packetToServerHandlers;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerFactory;
import smartloc.truckphone.testTools.MyLog;


@Singleton
public class PacketToServerHandler_PositionReport extends PacketToServerHandler {

    private final SendStorage sendStorage;
    private final PacketToServerFactory packetToServerFactory;


    @Inject
    public PacketToServerHandler_PositionReport(
            @NonNull SendStorage sendStorage,
            @NonNull PacketToServerFactory packetToServerFactory) {

        this.sendStorage = sendStorage;
        this.packetToServerFactory = packetToServerFactory;
    }

    @NonNull
    public PacketToServer build(@NonNull Position position) {
        return packetToServerFactory.get(
                EPacketToServer.POSITION_REPORT,
                position.getTime(),
                position.getLongitude(),
                position.getLatitude());
    }

    public PacketToServer buildEmpty() {
        final PacketToServer packet = packetToServerFactory.get(EPacketToServer.POSITION_REPORT);
        final ArrayList<String> vars = new ArrayList<>();
        vars.add("");  // empty time
        vars.add("");  // empty longitude
        vars.add("");  // empty latitude
        packet.setVars(vars);
        return packet;
    }

    @NonNull
    public PacketToServer build(List<PacketToServer> packets) {

        List<String> timeAndCoords = new ArrayList<>();

        for (PacketToServer packet : packets) {
            if (packet == null) {
                MyLog.e(LOG_TAG, "One of the packets we tried to send was null.");
                continue;
            }
            timeAndCoords.addAll(packet.getVars());
        }

        return packetToServerFactory.get(EPacketToServer.POSITION_REPORT, timeAndCoords);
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
