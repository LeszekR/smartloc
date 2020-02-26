package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers;

import java.util.List;


//==================================================================================================
public abstract class PacketFromServerHandler {

    protected static final String LOG_TAG = "PacketHandler_FROM";

    public abstract void received(List<String> vars);
}
