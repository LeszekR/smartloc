package smartloc.truckPhone.features.miscServerRequests.controller;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Setter;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;

// =================================================================================================
@Singleton
public class ServerCommandExecutor {

    @Setter
    private SchedulerPositioned schedulerPositioned;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public ServerCommandExecutor (){}

    //----------------------------------------------------------------------------------------------
    public void singlePositionRequest() {
        schedulerPositioned.scheduleSinglePositionReport();
    }
}
