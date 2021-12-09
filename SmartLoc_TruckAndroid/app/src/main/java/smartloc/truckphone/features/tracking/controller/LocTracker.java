package smartloc.truckphone.features.tracking.controller;

import android.location.Location;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.features.tracking.controller.locProvider.LocProvider;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.TaskRunner;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.utils.debugTools.MyLog;

import static smartloc.truckphone.info.infoForPhoneUser.controller.Info.EShowAskEnableTracking.DIALOG_ALWAYS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.Info.EShowAskEnableTracking.DIALOG_NEVER;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.RELEASE_PACKETS_IF_LOCATING_RESTORED;


/**
 * MECHANIZM REJESTROWANIA POZYCJI:<br>
 * 1. metoda Main.init()-> LocTracker.startTracking() uruchamia
 * serwis Android, który cyklicznie wywołuje callback LocationTrackerProvider.onLocationChanged()
 * <br><br>
 * 2. ten callback wykonuje czynności gdy upłynie wymagany okres od ostatniego odczytu pozycji
 * oraz zmiana pozycji przekroczy próg zadeklarowany w Cofig.java:<br>
 * - zapamiętuje najnowszą odczytana pozycję<br>
 * - wywołuje LocationReadSave_receiver.saveCurrentLocation() - zapisuje odczytaną
 * pozycję w schedulerze aby została później wysłana
 * <br><br>
 * 3. pozycja zapamiętana w ten sposób:<br>
 * - w LocationTrackerProvider'ze - jest odczytywana przez inne metody, które
 * potrzebują dostać aktualną pozycję - np metoda wysyłająca wiadomość, pobiera tu pozycję<br>
 * - w schedulerMailbox'sie - jest umieszczana w array z pozycjami i innymi wiadomościami
 * do wysłania (Packet'ami) a następnie wysyłana do serwera przez schedulerMailbox.update()
 * <br><br>
 */
@Singleton
public class LocTracker extends TaskRunner<Location> {

    private final String TAG = "LocTracker";

    private final AppState appState;
    private final LocStorage locStorage;
    private final LocProvider locProvider;
    private final PositionFactory positionFactory;
    private final SchedulerMailbox schedulerMailbox;
    private final SchedulerPositionedWaitingRoom waitingRoom;
    private final Info info;

    @Setter
    private MainLoop mainLoop;

    private Info.EShowAskEnableTracking showProblemsDialog = DIALOG_NEVER;


    // CONSTRUCTOR
    //==============================================================================================
    public LocTracker(
            @NonNull Config config,
            @NotNull UtilsTime utilsTime,
            @NonNull AppState appState,
            @NonNull LocStorage locStorage,
            @NonNull LocProvider locProvider,
            @NonNull PositionFactory positionFactory,
            @NonNull SchedulerMailbox schedulerMailbox,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull Info info) {

        super(config, locStorage, utilsTime, locProvider, waitingRoom);

        this.config = config;
        this.appState = appState;
        this.locProvider = locProvider;
        this.locStorage = locStorage;
        this.schedulerMailbox = schedulerMailbox;
        this.positionFactory = positionFactory;
        this.waitingRoom = waitingRoom;
        this.info = info;

        isInputNullable = true;

        // Circular dependency for LocProvider to call runAllTasks(location) callback here
        locProvider.setListener(this);
    }


    /**
     * TASK_RUNNER
     */
    //==============================================================================================
    @Override
    protected void createTasks() {
        addRepsUnlimitedTask(
                ELocTask.SAVE_POSITION,
                config.INTERVAL_TRACKING_SLOW,
                null,
                this::saveNewPosition,
                false);

        addSingleRunTask(
                ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION,
                config.INTERVAL_TRACKING_IMMEDIATE,
                SchedulerPositionedWaitingRoom.class,
                this::releaseWaitingPackets,
                false);
    }

    @Override
    protected ProblemArr checkProblems() {
        ProblemArr problems = appState.checkForTracking();
        info.askTrackingUpdateStatus(
                R.string.dialog_enable_tracking_loctracker,
                R.string.dialog_enable_tracking_all_fixed,
                problems,
                showProblemsDialog);
        return problems;
    }

    private void checkShowProblemsDialog() {
        // checkProblems is implementation of abstract TaskRunner.checkProblems() - therefore we
        // cannot pass showProblemsDialog as argument there, so we set the flag instead and then
        // call checkProblems()
        showProblemsDialog = DIALOG_ALWAYS;
        checkProblems();
        showProblemsDialog = DIALOG_NEVER;
    }


    /** TASK CALLBACKS */
    // ==============================================================================================

    /**
     * SAVE POSTION
     */
    private void saveNewPosition() {
        schedulerMailbox.savePosition(positionFactory.getWithShortTimestamp(input));

        // TODO test-cleanup: usunąc po testach
        Position position = positionFactory.getWithShortTimestamp(input);
        MyLog.d(TAG, "NEW LOCATION: time: " + position.getTime() + ", lat: " + position.getLatitude() + ", lng: " + position.getLongitude());
    }


    /** RELEASE PACKETS WAITING FOR FRESH LOCATION */

