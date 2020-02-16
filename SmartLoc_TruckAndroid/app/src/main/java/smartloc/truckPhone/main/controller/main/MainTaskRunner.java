package smartloc.truckPhone.main.controller.main;

import javax.inject.Inject;

import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.main.model.StorageMain;

public class MainTaskRunner extends TaskRunner {

    private final String TAG = "MainTaskRunner";

    private LocTracker locTracker;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public MainTaskRunner(
            StorageMain storage,
            LocTracker locTracker) {

        super(storage);
        this.locTracker = locTracker;
    }


    // TASKS
    // =============================================================================================
    public enum ETasks {
        CHECK_REQUIREMENTS,
        SLOW_DOWN_CHECK_REQS,

        CHECK_SERVER,
        AUTHENTICATION,

        CHECK_TRACKING,
        START_STOP_TRACKING,
        AUTOSTART_TRACKING,
        SLOW_DOWN_TRACKING,

        TRY_SEND_NOW,
        TRY_SEND_ROUTE_VIA_NETWORK,
        CHECK_OLD_PACKETS,
        SEND_OLD_PACKETS_NOW,

        REMINDER,
        DELETE_OLD_MSGS
    }

    @Override
    protected void createTasks() {
        addNewTask(
                ETasks.SLOW_DOWN_CHECK_REQS,
                Config.SLOW_DOWN_TRACKING_INTERVAL,
                false, null, false, true, false,
                this::slowDownCheckReqs);

        addNewTask(
                ETasks.AUTHENTICATION,
                Config.AUTHENTICATION_INTERVAL,
                false, null, false, false, false,
                this::authentication);

        addNewTask(
                ETasks.START_STOP_TRACKING,
                Config.START_STOP_TRACKING_INTERVAL,
                true, null, false, false, false,
                this::startStopTracking);


        addNewTask(
                ETasks.AUTOSTART_TRACKING,
                Config.AUTOSTART_TRACKING_INTERVAL,
                true, null, true, false, false,
                this::autostartTracking);

        addNewTask(
                ETasks.SLOW_DOWN_TRACKING,
                Config.SLOW_DOWN_TRACKING_INTERVAL,
                false, null, true, false, false,
                this::slowDownTracking);

        addNewTask(
                ETasks.TRY_SEND_NOW,
                Config.TRY_SEND_NOW_INTERVAL,
                true, null, false, false, false,
                this::trySendNow);

        addNewTask(
                ETasks.TRY_SEND_ROUTE_VIA_NETWORK,
                Config.TRY_SEND_ROUTE_VIA_NETWORK_INTERVAL,
                true, null, true, false, false,
                this::trySendRouteViaNetwork);

        addNewTask(
                ETasks.CHECK_OLD_PACKETS,
                Config.CHECK_OLD_PACKETS_INTERVAL,
                true, null, false, false, false,
                this::checkOldPackets);

        addNewTask(
                ETasks.SEND_OLD_PACKETS_NOW,
                Config.SEND_OLD_PACKETS_NOW_INTERVAL,
                false, null, true, false, false,
                this::sendOldPacketsNow);

        addNewTask(
                ETasks.REMINDER,
                Config.REMINDER_INTERVAL,
                false, null, true, false, false,
                this::reminder);

        addNewTask(
                ETasks.DELETE_OLD_MSGS,
                Config.DELETE_OLD_MSGS_INTERVAL,
                true, null, true, false, false,
                this::deleteOldMsgs);
    }


    // PRIVATE CALLBACKS
    // =============================================================================================
    private void slowDownCheckReqs() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "slowDownCheckReqs", TAG);
    }

    private void authentication() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "authentication", TAG);
    }

    private void startStopTracking() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "startStopTracking", TAG);
    }

    private void autostartTracking() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "autostartTracking", TAG);
    }

    private void slowDownTracking() {
        locTracker.setLocSaveInterval();
    }

    private void trySendNow() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trySendNow", TAG);
    }

    private void trySendRouteViaNetwork() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trySendRouteViaNetwork", TAG);
    }

    private void checkOldPackets() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkOldPackets", TAG);
    }

    private void sendOldPacketsNow() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "sendOldPacketsNow", TAG);
    }

    private void reminder() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "reminder", TAG);
    }

    private void deleteOldMsgs() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "deleteOldMsgs", TAG);
    }
}
