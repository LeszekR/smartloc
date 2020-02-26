package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class PacketFromServerHandler_MessagePart extends PacketFromServerHandler {


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketFromServerHandler_MessagePart() {}


    // =============================================================================================
    @Override
    public void received(List<String> vars) {
        MyLog.i(LOG_TAG, "STUB");
    }
}
