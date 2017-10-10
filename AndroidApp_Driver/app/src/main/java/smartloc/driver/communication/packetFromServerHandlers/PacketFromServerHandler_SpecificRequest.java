package smartloc.driver.communication.packetFromServerHandlers;

import java.util.List;

import smartloc.driver.utils.MyLog;
import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;


public class PacketFromServerHandler_SpecificRequest extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        String request = vars.get(0);

        if( request == "p" )
            LocationReadSave_receiver.saveCurrentLocation();
        else
            MyLog.e(LOG_TAG, "Unknown request (SPECIFIC_REQUEST packet type): " + request);
    }
}
