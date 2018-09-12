package smartloc.truckPhone.communication.packetFromServerHandlers;

import java.util.List;

import smartloc.truckPhone.utils.MyLog;


public class PacketFromServerHandler_MissingSMSPartsRequest extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        MyLog.i(LOG_TAG, "STUB");
    }
}
