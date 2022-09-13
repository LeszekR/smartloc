package smartloc.truckphone.main.controller.main.mainLoop;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.LoopTask;
import smartloc.truckphone.globals.components.taskRunner.TaskRunner;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.main.controller.requirements.Requirements;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;

import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_REMINDERS;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_SLOW_DOWN_TRACKING;


@Singleton
public class MainLoop extends TaskRunner<Void> {

    protected final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private final AppState appState;
    private final Info info;
    private final Util util;
    private final LocTracker locTracker;
    private final LocActivator locActivator;
    private final Sender sender;

    private ProblemArr appProblems = null;
    private ProblemArr serverProblems = null;
    private ProblemArr locatingProblems = null;
    private ProblemArr reminderProblems = null;

    final private List<EProblem> reminderProblemsScopeList;
    private LoopTask taskReminders;


    // TODO 0: design and code
    //  - separate from button ServerStatus (app can work and gather data in the absence of server conn)
    //  - new button AppStatus
    //  - GREEN if no problems, RED if app has problems, YELLOW if the only problem is GPS off
    //  - the user clicks and gets Reminders dialog to see and fix all app's problems
    //  - Reminders remember the time and will not show in another hour
    //  - (this will allow also to see and fix tracking problems)
    //  - (this will make it possible to see Reminders anytime, not waiting another hour for them to show)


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
            @NonNull Sender sender,
            @NonNull Util util) {

        super(config, mainStorage, utilsTime, mainLoopEngine, reminders, waitingRoom, sender);

        this.appState = appState;
        this.info = info;
        this.util = util;
        this.locTracker = locTracker;
        this.locActivator = locActivator;
        this.sender = sender;

        reminderProblemsScopeList = Arrays.asList(Requirements.group_REMINDERS);

        setDependencies(locTracker, locActivator, info, reminders);
    }


    /**
     * To be used in test implementations after creating <tt>spy</tt>
     */
    protected void setDependencies(@NonNull LocTracker locTracker,
                                   @NonNull LocActivator locActivator,
                                   @NonNull Info info,
                                   @NonNull Reminders reminders) {

        // MainLoopEngine is set in super
        locTracker.setMainLoop(this);
        locActivator.setMainLoop(this);
        info.setMainLoop(this);
        reminders.setMainLoop(this);
    }

    public long getCheckReqsInterval() {
        return getTask(EMainTask.MAINLOOP_CHECK_REQUIREMENTS).getInterval();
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
                EMainTask.MAINLOOP_CHECK_REQUIREMENTS,
                config.INTERVAL_CHECK_REQUIREMENTS_NORMAL,
                null,
                null,
                this::checkRequirements);

        addSingleRunTask(
                EMainTask.MAINLOOP_SLOW_DOWN_CHECK_REQS,
                config.INTERVAL_SLOW_DOWN_CHECK_REQS,
                null,
                null,
                this::slowDownCheckReqs,
                false);


        // SERVER AND MAINLOOP_AUTHENTICATION
        // ...........................................................................
        addPermanentTask(
                EMainTask.MAINLOOP_CHECK_SERVER,
                config.INTERVAL_CHECK_SERVER,
                null,
                null,
                this::checkServer);

        addRepsUnlimitedTask(
                EMainTask.MAINLOOP_AUTHENTICATION,
                config.INTERVAL_AUTHENTICATION,
                null,
                null,
                this::authentication,
                false);

        // TODO 9: is it possible that checking authentication hangs indefinitely? should it be stopped
        //  then? Or is it sufficient that it only runs when there is network and firebase token is empty?
        //  Check, correct if should.


        // TRACKING
        // ...........................................................................
        addPermanentTask(
                EMainTask.MAINLOOP_CHECK_TRACKING,
                config.INTERVAL_CHECK_TRACKING,
                null,
                null,
                this::checkTracking);

        // Will restore tracking ON when timeout for tracking off expired (the user cannot turn
        // tracking off forever - they are forced to set time of tracking restoration; if they
        // want to keep tracking off they must repeat setting the time; the app does not allow
        // the time to be longer that max tracking-off time)
        // TODO 2: make sure that whey turning tracking off the user cannot set tracking restore
        //  time longer that we allow in Config
