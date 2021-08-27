package smartloc.truckphone.main.controller.main.mainLoop;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.globals.components.model.ProblemArr;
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
                false);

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
    protected void checkRequirements() {
        // TODO 0: - tidy up the mess with requirements categories - what where should be checked
        reqsProblems = appState.checkForReminders();

        // TODO 9: if reqsProblems prevent the rest of tasks from running - stop running remaining tasks here
        serverProblems = appState.checkForServer();
        trackProblems = appState.checkForTracking();

        reminderProblems.clear();
        reminderProblems.addAllElementsUnique(reqsProblems);
        reminderProblems.addAllElementsUnique(serverProblems);
        reminderProblems.addAllElementsUnique(trackProblems);
        boolean runOnStart = reminders.shouldRunOnStart(reminderProblems);
        remindersToggle(reminderProblems, runOnStart, false);
    }

    private void remindersToggle(@Nullable ProblemArr problems, boolean runOnStart, boolean showOkMessage) {

        if (problems == null || problems.isEmpty()) {
            getTask(REMINDERS).setActive(false);
            if (showOkMessage)
                reminders.showReminders(null, true);

//            getTask(REMINDERS_NOTIFICATION).setActive(false);
            info.cancelNotifDialogReminders();

        } else {
            // "runOnStart=true" achieves this: each new reminder makes reminder window appear
            // immediately even if has been shown less than reminders-interval before in MainLoop;
            //
            // "runOnStart=false" will prevent reminder to show immediately if the problems have
            // not changed and reminder-task is enabled already - in which case reminder will be
            // shown at its next interval.
            //
            // MainLoop.setSuccessDependantTask() (TaskRunner impl. method) will keep EMainTask.REMINDER
            // interval short until Reminders dialog is shown successfully - at which moment MainLoop
            // will restore EMainTask.REMINDER.interval to its LoopTask.successInterval

            if (!getTask(REMINDERS).isActive() || runOnStart)
                enableTaskRepsUnlimited(REMINDERS, runOnStart, runOnStart);

//            if (!getTask(REMINDERS_NOTIFICATION).isActive())
//                enableTaskRepsUnlimited(REMINDERS_NOTIFICATION, true, true);
        }
    }

    public void notifReminderShowToggleEnabled(@Nullable ProblemArr problems) {
        reminderProblems.clear();
        reminderProblems.addAllElementsUnique(problems);
        remindersToggle(problems, true, true);
    }

    public void slowDownReminders() {
        getTask(REMINDERS).setInterval(getTask(REMINDERS).successInterval);
    }

    protected void slowDownCheckReqs() {
        // reqsProblems ...
        // TODO 9: only check problems still not checked in checkRequirements
//        serverProblems = ...
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "slowDownCheckReqs", TAG);


//        czy athentication checker wyświetla / nie wyświetla pasek postępu zależnie
//        -	wyświetlić tylko jesli użytkownik ręcznie uruchomił uzyskanie hasła
//
//        przestawić rodo na koniec sprawdzania - żeby można było wysłac na serwer odmowę rodo
//
//        wymagania
//        -	permissions
//        -	phone
//        -	server
//        -	rodo
//
//        scenariusze
//        -	main loop widoczna
//                o	sprawdza wszystko i wrzuca do kolejki wszytkie dialogi
//        -	mail loop niewidoczna
//                o	po pierwszym nie spełnionym - nie sprawdza dalej i wrzuca reminders i notyfikcaję - lub sprawdza do końca ponieważ wszystke robią to samo - uruchamiają reminders i notyfikcaję
//        -	punktowo: autentykacja, permissions
//        -	authentication cechekr
//                o	jeśli już ma firebase i hasło - to ma nie wyświetlić progressbaru
//                o	być może dodać dialog że hjasło już jest - zakóńczono - po pobraniu obu - jeśli pzredtem widoczny był progressbar
//                o	wyświetlać za pierwszym otwarciem / po utracie hasła - przy pierwszej próbie authentication checker ? - a przy kolejnych już nie?
//                o	jeśli przyszedł timeout - nie wyświetlać ponownie - rozwiązać to gdy tiemout powoduje że autentykacja jest wywoływana co chwila
//
//        wątki
//        -	główny (dialogi)
//        -	serwis
//        -	TimerTask
//
//        main loop
//        -	cyklicznie wykonuje
//        -	pierszy task: sprawdza wymagania
//        -	pierwszy task: włącza i wyłącza notyfikację i reminder
//        -	następne taski: same sprawdzają wymagania
//        -	nastepne taski: nie wzbudzają żądania wymagań
//
//        dialogi
//        -	kolejka
//        -	dlatego taki jak reminders - sam sprawdza aktualny stan i się nie wyświetla jeśli fixed
//
//        Wątki -
//        -	czy można wywołać dialog z wątku innego niż główny
//        -	Dialogs = observer
//        -	klasy wywołujące = Observables
//        -	Dialogs dostaje hadler do wątków gdzie


    }


    /**
     * SERVER AND AUTHENTICATION
     */
    // ...........................................................................
    protected void checkServer() {
        // TODO 1: set ProblemArr serverProblems = ... only check problems still not checked in
        //  checkRequirements
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkServer", TAG);
    }

    protected void authentication() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "authentication", TAG);
    }


    /**
     * TRACKING
     */
    // ...........................................................................
    protected void checkTracking() {
        // reqsProblems ...
        // serverProblems ...
        // TODO 9: only check problems still not checked in checkRequirements, checkServer
//        trackProblems = ...
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkTracking", TAG);
    }

    // 1. trackProblems MUST be checked just prior to running this task - it is done by task CHECK_TRACKING
    // 2. LocTracker will not start if current problems make it impossible
    protected void tryStartTracking() {
        locTracker.startTaskLoop(trackProblems);
    }

    protected void autostartTracking() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "autostartTracking", TAG);
    }

    protected void slowDownTracking() {
        locTracker.slowDownTracking();
//        locTracker.setLocSaveInterval();
    }


    /**
     * RELEASE PACKETS WAITING FOR POSITION IN SCHEDULER-POSITIONED-WAITING-ROOM
     */
    // ...........................................................................
    protected void releasePacketsIfLocatingRestored() {
        locTracker.runTaskWithFreshLoc();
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
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trySendNow", TAG);
    }

    protected void trySendRouteViaNetwork() {
        // TODO 9: if async send failed and packets are returned to Storage - immediately enable this LoopTask
        //  or it will NOT be repeated in spite of send failure (this nextRunSetter task should
        //  have 1 rep and while AsyncTask is waiting for http MainLoop may receive
        //  (ILoopTaskSuccessChecker) MainLoop.hasSuccess() = true, what will disableAutoActivation this task. Then
        //  when http response returns with failure the task may be already disabled.
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "trySendRouteViaNetwork", TAG);
    }

    protected void checkOldPackets() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "checkOldPackets", TAG);
    }

    protected void sendOldPacketsNow() {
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
    protected void reminder() {
        // reminderProblems have just been checked in checkRequirements - we just pass the
        // ProblemArr here to save resources and not repeat the check

        if (reminderProblems.size() == 0)
            getTask(REMINDERS).setActive(false);
        else
            reminders.showReminders(reminderProblems, false);
    }

    protected void reminderNotification() {
        // reminderProblems have just been checked in checkRequirements - we just read the
        // ProblemArr here to save resources and not repeat the check

        if (reminderProblems.size() == 0)
            info.cancelNotifDialogReminders();
        else
            info.showNotifReminders();
    }


    protected void deleteOldMsgs() {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "deleteOldMsgs", TAG);
    }
}
