package smartloc.truckPhone.main.controller.main.mainLoop;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.exceptions.EProdException;
import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.main.model.MainStorage;
import smartloc.truckPhone.utils.Util;


// =================================================================================================
@Singleton
public class MainLoop extends TaskRunner<Void> {

    private final String TAG = "MainLoop";

    private LocTracker locTracker;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public MainLoop(
            @NonNull Config config,
            @NonNull MainStorage mainStorage,
            @NonNull MainLoopTimer mainLoopTimer,
            @NonNull LocTracker locTracker,
            @NonNull Util util) {

        super(config, mainStorage, mainLoopTimer, util);
        this.locTracker = locTracker;

        // This creates circular dependency.
        // Yet it makes it possible for LocTracker to disable task SLOW_DOWN_TRACKING.
        locTracker.setMainLoop(this);
    }


    // TASK RUNNER
    // =============================================================================================
    @Override
    protected void createTasks() {
        addNewTask(
                EMainTask.SLOW_DOWN_CHECK_REQS,
                config.SLOW_DOWN_TRACKING_INTERVAL,
                false, null, false, true,
                this::slowDownCheckReqs);

        addNewTask(
                EMainTask.AUTHENTICATION,
                config.AUTHENTICATION_INTERVAL,
                false, null, false, false,
                this::authentication);

        addNewTask(
                EMainTask.START_STOP_TRACKING,
                config.START_STOP_TRACKING_INTERVAL,
                true, null, false, false,
                this::startStopTracking);

        addNewTask(
                EMainTask.RELEASE_PACKETS_IF_LOCATING_RESTORED,
                config.CHECK_LOCATING_RESTORED,
                false, null, true, false,
                this::releasePacketsIfLocatingRestored);

        addNewTask(
                EMainTask.AUTOSTART_TRACKING,
                config.AUTOSTART_TRACKING_INTERVAL,
                true, null, true, false,
                this::autostartTracking);

        addNewTask(
                EMainTask.SLOW_DOWN_TRACKING,
                config.SLOW_DOWN_TRACKING_INTERVAL,
                false, null, true, false,
                this::slowDownTracking);

        addNewTask(
                EMainTask.TRY_SEND_NOW,
                config.TRY_SEND_NOW_INTERVAL,
                true, null, false, false,
                this::trySendNow);

        addNewTask(
                EMainTask.TRY_SEND_ROUTE_VIA_NETWORK,
                config.TRY_SEND_ROUTE_VIA_NETWORK_INTERVAL,
                true, null, true, false,
                this::trySendRouteViaNetwork);

        addNewTask(
                EMainTask.CHECK_OLD_PACKETS,
                config.CHECK_OLD_PACKETS_INTERVAL,
                true, null, false, false,
                this::checkOldPackets);

        addNewTask(
                EMainTask.SEND_OLD_PACKETS_NOW,
                config.SEND_OLD_PACKETS_NOW_INTERVAL,
                false, null, true, false,
                this::sendOldPacketsNow);

        addNewTask(
                EMainTask.REMINDER,
                config.REMINDER_INTERVAL,
                false, null, true, false,
                this::reminder);

        addNewTask(
                EMainTask.DELETE_OLD_MSGS,
                config.DELETE_OLD_MSGS_INTERVAL,
                true, null, true, false,
                this::deleteOldMsgs);
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    protected void enableUnfinishedTasks() {
        // TODO when all is implemented - check for tasks that do not activate automatically and do it here
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    protected void disableFinishedTasks() {
        // TODO when all is implemented - check for tasks that do not deactivate automatically and do it here
    }

    // ---------------------------------------------------------------------------------------------
    /**
     * <tt>{@link MainLoopTimer}</tt> is .... (timer?) - does depend on any factors to run.
     *
     * @return <tt>null</tt>
     */
    @Override
    protected ProblemArr checkProblems() {
        return null;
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
