package smartloc.truckphone.main.controller.main.mainLoop;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.globals.components.problemList.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.TaskRunner;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;

import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.REMINDERS;


@Singleton
public class MainLoop extends TaskRunner<Void> {

    private final String TAG = "MainLoop";

    private final AppState appState;
    private final LocTracker locTracker;
    private final LocActivator locActivator;
    private final Info info;
    private final Reminders reminders;
    private final SchedulerPositionedWaitingRoom waitingRoom;
    private final Sender sender;

    private final ProblemArr reminderProblems = new ProblemArr();
    private ProblemArr reqsProblems = null;
    private ProblemArr serverProblems = null;
    private ProblemArr trackProblems = null;


    //    @Inject
    public MainLoop(
            @NonNull Config config,
            @NotNull UtilsTime utilsTime,
            @NonNull AppState appState,
            @NonNull MainStorage mainStorage,
            @NonNull MainLoopEngine mainLoopEngine,
            @NonNull LocTracker locTracker,
            @NonNull LocActivator locActivator,
            @NonNull Info info,
            @NonNull Reminders reminders,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull Sender sender) {

        super(config, mainStorage, utilsTime, mainLoopEngine, reminders, waitingRoom, sender);

        this.appState = appState;
        this.locTracker = locTracker;
        this.locActivator = locActivator;
        this.info = info;
        this.reminders = reminders;
        this.waitingRoom = waitingRoom;
        this.sender = sender;

        reminders.setMainLoop(this);

//        setCircularDependencies(locTracker, locActivator);
    }

//
//    private void setCircularDependencies(@NonNull LocTracker locTracker, @NonNull LocActivator locActivator) {
//        // For LocTracker to disableAutoActivation task SLOW_DOWN_TRACKING.
//        locTracker.setMainLoop(this);
//
//        // For LocActivator to start MainLoop counting time to activating LocTracker again.
//        // Could be avoided by separating LocActivator with LocDeactivator - left both actions in
//        // one class for better code clarity for now.
//        locActivator.setMainLoop(this);
//    }

    public long getCheckReqsInterval() {
        return getTask(EMainTask.CHECK_REQUIREMENTS).getInterval();
    }

    /** TASK RUNNER */
    // ==============================================================================================

    /**
     * <tt>{@link MainLoopEngine}</tt> is .... (timer?) - does depend on any factors to run.
     *
     * @return <tt>null</tt>
     */
    @Override
    protected ProblemArr checkProblems() {
        return null;
    }

    @Override
    protected void createTasks() {

        // REQUIREMENTS
        // ...........................................................................
        addPermanentTask(
                EMainTask.CHECK_REQUIREMENTS,
                config.INTERVAL_CHECK_REQUIREMENTS_NORMAL,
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

        // TODO 9: is it possible that checking authentication hangs indefinitely? should it be stopped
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
                SchedulerPositionedWaitingRoom.class,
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
                // TODO 9: add success checker, then on fail will try every minute until success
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
                Sender.class,
                this::sendOldPacketsNow,
                false);


        // REMINDERS
        // ...........................................................................
        addRepsUnlimitedTask(
                REMINDERS,
                config.INTERVAL_REMINDER,
                Reminders.class,
                this::reminder,
                false);

        addRepsUnlimitedTask(
                EMainTask.REMINDERS_NOTIFICATION,
                config.INTERVAL_CHECK_REQUIREMENTS_NORMAL,
                null,
                this::reminderNotification,
                false);


        // DELETE OLD PACKETS
        // ...........................................................................
        addPermanentTask(
                EMainTask.DELETE_OLD_MSGS,
                config.INTERVAL_DELETE_OLD_MSGS,
                null,
                this::deleteOldMsgs);
    }


    /** CALLBACKS */
    // ==============================================================================================

    /**
     * REQUIREMENTS
     */
    // ...........................................................................
    public void checkRequirements() {
        // TODO 0: - tidy up the mess with requirements categories - what where should be checked
        reqsProblems = appState.checkRequirementsBase();

        // TODO 9: if reqsProblems prevent the rest of tasks from running - stop running remaining tasks here
        serverProblems = appState.checkForServer();
        trackProblems = appState.checkForTracking();

        reminderProblems.clear();
        reminderProblems.addAllElementsUnique(reqsProblems);
        reminderProblems.addAllElementsUnique(serverProblems);
        reminderProblems.addAllElementsUnique(trackProblems);
        boolean runOnStart = reminders.shouldRunOnStart(reminderProblems);
        reminderToggleEnabled(reminderProblems, runOnStart);
    }

