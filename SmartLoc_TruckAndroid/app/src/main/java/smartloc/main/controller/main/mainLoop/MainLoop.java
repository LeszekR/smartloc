package smartloc.main.controller.main.mainLoop;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.features.tracking.controller.LocActivator;
import smartloc.features.tracking.controller.LocTracker;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.globals.components.taskRunner.TaskRunner;
import smartloc.globals.configuration.Config;
import smartloc.globals.utils.UtilsTime;
import smartloc.info.infoForPhoneUser.controller.reminders.Reminders;
import smartloc.main.model.AppState;
import smartloc.main.model.MainStorage;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;


// ==================================================================================================
@Singleton
public class MainLoop extends TaskRunner<Void> {

    private final String TAG = "MainLoop";

    private final AppState appState;
    private final LocTracker locTracker;
    private final LocActivator locActivator;
    private final Reminders reminders;
    private final SchedulerPositionedWaitingRoom waitingRoom;
    private final Sender sender;


    private final ProblemArr reqsProblems = null;
    private final ProblemArr serverProblems = null;
    private final ProblemArr trackProblems = null;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public MainLoop(
            @NonNull Config config,
            @NotNull UtilsTime utilsTime,
            @NonNull AppState appState,
            @NonNull MainStorage mainStorage,
            @NonNull MainLoopEngine mainLoopEngine,
            @NonNull LocTracker locTracker,
            @NonNull LocActivator locActivator,
            @NonNull Reminders reminders,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull Sender sender) {

        super(config, mainStorage, utilsTime, mainLoopEngine);

        this.appState = appState;
        this.locTracker = locTracker;
        this.locActivator = locActivator;
        this.reminders = reminders;
        this.waitingRoom = waitingRoom;
        this.sender = sender;

//        setCircularDependencies(locTracker, locActivator);
    }

//
//    private void setCircularDependencies(@NonNull LocTracker locTracker, @NonNull LocActivator locActivator) {
//        // For LocTracker to disable task SLOW_DOWN_TRACKING.
//        locTracker.setMainLoop(this);
//
//        // For LocActivator to start MainLoop counting time to activating LocTracker again.
//        // Could be avoided by separating LocActivator with LocDeactivator - left both actions in
//        // one class for better code clarity for now.
//        locActivator.setMainLoop(this);
//    }


    // TASK RUNNER
    // ==============================================================================================
    /**
     * <tt>{@link MainLoopEngine}</tt> is .... (timer?) - does depend on any factors to run.
     * @return <tt>null</tt>
     */
    @Override
    protected ProblemArr checkProblems() {
        return null;
    }



