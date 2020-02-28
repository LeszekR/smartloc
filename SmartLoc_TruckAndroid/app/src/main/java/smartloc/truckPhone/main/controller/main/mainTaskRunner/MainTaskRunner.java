package smartloc.truckPhone.main.controller.main.mainTaskRunner;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.model.MainStorage;
import smartloc.truckPhone.utils.Util;

@Singleton
public class MainTaskRunner extends TaskRunner {

    private final String TAG = "MainTaskRunner";

    private LocTracker locTracker;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public MainTaskRunner(
            @NonNull MainStorage storage,
            @NonNull LocTracker locTracker,
            @NonNull Util util) {

        super(storage, util);
        this.locTracker = locTracker;

        // This creates circular dependency.
        // Yet it makes it possible for LocTracker to disable task SLOW_DOWN_TRACKING.
        locTracker.setMainTaskRunner(this);
    }


    // TASKS
    // =============================================================================================
    @Override
    protected void createTasks() {
        addNewTask(
                EMainTask.SLOW_DOWN_CHECK_REQS,
                Config.SLOW_DOWN_TRACKING_INTERVAL,
                false, null, false, true, false,
                this::slowDownCheckReqs);

        addNewTask(
                EMainTask.AUTHENTICATION,
                Config.AUTHENTICATION_INTERVAL,
                false, null, false, false, false,
                this::authentication);

        addNewTask(
                EMainTask.START_STOP_TRACKING,
                Config.START_STOP_TRACKING_INTERVAL,
                true, null, false, false, false,
                this::startStopTracking);

        addNewTask(
                EMainTask.RELEASE_PACKETS_IF_LOCATING_RESTORED,
                Config.CHECK_LOCATING_RESTORED,
                false, null, true, false, false,
                this::releasePacketsIfLocatingRestored);

        addNewTask(
                EMainTask.AUTOSTART_TRACKING,
                Config.AUTOSTART_TRACKING_INTERVAL,
                true, null, true, false, false,
                this::autostartTracking);

        addNewTask(
                EMainTask.SLOW_DOWN_TRACKING,
                Config.SLOW_DOWN_TRACKING_INTERVAL,
                false, null, true, false, false,
                this::slowDownTracking);

        addNewTask(
                EMainTask.TRY_SEND_NOW,
                Config.TRY_SEND_NOW_INTERVAL,
                true, null, false, false, false,
                this::trySendNow);

        addNewTask(
                EMainTask.TRY_SEND_ROUTE_VIA_NETWORK,
                Config.TRY_SEND_ROUTE_VIA_NETWORK_INTERVAL,
                true, null, true, false, false,
                this::trySendRouteViaNetwork);

        addNewTask(
                EMainTask.CHECK_OLD_PACKETS,
                Config.CHECK_OLD_PACKETS_INTERVAL,
                true, null, false, false, false,
                this::checkOldPackets);

        addNewTask(
                EMainTask.SEND_OLD_PACKETS_NOW,
                Config.SEND_OLD_PACKETS_NOW_INTERVAL,
                false, null, true, false, false,
                this::sendOldPacketsNow);

        addNewTask(
                EMainTask.REMINDER,
                Config.REMINDER_INTERVAL,
                false, null, true, false, false,
                this::reminder);

        addNewTask(
                EMainTask.DELETE_OLD_MSGS,
                Config.DELETE_OLD_MSGS_INTERVAL,
                true, null, true, false, false,
                this::deleteOldMsgs);
    }


    // CALLBACKS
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

    private void releasePacketsIfLocatingRestored() {
        locTracker.runTaskWithFreshLoc();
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
