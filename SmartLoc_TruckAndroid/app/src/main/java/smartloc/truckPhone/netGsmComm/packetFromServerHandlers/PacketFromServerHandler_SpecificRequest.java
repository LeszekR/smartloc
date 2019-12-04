package smartloc.truckPhone.netGsmComm.packetFromServerHandlers;

import android.support.annotation.NonNull;

import java.util.List;

import smartloc.truckPhone.utils.debugTools.MyLog;
import smartloc.truckPhone.features.tracking.LocReadSave;


public class PacketFromServerHandler_SpecificRequest extends PacketFromServerHandler {
    @Override
    public void received(@NonNull List<String> vars) {
        String request = vars.get(0);

        if(request.equals("p"))
            LocReadSave.saveCurrentLocation();
        else
            MyLog.e(LOG_TAG, "Unknown request (SPECIFIC_REQUEST packet type): " + request);
    }
}
