package smartloc.truckPhone.info.infoForServer;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.features.tracking.model.PositionFactory;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.model.MainStorage;
import smartloc.truckPhone.utils.Util;

//==================================================================================================
@Singleton
public class EventTaskRunner extends TaskRunner {

    private final String TAG = "EventTaskRunner";

    private Position position;

    private PositionFactory positionFactory;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public EventTaskRunner(
            @NonNull MainStorage storage,
            @NonNull PositionFactory positionFactory,
            @NonNull Util util) {

        super(storage, util);
        this.positionFactory = positionFactory;
    }


    // TASKS
    // =============================================================================================
    @Override
    protected void createTasks() {
        addEventReportTask(EEventReport.APP_START, this::appStart);
        addEventReportTask(EEventReport.APP_STOP, this::appStop);
        addEventReportTask(EEventReport.GEOFENC_IN, this::geofencIn);
        addEventReportTask(EEventReport.GEOFENC_RECEIVED, this::geofencReceived);
        addEventReportTask(EEventReport.LOCATING_OFF, this::locatingOff);
        addEventReportTask(EEventReport.LOCATING_ON, this::locatingOn);
        addEventReportTask(EEventReport.LOCATING_UNAVAILABLE, this::locatingUnavailable);
        addEventReportTask(EEventReport.MESSAGE_READ, this::messageRead);
        addEventReportTask(EEventReport.MESSAGE_RECEIVED, this::messageReceived);
        addEventReportTask(EEventReport.ORDER_READ, this::orderRead);
        addEventReportTask(EEventReport.ORDER_RECEIVED, this::orderReceived);
        addEventReportTask(EEventReport.RODO_ACCEPT, this::rodoAccept);
        addEventReportTask(EEventReport.RODO_DENY, this::rodoDeny);
        addEventReportTask(EEventReport.TRACKING_ON, this::trackingOn);
        addEventReportTask(EEventReport.TRACKING_OFF, this::trackingOff);
    }


    // RUN
    // =============================================================================================
    public void runAllFreshLocTasks(Location location) {
        position = positionFactory.getFull(location);
        runAllTasks();
    }


    // PRIVATE
    // =============================================================================================
    private void addEventReportTask(EEventReport id, Runnable callback) {
        addNewTask(id, Config.TRACKING_FAST_INTERVAL,
                true, null, false, false, false,
                callback);
    }


    // CALLBACKS
    // =============================================================================================
    private void appStop() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "appStop", TAG);
    }

    private void appStart() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "appStart", TAG);
    }

    private void geofencIn() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "geofencIn", TAG);
    }

    private void geofencReceived() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "geofencReceived", TAG);
    }

    private void locatingOff() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "locatingOff", TAG);
    }

    private void locatingOn() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "locatingOn", TAG);
    }

    private void locatingUnavailable() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "locatingUnavailable", TAG);
    }

    private void messageRead() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "messageRead", TAG);
    }

    private void messageReceived() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "messageReceived", TAG);
    }

    private void orderRead() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "orderRead", TAG);
    }

    private void orderReceived() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "orderReceived", TAG);
    }

    private void rodoAccept() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "rodoAccept", TAG);
    }

    private void rodoDeny() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "rodoDeny", TAG);
    }

    private void trackingOff() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trackingOff", TAG);
    }

    private void trackingOn() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trackingOn", TAG);
    }
}
