package smartloc.truckPhone.info.infoForServer;

import java.util.Observable;
import java.util.Observer;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.features.tracking.controller.locTaskRunner.ELocTask;
import smartloc.truckPhone.features.tracking.controller.LocTracker;

@Singleton
public class EventReport implements Observer {

    private LocTracker locTracker;
    private EventTaskRunner eventTaskRunner;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public EventReport (
            LocTracker locTracker,
            EventTaskRunner eventTaskRunner) {

        this.locTracker = locTracker;
        this.eventTaskRunner = eventTaskRunner;


        // This creates circular dependency.
        // Yet it makes it possible for LocTracker to report its switching off.
        locTracker.setEventReport(this);
    }

    // ----------------------------------------------------------------------------------------------
    // TODO decide whether keep separate update() and sendEventPosition() or just update()
    @Override
    public void update(Observable o, Object arg) {
        sendEventPosition((EEventTask) arg);
    }

    // ----------------------------------------------------------------------------------------------
    public void sendEventPosition (EEventTask id) {
        eventTaskRunner.enableOneRunTask(EEventTask.TRACKING_OFF);
        locTracker.runTaskWithFreshLoc(ELocTask.TASKS_EVENT_REPORT);
    }
}