    @Override
    protected void createTasks(@Nullable ILoopTaskSuccessChecker... runSettersArr) {

        // REQUIREMENTS
        // ...........................................................................
        addPermanentTask(
                EMainTask.CHECK_REQUIREMENTS,
                config.INTERVAL_CHECK_REQUIREMENTS,
                null,
                this::checkRequirements);

        addSingleRunTask(
                EMainTask.SLOW_DOWN_CHECK_REQS,
                config.INTERVAL_SLOW_DOWN_CHECK_REQS,
                null,
                this::slowDownCheckReqs,
                false);


        // SERVER AND AUTHENTICATION
        // ...........................................................................
        addPermanentTask(
                EMainTask.CHECK_SERVER,
                config.INTERVAL_CHECK_SERVER,
                null,
                this::checkServer);

        addRepsUnlimitedTask(
                EMainTask.AUTHENTICATION,
                config.INTERVAL_AUTHENTICATION,
                null,
                this::authentication,
                false);

        // TODO is it possible that checking authentication hangs indefinitely? should it be stopped
        //  then? Or is it sufficient that it only runs when there is network and firebase token is empty?
        //  Check, correct if should.


        // TRACKING
        // ...........................................................................
        addPermanentTask(
                EMainTask.CHECK_TRACKING,
                config.INTERVAL_CHECK_TRACKING,
                null,
                this::checkTracking);

        addPermanentTask(
                EMainTask.TRY_START_TRACKING,
                config.INTERVAL_TRY_START_TRACKING,
                null,
                this::tryStartTracking);

        addSingleRunTask(
                EMainTask.AUTOSTART_TRACKING,
                config.INTERVAL_AUTOSTART_TRACKING,
                null,
                this::autostartTracking,
                true);

        addSingleRunTask(
                EMainTask.SLOW_DOWN_TRACKING,
                config.INTERVAL_SLOW_DOWN_TRACKING,
                null,
                this::slowDownTracking,
                false);


        // RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
        // ...........................................................................
        addSingleRunTask(
                EMainTask.RELEASE_PACKETS_IF_LOCATING_RESTORED,
                config.INTERVAL_CHECK_LOCATING_RESTORED,
                waitingRoom,
                this::releasePacketsIfLocatingRestored,
                false);


        // SENDING
        // ...........................................................................
        addPermanentTask(
                EMainTask.TRY_SEND_NOW,
                config.INTERVAL_TRY_SEND_NOW,
                null,
                this::trySendNow);

        addPermanentTask(
                EMainTask.TRY_SEND_ROUTE_VIA_NETWORK,
                config.INTERVAL_TRY_SEND_ROUTE_VIA_NETWORK,
                // TODO add success checker, then on fail will try every minute until success
                null,
                this::trySendRouteViaNetwork);

        addPermanentTask(
                EMainTask.CHECK_OLD_PACKETS,
                config.INTERVAL_CHECK_OLD_PACKETS,
                null,
                this::checkOldPackets);

        addSingleRunTask(
                EMainTask.SEND_OLD_PACKETS_NOW,
                config.INTERVAL_SEND_OLD_PACKETS_NOW,
                sender,
                this::sendOldPacketsNow,
                false);


        // REMINDERS
        // ...........................................................................
        addRepsUnlimitedTask(
                EMainTask.REMINDER,
                config.INTERVAL_REMINDER,
                reminders,
                this::reminder,
                false);

        addPermanentTask(
                EMainTask.DELETE_OLD_MSGS,
                config.INTERVAL_DELETE_OLD_MSGS,
                null,
                this::deleteOldMsgs);
//
//        // REQUIREMENTS
//        // ...........................................................................
//        addNewTask(
//                EMainTask.CHECK_REQUIREMENTS,
//                config.INTERVAL_CHECK_REQUIREMENTS,
//                true, true, null,
//                null,
//                this::checkRequirements);
//
//        addNewTask(
//                EMainTask.SLOW_DOWN_CHECK_REQS,
//                config.INTERVAL_SLOW_DOWN_CHECK_REQS,
//                false, false, 0,
//                null,
//                this::slowDownCheckReqs);
//
//
//        // SERVER AND AUTHENTICATION
//        // ...........................................................................
//        addNewTask(
//                EMainTask.CHECK_SERVER,
//                config.INTERVAL_CHECK_SERVER,
//                true, false, null,
//                null,
//                this::checkServer);
//
//        addNewTask(
//                EMainTask.AUTHENTICATION,
//                config.INTERVAL_AUTHENTICATION,
//                false, false, null,
//                null,
//                this::authentication);
//
//        // TODO is it possible that checking authentication hangs indefinitely? should it be stopped
//        //  then? Or is it sufficient that it only runs when there is network and firebase token is empty?
//        //  Check, correct if should.
//
//
//        // TRACKING
//        // ...........................................................................
//        addNewTask(
//                EMainTask.CHECK_TRACKING,
//                config.INTERVAL_CHECK_TRACKING,
//                true, true, null,
//                null,
//                this::checkTracking);
//
//        addNewTask(
//                EMainTask.TRY_START_TRACKING,
//                config.INTERVAL_TRY_START_TRACKING,
//                true, false, null,
//                null,
//                this::tryStartTracking);
//
//        addNewTask(
//                EMainTask.AUTOSTART_TRACKING,
//                config.INTERVAL_AUTOSTART_TRACKING,
//                true, false, 0,
//                null,
//                this::autostartTracking);
//
//        addNewTask(
//                EMainTask.SLOW_DOWN_TRACKING,
//                config.INTERVAL_SLOW_DOWN_TRACKING,
//                false, false, 0,
//                null,
//                this::slowDownTracking);
//
//
//        // RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
//        // ...........................................................................
//        addNewTask(
//                EMainTask.RELEASE_PACKETS_IF_LOCATING_RESTORED,
//                config.INTERVAL_CHECK_LOCATING_RESTORED,
//                false, false, 0,
//                waitingRoom,
//                this::releasePacketsIfLocatingRestored);
//
//
//        // SENDING
//        // ...........................................................................
//        addNewTask(
//                EMainTask.TRY_SEND_NOW,
//                config.INTERVAL_TRY_SEND_NOW,
//                true, true, null,
//                null,
//                this::trySendNow);
//
//        addNewTask(
//                EMainTask.TRY_SEND_ROUTE_VIA_NETWORK,
//                config.INTERVAL_TRY_SEND_ROUTE_VIA_NETWORK,
//                true, true, null,
//                // TODO add success checker, then on fail will try every minute until success
//                null,
//                this::trySendRouteViaNetwork);
//
//        addNewTask(
//                EMainTask.CHECK_OLD_PACKETS,
//                config.INTERVAL_CHECK_OLD_PACKETS,
//                true, true, null,
//                null,
//                this::checkOldPackets);
//
//        addNewTask(
//                EMainTask.SEND_OLD_PACKETS_NOW,
//                config.INTERVAL_SEND_OLD_PACKETS_NOW,
//                true, false, null,
//                sender,
//                this::sendOldPacketsNow);
//
//
//        // REMINDERS
//        // ...........................................................................
//        addNewTask(
//                EMainTask.REMINDER,
//                config.INTERVAL_REMINDER,
//                false, false, null,
//                reminders,
//                this::reminder);
//
//        addNewTask(
//                EMainTask.DELETE_OLD_MSGS,
//                config.INTERVAL_DELETE_OLD_MSGS,
//                true, true, null,
//                null,
//                this::deleteOldMsgs);
    }