    public void reminderToggleEnabled(@Nullable ProblemArr problems, boolean runOnStart) {
        if (problems == null || problems.isEmpty())
            disableTask(REMINDERS);

        else {
            // "runOnStart=true" achieves this: each new reminder makes reminder window appear
            // immediately even if has been shown less than reminders-interval before in MainLoop;
            //
            // "runOnStart=false" will prevent reminder to show immediately if the problems have
            // not changed and reminder-task is enabled already - in which case reminder will be
            // shown at its next interval.
            //
            // MainLoop (TaskRunner impl.) setSuccessDependantTask() will keep EMainTask.REMINDER
            // interval short until Reminders dialog is shown successfully - at which moment MainLoop
            // will restore EMainTask.REMINDER to its LoopTask.successInterval
            enableTaskRepsUnlimited(REMINDERS, runOnStart, runOnStart);
        }
    }

    public void slowDownReminders() {
        getTask(REMINDERS).setInterval(getTask(REMINDERS).successInterval);
    }

    private void slowDownCheckReqs() {
        // reqsProblems ...
        // TODO 9: only check problems still not checked in checkRequirements
//        serverProblems = ...
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "slowDownCheckReqs", TAG);
    }


    /**
     * SERVER AND AUTHENTICATION
     */
    // ...........................................................................
    private void checkServer() {
        // TODO: set ProblemArr serverProblems = ...
        //  only check problems still not checked in checkRequirements
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkServer", TAG);
    }

    private void authentication() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "authentication", TAG);
    }


    /**
     * TRACKING
     */
    // ...........................................................................
    private void checkTracking() {
        // reqsProblems ...
        // serverProblems ...
        // TODO 9: only check problems still not checked in checkRequirements, checkServer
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


    /**
     * RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
     */
    // ...........................................................................
    private void releasePacketsIfLocatingRestored() {
        locTracker.runTaskWithFreshLoc();
    }


    /**
     * SENDING
     */
    // ...........................................................................
    private void trySendNow() {
        // TODO 9: if async send failed and packets are returned to Storage - immediately enable this LoopTask
        //  or it will NOT be repeated in spite of send failure (this nextRunSetter task should
        //  have 1 rep and while AsyncTask is waiting for http MainLoop may receive
        //  (ILoopTaskSuccessChecker) MainLoop.hasSuccess() = true, what will disableAutoActivation this task. Then
        //  when http response returns with failure the task may be already disabled.
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trySendNow", TAG);
    }

    private void trySendRouteViaNetwork() {
        // TODO 9: if async send failed and packets are returned to Storage - immediately enable this LoopTask
        //  or it will NOT be repeated in spite of send failure (this nextRunSetter task should
        //  have 1 rep and while AsyncTask is waiting for http MainLoop may receive
        //  (ILoopTaskSuccessChecker) MainLoop.hasSuccess() = true, what will disableAutoActivation this task. Then
        //  when http response returns with failure the task may be already disabled.
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trySendRouteViaNetwork", TAG);
    }

    private void checkOldPackets() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkOldPackets", TAG);
    }

    private void sendOldPacketsNow() {
        // TODO 9: if async send failed and packets are returned to Storage - immediately enable this LoopTask
        //  or it will NOT be repeated in spite of send failure (this nextRunSetter task should
        //  have 1 rep and while AsyncTask is waiting for http MainLoop may receive
        //  (ILoopTaskSuccessChecker) MainLoop.hasSuccess() = true, what will disableAutoActivation this task. Then
        //  when http response returns with failure the task may be already disabled.
        // TODO 9: make sure once sent Sender will return hasSuccess=true regardless of any new packets added to send
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "sendOldPacketsNow", TAG);
    }


    /**
     * REMINDERS
     */
    // ...........................................................................
    // TODO 0: test UiAutomator: when reminders disabled, and now enabled with some problems:
    //  - reminders are immediately scheduled at the end of dialogQueue (with empty queue - shown immediately)
    //  - with current problems
    //  - EMainTask.REMINDER interval is initially short (test with app not visible or other dialog on top)
    //  - EMainTask.REMINDER interval becomes long (1 hr) after first show of Reminders dialog (show app / close other dialog)
    //  - MainLoop: next call to show reminders + no new problems => shows only after reminders-interval
    //  - MainLoop: next call to show reminders + some problems fixed => shows only after reminders-interval
    //  - MainLoop: next call to show reminders + has new problems => shows immediately
    //  - MainLoop: subsequent calls have reduced number of problems until zero => at next reminders-interval does not show at all

    // TODO 0: test UiAutomator:
    //  - when app visible - should show (+ return success) + slow down reminders LoopTask in MainLoop
    //  - when app not visible - should not show (+ return no success) + speed up LoopTask in MainLoop
    private void reminder() {
        // reminderProblems have just been checked in checkRequirements - we just pass the
        // ProblemArr here to save resources and not repeat the check
        reminders.showReminders(reminderProblems, false);
    }

    // TODO 0: test reminderNotification - show, cancel
    private void reminderNotification() {
        // reminderProblems have just been checked in checkRequirements - we just pass the
        // ProblemArr here to save resources and not repeat the check
        if (reqsProblems == null)
            info.cancelNotifReminders();
        else
            info.showNotifReminders();
    }


    private void deleteOldMsgs() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "deleteOldMsgs", TAG);
    }
}
