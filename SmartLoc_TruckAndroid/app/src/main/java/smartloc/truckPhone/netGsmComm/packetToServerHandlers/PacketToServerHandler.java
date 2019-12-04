package smartloc.truckPhone.netGsmComm.packetToServerHandlers;

import smartloc.truckPhone.netGsmComm.packet.Packet;


//==================================================================================================
public abstract class PacketToServerHandler {

    protected static final String LOG_TAG = "PacketHandler_TO";


    // PUBLIC
    //==============================================================================================
    public abstract boolean tryAbsorb(Packet packet, Packet otherPacket);

    public void sendEventPosition() {

    }
}
