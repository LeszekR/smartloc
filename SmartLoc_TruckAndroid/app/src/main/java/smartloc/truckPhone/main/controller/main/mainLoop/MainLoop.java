package smartloc.truckPhone.main.controller.main.mainLoop;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.exceptions.EProdException;
import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunner;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.MainStorage;
import smartloc.truckPhone.utils.Util;


// =================================================================================================
@Singleton
public class MainLoop extends TaskRunner<Void> {

    private final String TAG = "MainLoop";

    private AppState appState;
    private LocTracker locTracker;

    private ProblemArr reqsProblems = null;
    private ProblemArr serverProblems = null;
    private ProblemArr trackProblems = null;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public MainLoop(
            @NonNull Config config,
            @NonNull AppState appState,
            @NonNull MainStorage mainStorage,
            @NonNull MainLoopTimer mainLoopTimer,
            @NonNull LocTracker locTracker,
            @NonNull Util util) {

        super(config, mainStorage, mainLoopTimer, util);

        this.appState = appState;
        this.locTracker = locTracker;

        // This creates circular dependency.
        // Yet it makes it possible for LocTracker to disable task SLOW_DOWN_TRACKING.
        locTracker.setMainLoop(this);
    }


    // TASK RUNNER
    // =============================================================================================
    /**
     * <tt>{@link MainLoopTimer}</tt> is .... (timer?) - does depend on any factors to run.
     * @return <tt>null</tt>
     */
    @Override
    protected ProblemArr checkProblems() {
        return null;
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
    @Override
    protected void createTasks() {

        // REQUIREMENTS
        // ...........................................................................
        addNewTask(
                EMainTask.CHECK_REQUIREMENTS,
                config.CHECK_REQUIREMENTS_INTERVAL,
                true, null, false, false,
                this::checkRequirements);

        addNewTask(
                EMainTask.SLOW_DOWN_CHECK_REQS,
                config.SLOW_DOWN_CHECK_REQS_INTERVAL,
                false, null, false, false,
                this::slowDownCheckReqs);


        // SERVER AND AUTHENTICATION
        // ...........................................................................
        addNewTask(
                EMainTask.CHECK_SERVER,
                config.CHECK_SERVER_INTERVAL,
                true, null, false, false,
                this::checkServer);

        addNewTask(
                EMainTask.AUTHENTICATION,
                config.AUTHENTICATION_INTERVAL,
                false, null, false, false,
                this::authentication);


        // TRACKING
        // ...........................................................................
        addNewTask(
                EMainTask.CHECK_TRACKING,
                config.CHECK_TRACKING_INTERVAL,
                true, null, false, false,
                this::checkTracking);

        addNewTask(
                EMainTask.TRY_START_TRACKING,
                config.TRY_START_TRACKING_INTERVAL,
                true, null, false, false,
                this::tryStartTracking);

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


        // RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
        // ...........................................................................
        addNewTask(
                EMainTask.RELEASE_PACKETS_IF_LOCATING_RESTORED,
                config.CHECK_LOCATING_RESTORED_INTERVAL,
                false, null, true, false,
                this::releasePacketsIfLocatingRestored);


        // SENDING
        // ...........................................................................
        addNewTask(
                EMainTask.TRY_SEND_NOW,
                config.TRY_SEND_NOW_INTERVAL,
                true, null, false, false,
                this::trySendNow);

        addNewTask(
                EMainTask.TRY_SEND_ROUTE_VIA_NETWORK,
                config.TRY_SEND_ROUTE_VIA_NETWORK_INTERVAL,
                true, null, true, true,
                this::trySendRouteViaNetwork);

        addNewTask(
                EMainTask.CHECK_OLD_PACKETS,
                config.CHECK_OLD_PACKETS_INTERVAL,
                true, null, true, false,
                this::checkOldPackets);

        addNewTask(
                EMainTask.SEND_OLD_PACKETS_NOW,
                config.SEND_OLD_PACKETS_NOW_INTERVAL,
                true, null, true, true,
                this::sendOldPacketsNow);


        // REMINDERS
        // ...........................................................................
        addNewTask(
                EMainTask.REMINDER,
                config.REMINDER_INTERVAL,
                false, null, true, true,
                this::reminder);

        addNewTask(
                EMainTask.DELETE_OLD_MSGS,
                config.DELETE_OLD_MSGS_INTERVAL,
                true, null, true, false,
                this::deleteOldMsgs);
    }



    // CALLBACKS
    // =============================================================================================

    // REQUIREMENTS
    // ...........................................................................
    private void checkRequirements() {
        // TODO: set ProblemArr reqsProblems = ...
        // TODO if reqsProblems prevent the rest of tasks from running - stop running remaining tasks here
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkRequirements", TAG);
    }

    private void slowDownCheckReqs() {
        // reqsProblems ...
        // TODO only check problems still not checked in checkRequirements
//        serverProblems = ...
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "slowDownCheckReqs", TAG);
    }


    // SERVER AND AUTHENTICATION
    // ...........................................................................
    private void checkServer() {
        // TODO: set ProblemArr serverProblems = ...
        //  only check problems still not checked in checkRequirements
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkServer", TAG);
    }

    private void authentication() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "authentication", TAG);
    }


    // TRACKING
    // ...........................................................................
    private void checkTracking() {
        // reqsProblems ...
        // serverProblems ...
        // TODO only check problems still not checked in checkRequirements, checkServer
//        trackProblems = ...
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkTracking", TAG);
    }

    // 1. trackProblems MUST be checked just prior to running this task - it is done by task CHECK_TRACKING
    // 2. LocTracker will not start if current problems make it impossible
    private void tryStartTracking() {
        locTracker.startTaskLoop(trackProblems);
    }

    private void autostartTracking() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "autostartTracking", TAG);
    }

    private void slowDownTracking() {
        locTracker.slowDownTracking();
//        locTracker.setLocSaveInterval();
    }


    // RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
    // ...........................................................................
    private void releasePacketsIfLocatingRestored() {
        locTracker.runTaskWithFreshLoc();
    }


    // SENDING
    // ...........................................................................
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


    // REMINDERS
    // ...........................................................................
    private void reminder() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "reminder", TAG);
    }

    private void deleteOldMsgs() {
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "deleteOldMsgs", TAG);
    }
}
