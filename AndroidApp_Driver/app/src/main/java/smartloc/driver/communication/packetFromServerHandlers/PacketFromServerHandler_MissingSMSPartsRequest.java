package smartloc.driver.communication.packetFromServerHandlers;

import android.util.Log;

import java.util.List;

public class PacketFromServerHandler_MissingSMSPartsRequest extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        Log.i(LOG_TAG, "STUB");
    }
}
