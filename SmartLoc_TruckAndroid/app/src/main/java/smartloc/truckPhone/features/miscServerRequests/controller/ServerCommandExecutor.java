package smartloc.truckPhone.features.miscServerRequests.controller;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;

// =================================================================================================
@Singleton
public class ServerCommandExecutor {

    private SchedulerMailbox schedulerMailbox;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public ServerCommandExecutor (
            @NonNull SchedulerMailbox schedulerMailbox) {

        this.schedulerMailbox = schedulerMailbox;
    }

    //----------------------------------------------------------------------------------------------
    public void singlePositionRequest() {
        schedulerMailbox.scheduleSinglePositionReport();
    }
}
