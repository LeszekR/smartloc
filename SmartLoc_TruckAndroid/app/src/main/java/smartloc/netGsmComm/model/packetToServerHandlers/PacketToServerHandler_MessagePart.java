package smartloc.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.netGsmComm.model.packet.PacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServerFactory;


@Singleton
public class PacketToServerHandler_MessagePart extends PacketToServerHandler {

    private final PacketToServerFactory packetToServerFactory;


    @Inject
    public PacketToServerHandler_MessagePart(
            @NonNull PacketToServerFactory packetToServerFactory) {

        this.packetToServerFactory = packetToServerFactory;
    }

    public PacketToServer build(String text, int textMessageID) {
        // TODO: restore => throw MException.getCompositeTo(EProdException.NOT_IMPLEMENTED_METHOD, this.getClass().getSimpleName());
        // TODO remove temp stub!
        return null;
//        return packetToServerFactory.getCompositeTo(
//                EPacketTypeToServer.MESSAGE_PART,
//                String.valueOf(textMessageID),
//                text);
    }

    @Override
    public boolean tryAbsorb(PacketToServer packet, PacketToServer otherPacket) {
        return false;
    }
}
