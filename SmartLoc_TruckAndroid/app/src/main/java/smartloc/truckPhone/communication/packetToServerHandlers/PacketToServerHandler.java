package smartloc.truckPhone.communication.packetToServerHandlers;

import smartloc.truckPhone.communication.packet.Packet;


//==================================================================================================
public abstract class PacketToServerHandler {

    protected static final String LOG_TAG = "PacketHandler_TO";


    // PUBLIC
    //==============================================================================================
    public abstract boolean tryAbsorb(Packet packet, Packet otherPacket);

    public void sendEventPosition() {

    }
}
