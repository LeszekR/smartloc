package smartloc.truckPhone.features.miscServerRequests.controller;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Setter;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;

// =================================================================================================
@Singleton
public class ServerCommandExecutor {

    @Setter
    private SchedulerMailbox schedulerMailbox;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public ServerCommandExecutor (){}

    //----------------------------------------------------------------------------------------------
    public void singlePositionRequest() {
        schedulerMailbox.scheduleSinglePositionReport();
    }
}
