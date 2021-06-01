package smartloc.truckphone.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerFactory;


@Singleton
public class PacketToServerHandler_SmsMissingPartsRequest extends PacketToServerHandler {

    private final PacketToServerFactory packetToServerFactory;

    @Inject
    public PacketToServerHandler_SmsMissingPartsRequest(
            @NonNull PacketToServerFactory packetToServerFactory) {

        this.packetToServerFactory = packetToServerFactory;
    }

    public PacketToServer build(String text, int textMessageID) {
        // TODO 9: finsh implementation
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, this.getClass().getSimpleName());
        // TODO 9: remove temp stub!
        return null;
//        return packetToServerFactory.get(
//                EPacketTypeToServer.SMS_MISSING_PARTS_REQUEST,
//                String.valueOf(textMessageID),
//                text);
    }

    @Override
    public boolean tryAbsorb(PacketToServer packet, PacketToServer otherPacket) {
        return false;
    }
}
