package smartloc.truckphone.main.controller.main.mainLoop;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.TaskRunner;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingLock;

import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_REMINDERS;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_REMINDERS_NOTIFICATION;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_SLOW_DOWN_TRACKING;
import static smartloc.truckphone.test_helpers.waiting_counters.EWaiter.MainLoop_CHECK_REQUIREMENTS;


@Singleton
public class MainLoop extends TaskRunner<Void> {

    protected final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private final AppState appState;
    private final Info info;
    private final Util util;
    private final LocTracker locTracker;
    private final LocActivator locActivator;
    private final Sender sender;

    private final ProblemArr reminderProblems = new ProblemArr();
    private ProblemArr reqsProblems = null;
    private ProblemArr serverProblems = null;
    private ProblemArr trackProblems = null;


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

        // Will start tracking soon after problems that stopped it have been fixed
        addPermanentTask(
                EMainTask.MAINLOOP_TRY_START_STOP_TRACKING,
                config.INTERVAL_TRY_START_TRACKING,
                null,
                null,
                this::tryStartStopTracking);

        // Will restore tracking ON when timeout for tracking off expired (the user cannot turn
        // tracking off forever - they are forced to set time of tracking restoration; if they
        // want to keep tracking off they must repeat setting the time; the app does not allow
        // the time to be longer that max tracking-off time)
        // TODO 2: make sure that whey turning tracking off the user cannot set tracking restore
        //  time longer that we allow in Config
        addSingleRunTask(
                EMainTask.MAINLOOP_AUTOSTART_TRACKING,
                config.INTERVAL_AUTOSTART_TRACKING,
                null,
                null,
                this::tryAutoStartTracking,
                false);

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


        // MAINLOOP_REMINDERS
        // ...........................................................................
        addRepsUnlimitedTask(
                MAINLOOP_REMINDERS,
                config.INTERVAL_REMINDER,
                config.INTERVAL_FAILED_TASK_COMMON,
                Reminders.class,
                this::reminders,
                false);

        addRepsUnlimitedTask(
                MAINLOOP_REMINDERS_NOTIFICATION,
                config.INTERVAL_CHECK_REQUIREMENTS_NORMAL,
                null,
                null,
                this::remindersNotification,
                false);


        // DELETE OLD PACKETS
        // ...........................................................................
        addPermanentTask(
                EMainTask.MAINLOOP_DELETE_OLD_MSGS,
                config.INTERVAL_DELETE_OLD_MSGS,
                null,
                null,
                this::deleteOldMsgs);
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
        reqsProblems = appState.checkForReminders();

        // TODO 9: if reqsProblems prevent the rest of tasks from running - stop running remaining tasks here
        serverProblems = appState.checkForServer();
        trackProblems = appState.checkForTrackingNow();

        reminderProblems.clear();
        reminderProblems.addAllElementsUnique(reqsProblems);
        reminderProblems.addAllElementsUnique(serverProblems);
        reminderProblems.addAllElementsUnique(trackProblems);
        boolean runOnStart = info.shouldRunRemindersOnStart(reminderProblems);
        remindersToggle(runOnStart);

        // TODO 1: make sure that if tracking is on but gps off - EProblem switch-to-gps is used
        // If tracking has problems they will trigger Reminders. There the user will be
        // reminded about them and get buttons to fix them
        info.trackingAskUpdateStatusNoDialog(trackProblems);

        WaitingLock.unlock(TAG, "checkRequirements_DONE", MainLoop_CHECK_REQUIREMENTS);