//        addSingleRunTask(
//                EMainTask.MAINLOOP_AUTOSTART_TRACKING,
//                config.INTERVAL_AUTOSTART_TRACKING,
//                null,
//                null,
//                this::tryAutoStartTracking,
//                false);

        // Will start tracking soon after problems that stopped it have been fixed
        addPermanentTask(
                EMainTask.MAINLOOP_TRY_START_STOP_TRACKING,
                config.INTERVAL_TRY_START_TRACKING,
                null,
                null,
                this::tryStartStopTracking);

        // Prevents tracking from running fast forever. Any code that speeds-up tracking and fails
        // to slow it down is here supported with auto-slow-down after timeout.
        addSingleRunTask(
                EMainTask.MAINLOOP_SLOW_DOWN_TRACKING,
                config.TIMEOUT_SLOW_DOWN_TRACKING,
                null,
                null,
                this::slowDownTracking,
                false);


        // RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
        // ...........................................................................
        // This task's sole purpose is to call once LocTracker.releasePacketsWaitingForLocation
        // in the case when for any reason LocReceiver failed to call LocTracker.releasePacketsWaitingForLocation
        // (via TaskRunner.runAllTasks) after ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION was activated.
        // RELEASE_PACKETS_WAITING_FOR_POSITION speeds-up LocReceiver and asynchronously waits for
        // it to call LocTracker.releasePacketsWaitingForLocation. This being asynchronous is the
        // reason for us to make sure we never wait indefinitely for the call. In order to avoid it
        // here we create the task which will fire in case timeout expired and this way, by
        // force, will release packets waiting (in vain) for new location (they will go with null
        // location). Therefore timeout before it fires must be longer than LocTracker
        // ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION whose interval is
        // config.INTERVAL_TRACKING_IMMEDIATE.
        // But since TaskRunner optimizes by speeding-up a task if it is due before next loopInterval
        // + INTERVAL_MARGIN it so can happen that simple timeout here is shortened by this
        // mechanism resulting in releasing the waiting packets before LocTracker had the chance
        // to obtain good location for them (e.g. try enough times = Config.N_REPS_ADJUST_LOC_ACCURACY).
        // Hence we do NOT use SingleRunTask. Instead we create task which will run with no action until
        // LocTracker expired its timeout for getting location and then, in the last call, the task
        // will fire release of the packets. See method here: releaseLocationPacketsOnTimeout().
        addRepsLimitedTask(
                EMainTask.MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT,
                config.INTERVAL_RELEASE_LOCATION_PACKETS_ON_TIMEOUT,
                null,
                null,
                this::releaseLocationPacketsOnTimeout,
                0,
                false);

        addRepsLimitedTask(
                EMainTask.MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION,
                config.INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION,
                null,
                null,
                this::releasePacketsOnRestoredLocation,
                0,  // nReps will be set each time the task is enabled in LocTracker
                false);


        // SENDING
        // ...........................................................................
        addPermanentTask(
                EMainTask.MAINLOOP_TRY_SEND_NOW,
                config.INTERVAL_TRY_SEND_NOW,
                null,
                null,
                this::trySendNow);

        addPermanentTask(
                EMainTask.MAINLOOP_TRY_SEND_ROUTE_VIA_NETWORK,
                config.INTERVAL_TRY_SEND_ROUTE_VIA_NETWORK,
                // TODO 9: add success checker, then on fail will try every minute until success
                null,
                null,
                this::trySendRouteViaNetwork);

        addPermanentTask(
                EMainTask.MAINLOOP_CHECK_OLD_PACKETS,
                config.INTERVAL_CHECK_OLD_PACKETS,
                null,
                null,
                this::checkOldPackets);

        addSingleRunTask(
                EMainTask.MAINLOOP_SEND_OLD_PACKETS_NOW,
                config.INTERVAL_SEND_OLD_PACKETS_NOW,
                config.INTERVAL_FAILED_TASK_COMMON,
                Sender.class,
                this::sendOldPacketsNow,
                false);


        // DELETE OLD PACKETS
        // ...........................................................................
        addPermanentTask(
                EMainTask.MAINLOOP_DELETE_OLD_MSGS,
                config.INTERVAL_DELETE_OLD_MSGS,
                null,
                null,
                this::deleteOldMsgs);


        // UPDATE UI
        // ...........................................................................
        addPermanentTask(
                EMainTask.MAINLOOP_UPDATE_UI,
                config.INTERVAL_CHECK_REQUIREMENTS_NORMAL,
                null,
                null,
                this::updateUi);

        addRepsUnlimitedTask(
                MAINLOOP_REMINDERS,
                config.INTERVAL_REMINDER,
                config.INTERVAL_FAILED_TASK_COMMON,
                Reminders.class,
                this::remindersDialog,
                false);

        taskReminders = getTask(MAINLOOP_REMINDERS);
    }

    public void setSlowDownTrackingTimeout(long timeout) {
        getTask(MAINLOOP_SLOW_DOWN_TRACKING).setInterval(timeout);
    }

    public void enableTaskReleasePacketsOnTimeout(boolean runOnStart, boolean taskRestart) {
        enableTaskRepsLimited(
                MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT,
                runOnStart,
                config.N_REPS_RELEASE_LOCATION_PACKETS_ON_TIMEOUT,
                taskRestart);
    }

    /** CALLBACKS */
    // ==============================================================================================

    /**
     * REQUIREMENTS
     */
    // ...........................................................................
    protected void checkRequirements() {
        // TODO 1: - tidy up the mess with requirements categories - what where should be checked
        // TODO 9: if reqsProblems prevent the rest of tasks from running - stop running remaining tasks here

        appProblems = appState.checkForAppRequirements();
        serverProblems = appState.checkForServer();
        locatingProblems = appState.checkForLocatingNow();
    }

    protected void slowDownCheckReqs() {
        // TODO 9: only check problems still not checked in checkRequirements
        // serverProblems = ...
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "slowDownCheckReqs", TAG);
    }


    /**
     * SERVER AND MAINLOOP_AUTHENTICATION
     */
    // ...........................................................................
    protected void checkServer() {
        // TODO 1: remove the method if redundant, checkForServer() is now done in checkRequirements()
//        serverProblems = appState.checkForServer();
    }

    protected void authentication() {
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "authentication", TAG);
    }


    /**
     * TRACKING
     */
    // ...........................................................................
    protected void checkTracking() {
        // TODO 1:
        //  - keep in storage last status of locating - available / not available
        //  - on change of status save it in storage and send EventReport.LOCATING_ON / OFF
        //  - very important! this EventReport now replaces PostionReport in cases when the
        //  request came while locating was unavailable (because then the PositionReport package
        //  got scrapped and no location info was sent back to the server).
    }

