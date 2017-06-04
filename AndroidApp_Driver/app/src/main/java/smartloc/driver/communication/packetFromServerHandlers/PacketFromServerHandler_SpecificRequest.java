package smartloc.driver.communication.packetFromServerHandlers;

import android.location.Location;
import android.util.Log;

import java.util.List;

import smartloc.driver.Main;
import smartloc.driver.tracking.LocationSender;
import smartloc.driver.tracking.LocationTracker;

public class PacketFromServerHandler_SpecificRequest extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        String request = vars.get(0);

        if( request == "p" )
            LocationSender.sendCurrentLocationNow();
        else
            Log.e(LOG_TAG, "Unknown request (SPECIFIC_REQUEST packet type): " + request);
    }
}
