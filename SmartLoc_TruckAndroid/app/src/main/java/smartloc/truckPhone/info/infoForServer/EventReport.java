package smartloc.truckPhone.info.infoForServer;

import java.util.Observable;
import java.util.Observer;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;

//==================================================================================================
@Singleton
public class EventReport implements Observer {

    private LocTracker locTracker;
    private SchedulerPositioned schedulerPositioned;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public EventReport (
            LocTracker locTracker,
            SchedulerPositioned schedulerPositioned) {

        this.locTracker = locTracker;
        this.schedulerPositioned = schedulerPositioned;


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
        // TODO TU PRZERWALEM
//        Packet packet = ...
//        schedulerPositioned.scheduleWithPosition(packet);
    }
}
