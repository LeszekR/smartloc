package smartloc.driver.communication.packetFromServerHandlers;

import android.util.Log;

import java.util.List;

public class PacketFromServerHandler_Unknown extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        Log.e(LOG_TAG, "Received unknown packet type.");
    }
}
