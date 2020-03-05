package smartloc.truckPhone.features.miscServerRequests.controller;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.NonNull;
import lombok.Setter;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;

// =================================================================================================
@Singleton
public class ServerCommandExecutor {

    @Setter
    private SchedulerPositioned schedulerPositioned;

    private LocTracker locTracker;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public ServerCommandExecutor (
            @NonNull LocTracker locTracker){
        this.locTracker = locTracker;
    }

    // SERVER REQUESTS
    // =============================================================================================
    public void singlePositionRequest() {
        schedulerPositioned.scheduleSinglePositionReport();
    }

    //----------------------------------------------------------------------------------------------
    public void speedUpTracking(long fastTrackingDuration) {
        locTracker.speedUpTracking(fastTrackingDuration);
    }
}