//    protected void tryAutoStartTracking() {
//        locActivator.tryAutoStartTracking(locatingProblems);
//
//        if (appState.isTrackingOn()) {
//            if (locatingProblems != null)
//                locatingProblems.remove(EProblem.TRACKING_OFF);
//        }
//    }

    protected void tryStartStopTracking() {
        if (appState.isTrackingOn())
            // 1. We start LocTracker here if anything other than tracking off prevented it from
            // running and now the problems have just been fixed.
            //
            // 2. We stop LocTracker here if the user turned off anything that LocTracker depends on
            // (GPS, permission, etc).
            // We do not want LocTracker to be registered with LocationManager for hours on end
            // in case GPS, permission, etc are off - out of fear that OS might kill the connection
            // (we do not know what OS does in such a case).
            // If we do not stop LocTracker then its engine will keep its var isRunning=true, and
            // that will prevent LocTracker from registering itself with LocationManager. In such
            // scenario LocTracker will simply not start after the user turned GPS back on -
            // LocTrackerEngine will think it is running, while incorrectly since the OS (possibly)
            // will have unregistered it with LocationManager.
            //
            // If LocTracker is running it will NOT be restarted, it will just keep running
            locActivator.tryStartStopLocTracker(locatingProblems);

        else {
            locActivator.tryAutoStartTracking(locatingProblems);

            if (appState.isTrackingOn() && locatingProblems != null)
                locatingProblems.remove(EProblem.TRACKING_OFF);
        }
    }

    protected void slowDownTracking() {
        locTracker.slowDownTracking();
    }


    /**
     * RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
     */
    // ...........................................................................
    @SuppressWarnings("ConstantConditions")
    protected void releaseLocationPacketsOnTimeout() {
        if (getTask(MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT).getNReps() == 1)
            locTracker.releaseWaitingPacketsNow();
    }

    /**
     * Gives a chance to the user to fix tracking problems.
     * <br><br>Waits {@link Config#TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION} for the user
     * to fix them. During the time will try to release packets every
     * {@link Config#INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION}.
     * <br><br>Then
     * <ul>
     *     <li>if locating is restored - calls {@link LocTracker#releasePacketsWaitingForLocation(ProblemArr)}
     *     for it to try get fresh location,</li>
     *     <li>else - releases the packets with any location we can get from
     *     {@link LocReceiver#getLastGoodLocation()}</li>.
     * </ul>
     */
    @SuppressWarnings("ConstantConditions")
    protected void releasePacketsOnRestoredLocation() {
        if (appState.isLocatingAvailableCheck())
            // the task will be disabled when its successChecker - waitingRoom - says no more waiting packets
            locTracker.releasePacketsWaitingForLocation(locatingProblems);

        else if (getTask(MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION).getNReps() == 1) {
            // if this is the last try then we do not wait any longer for fresh location
            locTracker.releaseWaitingPacketsNow();
        }
    }


    /**
     * SENDING
     */
    // ...........................................................................
    protected void trySendNow() {
        // TODO 9: if async send failed and packets are returned to Storage - immediately enable this LoopTask
        //  or it will NOT be repeated in spite of send failure (this nextRunSetter task should
        //  have 1 rep and while AsyncTask is waiting for http MainLoop may receive
        //  (ILoopTaskSuccessChecker) MainLoop.hasSuccess() = true, what will disableAutoActivation this task. Then
        //  when http response returns with failure the task may be already disabled.
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trySendNow", TAG);
    }

    protected void trySendRouteViaNetwork() {
        // TODO 9: if async send failed and packets are returned to Storage - immediately enable this LoopTask
        //  or it will NOT be repeated in spite of send failure (this nextRunSetter task should
        //  have 1 rep and while AsyncTask is waiting for http MainLoop may receive
        //  (ILoopTaskSuccessChecker) MainLoop.hasSuccess() = true, what will disableAutoActivation this task. Then
        //  when http response returns with failure the task may be already disabled.
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trySendRouteViaNetwork", TAG);
    }

    protected void checkOldPackets() {
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkOldPackets", TAG);
    }

    protected void sendOldPacketsNow() {
        // TODO 9: if async send failed and packets are returned to Storage - immediately enable this LoopTask
        //  or it will NOT be repeated in spite of send failure (this nextRunSetter task should
        //  have 1 rep and while AsyncTask is waiting for http MainLoop may receive
        //  (ILoopTaskSuccessChecker) MainLoop.hasSuccess() = true, what will disableAutoActivation this task. Then
        //  when http response returns with failure the task may be already disabled.
        // TODO 9: make sure once sent Sender will return hasSuccess=true regardless of any new packets added to send
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "sendOldPacketsNow", TAG);
    }


    /**
     * DELETE OLD PACKETS
     */
    // ...........................................................................
    protected void deleteOldMsgs() {
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "deleteOldMsgs", TAG);
    }


    /**
     * UPDATE UI
     */
    // ...........................................................................
    protected void updateUi() {
        // If locating has problems we do not show dialog fixLocating here because
        // - either the app is not visible
        // - or remindersDialog will show the problems just now if locating problem list has just
        // changed (Reminders will not show if the problems have not changed and it is still not
        // time to repeat remindersDialog dialog after it was last shown)
        info.trackingAskUpdateStatusNoDialog(locatingProblems);

        // Current state of reminderProblems after LocActivator possibly started LocTracker
        collectReminderProblems(appProblems, serverProblems, locatingProblems);

        // Reminders notification is shown/cancelled independently of reminders dialog. It is shown
        // always when even one reminder problem is found and cancelled when none is.
        final boolean shouldShowRemindersNotif = !util.isArrayEmpty(reminderProblems);
        info.showCancelRemindersNotif(shouldShowRemindersNotif);

        // If
        // - remaindersDialog task is not scheduled in this run of runAllTasks()
        // - but new reminder problems are found
        // - or reminder problems have just been reduced to none
        // remindersDialog() will be run immediately and:
        // - if there are new problems it will show reminders dialog (if the app is visible)
        // - if problems have just been fixed it will remove reminders dialog from Dialogs.dialogQueue
        //
        // MainLoop does NOT show reminders-ok version of the dialog, it is only shown from
        // notification if the user has fixed the problems but MainLoop.runAllTasks() has not yet
        // run to remove the notification.
        final boolean runRemindersNow = info.shouldRunRemindersNow(reminderProblems);
        remindersToggle(runRemindersNow);
    }

    protected void remindersDialog() {
        info.showRemindersDialog(reminderProblems);
    }


    /**
     * REMINDERS TOOLS
     */
    // ==============================================================================================
    public void collectReminderProblems(
            @Nullable ProblemArr appProblems,
            @Nullable ProblemArr serverProblems,
            @Nullable ProblemArr locatingProblems) {

        if (appProblems == null && serverProblems == null && locatingProblems == null)
            reminderProblems = null;

        else {
            if (reminderProblems == null)
                reminderProblems = new ProblemArr();
            else
                reminderProblems.clear();

            reminderProblems.addAllElementsUnique(appProblems);
            reminderProblems.addAllElementsUnique(locatingProblems);
            reminderProblems.addAllElementsUnique(serverProblems);

            for (EProblem problem : reminderProblems) {
                if (!reminderProblemsScopeList.contains(problem))
                    reminderProblems.remove(problem);
            }
        }
    }

    private void remindersToggle(boolean runRemindersTaskNow) {

        if (util.isArrayEmpty(reminderProblems))
            // if MAINLOOP_REMINDERS is in tasksToRun then after this it will not be run
            // because TaskRunner.runAllTasks() checks each task for being active just prior to
            // running it
            taskReminders.setActive(false);

        else if (!taskReminders.isActive())
            // MainLoop.setSuccessDependantTask() (TaskRunner impl. method) will keep EMainTask.REMINDER
            // interval short until Reminders dialog is shown successfully - at which moment MainLoop
            // will restore EMainTask.REMINDER.interval to its LoopTask.successInterval
            enableTaskRepsUnlimited(MAINLOOP_REMINDERS, false, false);

        // "runRemindersTaskNow=true" achieves this: each new remindersDialog makes remindersDialog
        // window appear immediately even if has been shown less than remindersDialog-interval
        // before in MainLoop; it makes the following MAINLOOP_REMINDERS task show the dialog
        //
        // "runRemindersTaskNow=false" will prevent remindersDialog to show immediately if the
        // problems have not changed and remindersDialog-task is enabled already - in which case
        // remindersDialog will be shown at its next interval.
        //
        // We run MAINLOOP_REMINDERS both with reminderProblems full and null - since when null
        // then we want info to cancel the dialog and notification
        if (runRemindersTaskNow)
            // if tasksToRun contain MAINLOOP_REMINDERS then it will be run in runAllTasks now
            // and we do not want it to be run twice back-to-back.
            // We have such cases here:
            // - tasksToRun are empty between runAllTasks() (cleared in TaskRunner.runAllTasks()) - we must call it here
            // - tasksToRun are filled during runAllTasks() but do not contain MAINLOOP_REMINDERS - we must call it here
            // - tasksToRun are filled during runAllTasks() and contain MAINLOOP_REMINDERS - it will run right now anyway
            runTaskInstantly(taskReminders, timeMillisNow());
    }

    public void remindersSetProblemsAndToggle(@Nullable ProblemArr problems) {
        // We set MainLoop.task[MAINLOOP_REMINDERS].interval to successInterval since we are showing
        // remindersDialog right now and remindersDialog' interval depends on showing success - once
        // shown we slow it down. Slowing-down MUST be done before remindersSetProblemsAndToggle
        // since only there mainLoop (as TaskRunner) enables the task (if we have problems) during
        // which it only reads its current interval, never changes it - hence we must set it to
        // slow-interval prior to enabling. And we do not want remindersDialog-task to be run
        // shortly after with fast-interval.
        taskReminders.setInterval(taskReminders.successInterval);

        reminderProblems = problems;
        remindersToggle(true);
    }
}
