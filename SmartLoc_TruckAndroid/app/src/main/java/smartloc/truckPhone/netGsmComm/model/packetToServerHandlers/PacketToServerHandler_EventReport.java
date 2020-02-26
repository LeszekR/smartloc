package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketFactory;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;


//==================================================================================================
@Singleton
public class PacketToServerHandler_EventReport extends PacketToServerHandler {

    private PacketFactory packetFactory;
    private PacketUtil packetUtil;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandler_EventReport(
            @NonNull PacketFactory packetFactory,
            @NonNull PacketUtil packetUtil) {

        this.packetFactory = packetFactory;
        this.packetUtil = packetUtil;
    }


    // PUBLIC
    //==============================================================================================
    public Packet build(String eventSymbol) {
        return packetFactory.get(EPacketTypeToServer.EVENT_REPORT, eventSymbol);
    }
    
    // ---------------------------------------------------------------------------------------------
    public Packet build(String eventSymbol, String id) {
        return packetFactory.get(EPacketTypeToServer.EVENT_REPORT, eventSymbol, id);
    }


    // PACKET TO SERVER HANDLER
    //==============================================================================================
    @Override
    public boolean tryAbsorb(Packet packet, Packet otherPacket) {
        return packetUtil.absorbOneStringPacket(packet, otherPacket);
    }

}