    /**
     * Called in <tt>runAllFreshLocTasks</tt>.
     * <br><br>
     * When this callback finished then <tt>runAllFreshLocTasks</tt> will take care of adjusting
     * the <tt>LocTracker'S</tt> location-read interval to shortest interval of all its active
     * <tt>LocTask</tt>s.
     * <br><br>
     * Makes <tt>{@link SchedulerPositionedWaitingRoom}</tt> release all <tt>{@link smartloc.truckphone.netGsmComm.model.packet.PacketToServer}s</tt>
     * waiting for <tt>{@link Position}</tt> with currently best obtainable <tt>Location</tt> .
     */
    private void releaseWaitingPackets() {
        // The following line must NOT be moved to LocTracker since this method
        // is called asynchronously as callback to onLocationChanged from LocProvider.
        // We can stop waiting for location only after releasing packets, what happens here and
        // is not controlled by LocTracker.
        repeatUntilTrackingProblemsFixed(false);
        waitingRoom.sendAllPackets(input);
    }


    /** RUN TASK IMMEDIATELY WITH FRESH LOCATION - GET THE LOCATION IF NECESSARY */
    // ==============================================================================================

    /**
     * Runs task immediately with either fresh or <tt>null Position</tt> according to the following:
     * <p><br>
     * If the user turned tracking off - then runs the <tt>LoopTask.callback</tt> using null
     * location.
     * <p><br>
     * Else if has fresh enough <tt>Location</tt> - then runs the {@link ELocTask#RELEASE_PACKETS_WAITING_FOR_POSITION}
     * using this <tt>location</tt> - <tt>Location</tt> is considered fresh when its
     * <tt>timestamp</tt> is no older than <tt>{@link Config#MAX_AGE_LAST_LOC}</tt>.
     * <p><br>
     * Else if has no fresh <tt>Location</tt> but can get one now:
     * <br>1. enables <tt>RELEASE_PACKETS_WITH_POSITION</tt> task,
     * <br>2. speeds up <tt>LocProvider</tt> to get the new location as soon as possible,
     * <br>3. the moment fresh <tt>Location</tt> is delivered by the <tt>{@link LocProvider}</tt> calls
     * <tt>runAllTasks</tt> => which will call <tt>RELEASE_PACKETS_WITH_POSITION.callback</tt>
     * => which will set <tt>{@link Location}</tt> in every <tt>{@link smartloc.truckphone.netGsmComm.model.packet.PacketToServer}</tt> waiting in
     * <tt>{@link SchedulerPositionedWaitingRoom}</tt> for fresh location and then call <tt>{@link Sender}</tt>
     * to try and them all immediately.
     * <p><br>
     * If this is not the first call and timeout of waiting for fresh location expired
     * (the timeout is set in <tt>{@link Config#TRACK_WAIT_FOR_FRESH_LOC_TIMEOUT}</tt>)
     * and getting fresh location is still impossible - calls the <tt>LoopTask.callback</tt>
     * with <tt>Location = null</tt>.
     * <p><br>
     * Else if timeout has not run yet - does nothing (will be called again by <tt>{@link MainLoop}</tt>).
     * <p><br>
     * Finally if it is the first call and previous conditions were not fulfilled - activates
     * waiting for fresh location by setting timeout in <tt>{@link LocStorage}</tt> and activating
     * <tt>{@link MainLoop}.RELEASE_PACKETS_IF_LOCATING_RESTORED</tt> task.
     */
    public void releasePacketsWaitingForPosition() {

        // No fresh location but we can get one.
        // We activate repeatUntilTrackingProblemsFixed = we activate MainLoop.RELEASE_PACKETS_IF_LOCATING_RESTORED
        // It starts waiting 5 min (or whatever is set in Config) for the user to fix problems.
        // Only when this timeout expires and still locating is unavailable - we will run the task
        // with null location (look above).
        // This is for cases when before location is provided (asynchronously, by LocProvider)
        // it became blocked by some problem (like GPS switch-off or whatever). This way
        // we guarantee MainLoop will continue attempts to run tasks by repeatedly calling
        // runTasksWithFreshLoc() until fresh loc is provided or timeout expired.
        if (locProvider.isLocatingAvailable(checkProblems())) {
            releasePacketsWhenLocationComes();
        }

        // We have fresh location. We use it and do not speed-up LocTracker saving energy.
        else if (getLastLocation() != null) {
            releasePacketsNow(getLastLocation());
        }

        // No fresh location and we can't get one at the moment, and:
        // - either no current Position request is pending in SchedulerPositionedWaitingRoom
        // - or we have waited full timeout (approx. 5 min), and problems are still not fixed.
        // We:
        // - run tasks with null location.
        // - turn off MainLoop.RELEASE_PACKETS_IF_LOCATING_RESTORED()
        else if (!appState.hasFreshLocationRequest() || finishedWaitingForLocation()) {
            releasePacketsNow(null);
        }

        // No fresh location and we can't get one at the moment and
        // Current Position request is pending in SchedulerPositionedWaitingRoom.
        // We show the user dialog demanding they fix location problems. (The dialog will only show
        // if the app is visible, otherwise it will be scheduled in dialogQueue - this is taken care of in Dialogs).
        // We activate repeatUntilTrackingProblemsFixed (explained above) to guarantee repeated attempts here.
        else {
            checkShowProblemsDialog();
            releasePacketsWhenLocationComes();
        }
    }

