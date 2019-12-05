package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers;

import java.util.List;

import smartloc.truckPhone.utils.debugTools.MyLog;


public class PacketFromServerHandler_MissingSMSPartsRequest extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        MyLog.i(LOG_TAG, "STUB");
    }
}
