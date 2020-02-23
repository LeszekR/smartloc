package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class PacketFromServerHandler_SpecificRequest extends PacketFromServerHandler {

    private LocReadSave locReadSave;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketFromServerHandler_SpecificRequest(LocReadSave locReadSave) {
        this.locReadSave = locReadSave;
    }


    // =============================================================================================
    @Override
    public void received(@NonNull List<String> vars) {
        String request = vars.get(0);

        if(request.equals("p"))
            locReadSave.saveCurrentLocation();
        else
            MyLog.e(LOG_TAG, "Unknown request (SPECIFIC_REQUEST packet type): " + request);
    }
}
