package smartloc.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.netGsmComm.model.packet.EPacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServerFactory;
import smartloc.netGsmComm.model.packet.PacketToServerUtil;


@Singleton
public class PacketToServerHandler_ConfirmMessageReception extends PacketToServerHandler {

    private final PacketToServerFactory packetToServerFactory;
    private final PacketToServerUtil packetToServerUtil;

    @Inject
    public PacketToServerHandler_ConfirmMessageReception(
            @NonNull PacketToServerFactory packetToServerFactory,
            @NonNull PacketToServerUtil packetToServerUtil) {

        this.packetToServerFactory = packetToServerFactory;
        this.packetToServerUtil = packetToServerUtil;
    }

    public PacketToServer build(int textMessageID) {
        return packetToServerFactory.getWithEmptyCoords(
                EPacketToServer.CONFIRMED_MESSAGE_RECEPTION,
                String.valueOf(textMessageID));
    }

    @Override
    public boolean tryAbsorb(@NonNull PacketToServer packet, @NonNull PacketToServer otherPacket) {
        return packetToServerUtil.absorbOneStringPacket(packet, otherPacket);
    }
}
