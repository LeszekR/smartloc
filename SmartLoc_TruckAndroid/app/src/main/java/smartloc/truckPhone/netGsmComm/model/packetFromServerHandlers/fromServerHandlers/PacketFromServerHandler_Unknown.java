package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class PacketFromServerHandler_Unknown extends PacketFromServerHandler {


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketFromServerHandler_Unknown() {}


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(List<String> vars) {
        MyLog.e(LOG_TAG, "Received unknown packet type.");
    }
}
