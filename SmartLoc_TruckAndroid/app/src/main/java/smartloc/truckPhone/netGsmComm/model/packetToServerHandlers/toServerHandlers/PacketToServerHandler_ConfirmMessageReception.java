package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerFactory;


//==================================================================================================
@Singleton
public class PacketToServerHandler_ConfirmMessageReception extends PacketToServerHandler {

    private PacketToServerFactory packetToServerFactory;
    private PacketUtil packetUtil;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_ConfirmMessageReception(
            @NonNull PacketToServerFactory packetToServerFactory,
            @NonNull PacketUtil packetUtil) {

        this.packetToServerFactory = packetToServerFactory;
        this.packetUtil = packetUtil;
    }


    // PUBLIC
    //==============================================================================================
    public Packet build(int textMessageID) {
        return packetToServerFactory.getWithEmptyCoords(
                EPacketToServer.CONFIRMED_MESSAGE_RECEPTION,
                String.valueOf(textMessageID));
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(@NonNull Packet packet, @NonNull Packet otherPacket) {
        return packetUtil.absorbOneStringPacket(packet, otherPacket);
    }
}