        // TODO 1:
        //  przestawić rodo na koniec sprawdzania - żeby można było wysłac na serwer odmowę rodo
        //  wymagania
        //  -	permissions
        //  -	phone
        //  -	server
        //  -	rodo - jesli odmowa - wysłać info na serwer bez pozycji (bo odmowa RODO)
        //  scenariusze
        //  -	main loop widoczna
        //          o	sprawdza wszystko i wrzuca do kolejki wszytkie dialogi
        //  -	mail loop niewidoczna
        //          o	po pierwszym nie spełnionym - nie sprawdza dalej i wrzuca reminders i notyfikcaję -
        //            lub sprawdza do końca ponieważ wszystke robią to samo - uruchamiają reminders i notyfikcaję
        //  -	punktowo: autentykacja, permissions
        //  main loop
        //  -	cyklicznie wykonuje
        //  -	pierszy task: sprawdza wymagania
        //  -	pierwszy task: włącza i wyłącza notyfikację i reminders
        //  -	następne taski: same sprawdzają wymagania
        //  -	nastepne taski: nie wzbudzają żądania wymagań
    }

    private void remindersToggle(boolean runOnStart) {

        if (util.isArrayEmpty(reminderProblems)) {
            getTask(MAINLOOP_REMINDERS).setActive(false);
            getTask(MAINLOOP_REMINDERS_NOTIFICATION).setActive(false);
            info.cancelNotifDialogReminders();

        } else {
            // "runOnStart=true" achieves this: each new reminders makes reminders window appear
            // immediately even if has been shown less than reminders-interval before in MainLoop;
            //
            // "runOnStart=false" will prevent reminders to show immediately if the problems have
            // not changed and reminders-task is enabled already - in which case reminders will be
            // shown at its next interval.
            //
            // MainLoop.setSuccessDependantTask() (TaskRunner impl. method) will keep EMainTask.REMINDER
            // interval short until Reminders dialog is shown successfully - at which moment MainLoop
            // will restore EMainTask.REMINDER.interval to its LoopTask.successInterval

            // Here reminders dialog will be shown (if runOnStart=true then immediately)
//            if (!getTask(MAINLOOP_REMINDERS).isActive() || runOnStart)
            enableTaskRepsUnlimited(MAINLOOP_REMINDERS, runOnStart, runOnStart);

            // Here reminders notification will be shown (if runOnStart=true then immediately)
//            if (!getTask(MAINLOOP_REMINDERS_NOTIFICATION).isActive())
//                enableTaskRepsUnlimited(MAINLOOP_REMINDERS_NOTIFICATION, true, true);
            enableTaskRepsUnlimited(MAINLOOP_REMINDERS_NOTIFICATION, runOnStart, runOnStart);
        }
    }

    public void remindersSetProblemsAndToggle(@Nullable ProblemArr problems) {
        reminderProblems.clear();
        reminderProblems.addAllElementsUnique(problems);
        remindersToggle(true);
    }

    public void slowDownReminders() {
        getTask(MAINLOOP_REMINDERS).setInterval(getTask(MAINLOOP_REMINDERS).successInterval);
    }

    protected void slowDownCheckReqs() {
        // reqsProblems ...
        // TODO 9: only check problems still not checked in checkRequirements
// serverProblems = ...
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "slowDownCheckReqs", TAG);
    }


    /**
     * SERVER AND MAINLOOP_AUTHENTICATION
     */
    // ...........................................................................
    protected void checkServer() {
        // TODO 2: set ProblemArr serverProblems = ... only check problems still not checked in
        //  checkRequirements
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkServer", TAG);
    }

    protected void authentication() {
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "authentication", TAG);
    }


    /**
     * TRACKING
     */
    // ...........................................................................
    protected void checkTracking() {
        // reqsProblems ...
        // serverProblems ...
        // TODO 1:
        //  - keep in storage last status of locating - available / not available
        //  - on change of status save it in storage and send EventReport.LOCATING_ON / OFF
        //  - very important! this EventReport now replaces PostionReport in cases when the
        //  request came while locating was unavailable (because then the PositionReport package
        //  got scrapped and no location info was sent back to the server).

        // TODO 9: only check problems still not checked in checkRequirements, checkServer
// trackProblems = ...
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkTracking", TAG);
    }

    // 1. trackProblems MUST be checked just prior to running this task - it is done by task MAINLOOP_CHECK_TRACKING
    // 2. LocTracker will not start if current problems make it impossible
    protected void tryStartStopTracking() {
        // 1. We start LocTracker here if anything other than tracking off prevented it from running
        //   and now the problems have just been fixed.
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
        locActivator.tryStartStopLocTracker(trackProblems);
    }

    protected void tryAutoStartTracking() {
        locActivator.autoStartTracking(trackProblems);

        // TODO 0: design and code
        //  - separate from button ServerStatus (app can work and gather data in the absence of server conn)
        //  - new button AppStatus
        //  - GREEN if no problems, RED if app has problems, YELLOW if the only problem is GPS off
        //  - the user clicks and gets Reminders dialog to see and fix all app's problems
        //  - Reminders remember the time and will not show in another hour
        //  - (this will allow also to see and fix tracking problems)
        //  - (this will make it possible to see Reminders anytime, not waiting another hour for them to show)
    }

    protected void slowDownTracking() {
        locTracker.slowDownTracking();
    }


    /**
     * RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
     */
    // ...........................................................................
    protected void releaseLocationPacketsOnTimeout() {
        if (getTask(MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT).getNReps() == 1)
            locTracker.releaseWaitingPacketsNow();
    }

    /**
     * Gives a chance to the user to fix tracking problems.
     * <br><br>Waits {@link Config#TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION} for the user
     * to fix them. During the time will try to release packets every {@link Config#INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION}.
     * <br><br>Then
     * <ul>
     *     <li>if locating is restored - calls {@link LocTracker#releasePacketsWaitingForLocation(ProblemArr)}
     *     for it to try get fresh location,</li>
     *     <li>else - releases the packets with any location we can get from {@link LocReceiver#getLastGoodLocation()}</li>.
     * </ul>
     */
    @SuppressWarnings("ConstantConditions")
    protected void releasePacketsOnRestoredLocation() {
        if (appState.isLocatingAvailableCheck())
            // the task will be disabled when its successChecker - waitingRoom - says no more waiting packets
            locTracker.releasePacketsWaitingForLocation(trackProblems);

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
     * MAINLOOP_REMINDERS
     */
    // ...........................................................................
    protected void reminders() {
        // reminderProblems have just been checked in checkRequirements - we just pass the
        // ProblemArr here to save resources and not repeat the check

        if (reminderProblems.size() == 0)
            getTask(MAINLOOP_REMINDERS).setActive(false);
        else
            info.scheduleShowReminders(reminderProblems, false);
    }

    protected void remindersNotification() {
        // reminderProblems have just been checked in checkRequirements - we just read the
        // ProblemArr here to save resources and not repeat the check

        if (reminderProblems.size() == 0)
            info.cancelNotifDialogReminders();
        else
            info.showNotifReminders();
    }


    protected void deleteOldMsgs() {
        // TODO 1: implement method or restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "deleteOldMsgs", TAG);
    }
}
