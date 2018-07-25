package smartloc.driver.communication.packetFromServerHandlers;

import java.util.List;

import smartloc.driver.utils.MyLog;


public class PacketFromServerHandler_MissingSMSPartsRequest extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        MyLog.i(LOG_TAG, "STUB");
    }
}