        // CALLBACKS
    // ==============================================================================================

    // REQUIREMENTS
    // ...........................................................................
    private void checkRequirements() {
        // TODO: set ProblemArr reqsProblems = ...
        // TODO if reqsProblems prevent the rest of tasks from running - stop running remaining tasks here
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkRequirements", TAG);
    }

    private void slowDownCheckReqs() {
        // reqsProblems ...
        // TODO only check problems still not checked in checkRequirements
//        serverProblems = ...
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "slowDownCheckReqs", TAG);
    }


    // SERVER AND AUTHENTICATION
    // ...........................................................................
    private void checkServer() {
        // TODO: set ProblemArr serverProblems = ...
        //  only check problems still not checked in checkRequirements
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkServer", TAG);
    }

    private void authentication() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "authentication", TAG);
    }


    // TRACKING
    // ...........................................................................
    private void checkTracking() {
        // reqsProblems ...
        // serverProblems ...
        // TODO only check problems still not checked in checkRequirements, checkServer
//        trackProblems = ...
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkTracking", TAG);
    }

    // 1. trackProblems MUST be checked just prior to running this task - it is done by task CHECK_TRACKING
    // 2. LocTracker will not start if current problems make it impossible
    private void tryStartTracking() {
        locTracker.startTaskLoop(trackProblems);
    }

    private void autostartTracking() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "autostartTracking", TAG);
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
        // TODO if async send failed and packets are returned to Storage - immediately enable this LoopTask
        //  or it will NOT be repeated in spite of send failure (this nextRunSetter task should
        //  have 1 rep and while AsyncTask is waiting for http MainLoop may receive
        //  (ILoopTaskSuccessChecker) MainLoop.hasSuccess() = true, what will disable this task. Then
        //  when http response returns with failure the task may be already disabled.
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trySendNow", TAG);
    }

    private void trySendRouteViaNetwork() {
        // TODO if async send failed and packets are returned to Storage - immediately enable this LoopTask
        //  or it will NOT be repeated in spite of send failure (this nextRunSetter task should
        //  have 1 rep and while AsyncTask is waiting for http MainLoop may receive
        //  (ILoopTaskSuccessChecker) MainLoop.hasSuccess() = true, what will disable this task. Then
        //  when http response returns with failure the task may be already disabled.
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trySendRouteViaNetwork", TAG);
    }

    private void checkOldPackets() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkOldPackets", TAG);
    }

    private void sendOldPacketsNow() {
        // TODO if async send failed and packets are returned to Storage - immediately enable this LoopTask
        //  or it will NOT be repeated in spite of send failure (this nextRunSetter task should
        //  have 1 rep and while AsyncTask is waiting for http MainLoop may receive
        //  (ILoopTaskSuccessChecker) MainLoop.hasSuccess() = true, what will disable this task. Then
        //  when http response returns with failure the task may be already disabled.
        // TODO make sure once sent Sender will return hasSuccess=true regardless of any new packets added to send
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "sendOldPacketsNow", TAG);
    }


    // REMINDERS
    // ...........................................................................
    private void reminder() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "reminder", TAG);
    }

    private void deleteOldMsgs() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "deleteOldMsgs", TAG);
    }
}
