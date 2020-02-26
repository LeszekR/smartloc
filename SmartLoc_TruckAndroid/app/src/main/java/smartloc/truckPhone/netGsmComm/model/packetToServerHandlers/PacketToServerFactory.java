package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;


// =================================================================================================
@Singleton
public class PacketToServerFactory {


    private final String TAG = getClass().getSimpleName();

    private SendStorage sendStorage;
    private PacketUtil packetUtil;

    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerFactory(
            @NonNull SendStorage sendStorage,
            @NonNull PacketUtil packetUtil) {

        this.sendStorage = sendStorage;
        this.packetUtil = packetUtil;
    }


    // PUBLIC
    // =============================================================================================
    public Packet get(EPacketTypeToServer ePacketTypeToServer, List<String> vars) {
        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                false,
                null,
                ePacketTypeToServer);
        packet.setVars(vars);
        return packet;
    }

    //----------------------------------------------------------------------------------------------
    public Packet get(EPacketTypeToServer ePacketTypeToServer, String... vars) {
        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                false,
                null,
                ePacketTypeToServer);
        packetUtil.addVars(packet, vars);
        return packet;
    }
}
