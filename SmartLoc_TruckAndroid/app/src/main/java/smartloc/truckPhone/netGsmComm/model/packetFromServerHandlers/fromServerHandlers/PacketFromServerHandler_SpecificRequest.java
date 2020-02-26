package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class PacketFromServerHandler_SpecificRequest extends PacketFromServerHandler {

    private ServerCommandExecutor serverCommandExecutor;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketFromServerHandler_SpecificRequest(
            @NonNull ServerCommandExecutor serverCommandExecutor) {

        this.serverCommandExecutor = serverCommandExecutor;
    }


    // =============================================================================================
    @Override
    public void received(@NonNull List<String> vars) {
        String request = vars.get(0);

        switch (request) {
            case "p":
                serverCommandExecutor.singlePositionRequest();
                break;
            default:
                MyLog.e(LOG_TAG, "Unknown request (SPECIFIC_REQUEST packet type): " + request);
        }
    }
}
