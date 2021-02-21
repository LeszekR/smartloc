package smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.netGsmComm.model.packet.EPacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServer;
import smartloc.netGsmComm.model.packet.PacketUtil;
import smartloc.netGsmComm.model.packetToServerHandlers.PacketToServerFactory;


@Singleton
public class PacketToServerHandler_ConfirmMessageReception extends PacketToServerHandler {

    private final PacketToServerFactory packetToServerFactory;
    private final PacketUtil packetUtil;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public PacketToServerHandler_ConfirmMessageReception(
            @NonNull PacketToServerFactory packetToServerFactory,
            @NonNull PacketUtil packetUtil) {

        this.packetToServerFactory = packetToServerFactory;
        this.packetUtil = packetUtil;
    }


    // PUBLIC
    //==============================================================================================
    public PacketToServer build(int textMessageID) {
        return packetToServerFactory.getWithEmptyCoords(
                EPacketToServer.CONFIRMED_MESSAGE_RECEPTION,
                String.valueOf(textMessageID));
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(@NonNull PacketToServer packet, @NonNull PacketToServer otherPacket) {
        return packetUtil.absorbOneStringPacket(packet, otherPacket);
    }
}
