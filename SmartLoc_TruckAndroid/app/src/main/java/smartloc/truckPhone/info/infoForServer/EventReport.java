package smartloc.truckPhone.info.infoForServer;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;

//==================================================================================================
@Singleton
public class EventReport {

    private SchedulerMailbox schedulerMailbox;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public EventReport(
            @NonNull SchedulerMailbox schedulerMailbox,
            @NonNull LocTracker locTracker) {

        this.schedulerMailbox = schedulerMailbox;

        // This creates circular dependency.
        // It is necessary for LocTracker to report its switching off.
        locTracker.setEventReport(this);
    }

    // ----------------------------------------------------------------------------------------------
    public void sendEventPosition(EEventReport report) {
        schedulerMailbox.scheduleEventReport(report);
    }

    // ----------------------------------------------------------------------------------------------
    public void sendEventPositionId(EEventReport report, long id) {
        schedulerMailbox.scheduleEventReportId(report, id);
    }
}