    private void releasePacketsNow(Location location) {
        runTask(ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION, location);
        repeatUntilTrackingProblemsFixed(false);
    }

    private void releasePacketsWhenLocationComes() {
        enableTaskSingleRun(ELocTask.RELEASE_PACKETS_WAITING_FOR_POSITION, false, false);
        repeatUntilTrackingProblemsFixed(true);
    }

    /**
     * Makes app repeat for the user to fix problems with getting fresh location.
     * <br><br>
     * This gives <tt>Packets</tt> waiting for being sent with fresh <tt>Position</tt>
     * the chance to receive it whenever for some reason <tt>LocTracker</tt> does not have fresh one
     * and can not receive one at the moment.
     * <br><br>
     * The waiting is done in {@link MainLoop} by repeatedly calling {@link LocTracker#releasePacketsWaitingForPosition()}
     * and is stopped the moment fresh <tt>Location</tt> is obtained. <br>
     * During the repeat {@link LocTracker#releasePacketsWaitingForPosition()} does nothing until it gets fresh
     * <tt>Location</tt>.
     * <br><br>
     * Waiting time is set in <tt>{@link Config#TRACK_WAIT_FOR_FRESH_LOC_TIMEOUT}</tt>.
     * It should be in the region of 5 min. Once it expired {@link LocTracker#releasePacketsWaitingForPosition()}
     * releases packets waiting for position with <tt>Location</tt> <tt>null</tt>.
     *
     * @param repeat <tt>true</tt>: start waiting | <tt>false</tt>: stop waiting
     */
    // TODO 2: possibly trackingAutoActivator will start LocTracker soon after all its problems
    //  have been fixed. Then repeatUntilTrackingProblemsFixed will be redundant since LocTracker tasks will start
    //  immediately then including RELEASE_PACKETS_WAITING_FOR_POSITION
    private void repeatUntilTrackingProblemsFixed(boolean repeat) {

        if (repeat && !isWaitingForFreshLocation()) {
            final long timeout = timeMillisNow() + config.TRACK_WAIT_FOR_FRESH_LOC_TIMEOUT;
            locStorage.setTimeoutWaitFreshLoc(timeout);
            mainLoop.enableTaskSingleRun(RELEASE_PACKETS_IF_LOCATING_RESTORED, false, false);

        } else {
            locStorage.setTimeoutWaitFreshLoc(-1);
            mainLoop.disableTask(RELEASE_PACKETS_IF_LOCATING_RESTORED);
        }
    }

    private boolean isWaitingForFreshLocation() {
        return locStorage.getTimeoutWaitFreshLoc() > 0;
    }

    private boolean finishedWaitingForLocation() {
        return timeMillisNow() > locStorage.getTimeoutWaitFreshLoc();
    }

    @Nullable
    public Location getLastLocation() {
        return locProvider.getLastGoodLocation();
    }


    /** SPEED-UP, SLOW-DOWN TRACKING */
    // ==============================================================================================

    /**
     * <p>1. Enables <tt>MainLoop's</tt> task <tt>SLOW_DOWN_TRACKING</tt> which will
     * automatically slow down tracking to <tt>{@link Config#INTERVAL_TRACKING_SLOW}</tt>
     * after shorter of times:
     * <br>  - <tt>fastTrackDuration</tt>
     * <br>  - <tt>{@link Config#TRACK_FAST_MAX_DURATION}</tt>
     * <br><br> 2. Sets <tt>SAVE_POSITION</tt> task interval to <tt>{@link Config#INTERVAL_TRACKING_FAST}</tt>
     * <br><br>3. Adjusts <tt>loopInterval</tt>
     *
     * @param fastTrackDuration time in s for which server asked for tracking to keep fast frequency
     */
    public void speedUpTracking(long fastTrackDuration) {
        // TODO 0: check units!!  ms mixed with s ?? with min??
        long extension = Math.min(fastTrackDuration, config.TRACK_FAST_MAX_DURATION);
        long endTime = timeMillisNow() + extension; // TODO? extension * 1000 ? ... * 3600000 ?
        locStorage.setTimeEndFastTracking(endTime);

        mainLoop.enableTaskSingleRun(EMainTask.SLOW_DOWN_TRACKING, false, true);

        getTask(ELocTask.SAVE_POSITION).setInterval(config.INTERVAL_TRACKING_FAST);
        enableTaskRepsUnlimited(ELocTask.SAVE_POSITION, true, true);
    }

    public void slowDownTracking() {
        getTask(ELocTask.SAVE_POSITION).setInterval(config.INTERVAL_TRACKING_SLOW);
        enableTaskRepsUnlimited(ELocTask.SAVE_POSITION, false, true);

        mainLoop.disableTask(EMainTask.SLOW_DOWN_TRACKING);
    }
}
