package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers;

import java.util.List;


//==================================================================================================
public abstract class PacketFromServerHandler {

    //Constants
    protected static final String LOG_TAG = "PacketHandler_FROM";

    public abstract void received(List<String> vars);
}
