package smartloc.truckPhone.communication.packetFromServerHandlers;

import java.util.List;

import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.tracking.LocationReadSave;


public class PacketFromServerHandler_SpecificRequest extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        String request = vars.get(0);

        if( request == "p" )
            LocationReadSave.saveCurrentLocation();
        else
            MyLog.e(LOG_TAG, "Unknown request (SPECIFIC_REQUEST packet type): " + request);
    }
}
