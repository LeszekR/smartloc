package smartloc.truckphone.info.infoForServer;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;

@Singleton
public class EventReport {

    private final SchedulerPositioned schedulerPositioned;


    public EventReport(@NonNull SchedulerPositioned schedulerPositioned) {
        this.schedulerPositioned = schedulerPositioned;
    }

    public void sendEventPosition(EEventReport report, boolean updateUi) {
        schedulerPositioned.scheduleEventReport(report, updateUi);
    }

    public void sendEventPositionId(EEventReport report, long id, boolean updateUi) {
        schedulerPositioned.scheduleEventReportId(report, id, updateUi);
    }
}
