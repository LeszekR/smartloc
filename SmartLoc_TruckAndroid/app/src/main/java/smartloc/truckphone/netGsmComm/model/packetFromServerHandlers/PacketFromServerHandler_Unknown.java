package smartloc.truckphone.netGsmComm.model.packetFromServerHandlers;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckphone.utils.debugTools.MyLog;


@Singleton
public class PacketFromServerHandler_Unknown extends PacketFromServerHandler {

    @Inject
    public PacketFromServerHandler_Unknown() {}

    @Override
    public void received(List<String> vars) {
        MyLog.e(LOG_TAG, "Received unknown packet type.");
    }
}
