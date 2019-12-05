package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import smartloc.truckPhone.netGsmComm.model.packet.Packet;


//==================================================================================================
public abstract class PacketToServerHandler {

    protected static final String LOG_TAG = "PacketHandler_TO";


    // PUBLIC
    //==============================================================================================
    public abstract boolean tryAbsorb(Packet packet, Packet otherPacket);

    public void sendEventPosition() {

    }
}
