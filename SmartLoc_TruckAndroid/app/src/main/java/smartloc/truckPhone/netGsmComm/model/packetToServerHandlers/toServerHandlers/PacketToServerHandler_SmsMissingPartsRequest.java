package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerFactory;


//==================================================================================================
@Singleton
public class PacketToServerHandler_SmsMissingPartsRequest extends PacketToServerHandler {

    private PacketToServerFactory packetToServerFactory;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_SmsMissingPartsRequest(
            @NonNull PacketToServerFactory packetToServerFactory) {

        this.packetToServerFactory = packetToServerFactory;
    }


    // PUBLIC
    //==============================================================================================
    public Packet build(String text, int textMessageID) {
        // TODO finsh implementation
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, this.getClass().getSimpleName());
//        return packetToServerFactory.get(
//                EPacketTypeToServer.SMS_MISSING_PARTS_REQUEST,
//                String.valueOf(textMessageID),
//                text);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return false;
    }
}
