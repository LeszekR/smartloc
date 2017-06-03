package smartloc.driver.communication.packetFromServerHandlers;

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
            LocationSender.sendLocation(Main.getInstance());
        else
            Log.e(LOG_TAG, "Unknown request (SPECIFIC_REQUEST packet type): " + request);
    }
}
