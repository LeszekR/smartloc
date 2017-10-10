package smartloc.driver.communication.packetFromServerHandlers;

import android.util.Log;

import java.util.List;

import smartloc.driver.tracking.trackingService.LocationReadSave_receiver;


public class PacketFromServerHandler_SpecificRequest extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        String request = vars.get(0);

        if( request == "p" )
            LocationReadSave_receiver.scheduleCurrentLocationSending();
        else
            Log.e(LOG_TAG, "Unknown request (SPECIFIC_REQUEST packet type): " + request);
    }
}
