package smartloc.truckphone.info.infoForServer;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;

@Singleton
public class EventReport {

    private final SchedulerPositioned schedulerPositioned;


    public EventReport(
            @NonNull SchedulerPositioned schedulerPositioned,
            @NonNull LocTracker locTracker) {

        this.schedulerPositioned = schedulerPositioned;
    }


    public void sendEventPosition(EEventReport report) {
        schedulerPositioned.scheduleEventReport(report);
    }


    public void sendEventPositionId(EEventReport report, long id) {
        schedulerPositioned.scheduleEventReportId(report, id);
    }
}
