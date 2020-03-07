package smartloc.truckPhone.info.infoForServer;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;

//==================================================================================================
@Singleton
public class EventReport {

    private SchedulerPositioned schedulerPositioned;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public EventReport(
            @NonNull SchedulerPositioned schedulerPositioned,
            @NonNull LocTracker locTracker) {

        this.schedulerPositioned = schedulerPositioned;

        // This creates circular dependency.
        // It is necessary for LocTracker to report its switching off.
//        locTracker.setEventReport(this);
    }

    // ----------------------------------------------------------------------------------------------
    public void sendEventPosition(EEventReport report) {
        schedulerPositioned.scheduleEventReport(report);
    }

    // ----------------------------------------------------------------------------------------------
    public void sendEventPositionId(EEventReport report, long id) {
        schedulerPositioned.scheduleEventReportId(report, id);
    }
}
