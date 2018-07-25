package smartloc.driver.communication.packetFromServerHandlers;

import java.util.List;

import smartloc.driver.utils.MyLog;


//==================================================================================================
public class PacketFromServerHandler_Unknown extends PacketFromServerHandler {


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(List<String> vars) {
        MyLog.e(LOG_TAG, "Received unknown packet type.");
    }
}
