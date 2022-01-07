package smartloc.truckphone.features.tracking.controller;

import android.location.Location;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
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
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.features.tracking.controller.ELocTask.RELEASE_PACKETS_WITH_POSITION;
import static smartloc.truckphone.info.infoForPhoneUser.controller.Info.EShowAskEnableTracking.DIALOG_ALWAYS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.Info.EShowAskEnableTracking.DIALOG_NEVER;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.RELEASE_PACKETS_IF_TIMEOUT_EXPIRED;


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

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private final AppState appState;
    private final LocStorage locStorage;
    private final LocReceiver locReceiver;
    private final PositionFactory positionFactory;
    private final SchedulerMailbox schedulerMailbox;
    private final SchedulerPositionedWaitingRoom waitingRoom;
    private final Info info;

    @Setter
    private MainLoop mainLoop;

    // protected for tests only - must be accessible in TestLocTracker
    protected Info.EShowAskEnableTracking showProblemsDialog = DIALOG_NEVER;

    /**
     * To try several times for the location to reach desired accuracy - it is adjusted
     * with each consecutive read by the phone
     */
    private int nRepsAdjustAccuracy;


    // CONSTRUCTOR
    //==============================================================================================
    public LocTracker(
            @NonNull Config config,
            @NotNull UtilsTime utilsTime,
            @NonNull AppState appState,
            @NonNull LocStorage locStorage,
            @NonNull LocReceiver locReceiver,
            @NonNull PositionFactory positionFactory,
            @NonNull SchedulerMailbox schedulerMailbox,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull Info info) {

        super(config, locStorage, utilsTime, locReceiver, waitingRoom);

        this.appState = appState;
        this.locReceiver = locReceiver;
        this.locStorage = locStorage;
        this.schedulerMailbox = schedulerMailbox;
        this.positionFactory = positionFactory;
        this.waitingRoom = waitingRoom;
        this.info = info;

        isInputNullable = true;

        // Circular dependency for LocReceiver to call runAllTasks(location) callback here
        locReceiver.setListener(this);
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
                RELEASE_PACKETS_WITH_POSITION,
                config.INTERVAL_RELEASE_PACKETS_WITH_LOCATION,
                SchedulerPositionedWaitingRoom.class,
                this::releaseWaitingPacketsTaskCallback,
                false);
    }

    @Override
    @Nullable
    protected ProblemArr checkProblems() {
        ProblemArr problems = appState.checkForTracking();
        if (!locReceiver.isLocatingAvailable(problems))
            info.askTrackingUpdateStatus(
                    R.string.dialog_enable_tracking_loctracker,
                    R.string.dialog_enable_tracking_all_fixed,
                    problems,
                    showProblemsDialog);
        return problems;
    }

    @Override
    public final void stop() {
        super.stop();
        releaseWaitingPacketsNow();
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
    protected void saveNewPosition() {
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
    protected void releaseWaitingPacketsTaskCallback() {
        nRepsAdjustAccuracy -= 1;
        boolean doRelease = input == null
                || nRepsAdjustAccuracy == 0
                || (input.hasAccuracy() && input.getAccuracy() <= config.MIN_LOCATION_ACCURACY);

        if (doRelease) {
            waitingRoom.sendAllPackets(input);

            // After release no packets are waiting - we disable the task
            if (locStorage.getPacketsWaitingForPosition().isEmpty()) {
                nRepsAdjustAccuracy = 0;
                mainLoop.disableTask(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED);
            }

            // In case new packet waiting for location was scheduled right after waitingRoom released
            // previous ones but before this method returned. In this case we must continue trying to
            // release to send the new packet. Otherwise it will have to wait indefinitely for next call
            // to release packets waiting for position.
            else {
                nRepsAdjustAccuracy = config.N_REPS_ADJUST_LOC_ACCURACY;
                mainLoop.enableTaskSingleRun(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED, false, true);
            }
        }
    }

    /**
     * Only to be called on LocTracker stop - to release any packets waiting for location.
     * Must be done at this moment, because otherwise when LocTracker is started after some time
     * the task {@link ELocTask#RELEASE_PACKETS_WITH_POSITION} would be active and would
     * run on {@link LocTracker#startTaskLoop(ProblemArr)} what would result in sending
     * location-sensitive packets with possibly huge delay and with completely wrong location.
     */
    public void releaseWaitingPacketsNow() {

        // We only use the last location if the user consents to it
        if (appState.isTrackingOn())
            // if the last location is not good - null-location will be provided by LocReceiver
            waitingRoom.sendAllPackets(locReceiver.getLastGoodLocation());
        else
            waitingRoom.sendAllPackets(null);

        // Here release may be called not by LocationManager but by other class. If this is because
        // LocationManager may not have started, then it is MainLoop is forcing the release.
        // In such a case we disable the task to avoid it staying active with no packets waiting
        // for position. This will also call readjustment of LocationManager interval.
        disableTask(RELEASE_PACKETS_WITH_POSITION);
        mainLoop.disableTask(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED);
    }


    /** RUN TASK IMMEDIATELY WITH FRESH LOCATION - GET THE LOCATION IF NECESSARY */
    // ==============================================================================================

    /**
     * Runs {@link ELocTask#RELEASE_PACKETS_WITH_POSITION} immediately with either fresh or
     * <tt>null Position</tt> according to the following:
     * <p><br>
     * <ul><li>
     * If has no fresh <tt>Location</tt> but can get one now:
     * <br>1. enables <tt>RELEASE_PACKETS_WAITING_FOR_POSITION</tt> task (this speeds up <tt>LocReceiver</tt> to get the new location as soon as possible),
     * <br>2. enables <tt>MainLoop.RELEASE_PACKETS_IF_TIMEOUT_EXPIRED</tt> task as safety-timeout
     * (read on below for explanation)
     * <br>3. the moment fresh <tt>Location</tt> is delivered by the <tt>{@link LocReceiver}</tt> calls
     * <tt>runAllTasks</tt> => which will call <tt>RELEASE_PACKETS_WAITING_FOR_POSITION.callback</tt>
     * => which will set <tt>{@link Location}</tt> in every <tt>{@link PacketToServer}</tt> waiting in
     * <tt>{@link SchedulerPositionedWaitingRoom}</tt> for fresh location and then call <tt>{@link Sender}</tt>
     * to try and them all immediately.</li>
     * <br>
     * <li>
     * Else if has fresh enough <tt>Location</tt>:
     * <br>then runs the task's callback
     * using this <tt>location</tt> - <tt>Location</tt> is considered fresh when its
     * <tt>timestamp</tt> is no older than <tt>{@link Config#MAX_AGE_LAST_LOC}</tt>.</li>
     * <p><br>
     * <li>
     * Else if locating is unavailable for any reason:
     * <br>then runs the task's callback using null
     * location.</li>
     * </ul>
     * <p><br>
     * <tt>MainLoop.RELEASE_PACKETS_IF_TIMEOUT_EXPIRED</tt> will
     * <br>1. wait for {@link Config#TIMEOUT_RELEASE_PACKETS_WITH_LOCATION}
     * <br>2. if by the time the timeout expired it has not been disabled then it calls once
     * <tt>LocTracker.RELEASE_PACKETS_WAITING_FOR_POSITION.callback</tt>
     * <br>3. now all packets waiting for location get released - either with last location (if fresh
     * enough can be provided by {@link LocReceiver}) or with null location.
     * <br>This is a safety-valve for cases when <tt>LocReceiver</tt>, who should call
     * {@link LocTracker#releaseWaitingPacketsTaskCallback()} fails to do so for any reason.
     */
    public void releasePacketsWaitingForPosition() {

        // We can get fresh location.
        // 1. We activate task RELEASE_PACKETS_WAITING_FOR_POSITION
        // 2. We activate MainLoop.RELEASE_PACKETS_IF_TIMEOUT_EXPIRED (in repeatReleaseIfTimeout)
        //    It starts waiting 30s (or whatever is set in Config.INTERVAL_TIMEOUT_WAIT_FOR_LOCATION).
        //    When this timeout expires and we did not get new location- we will run the task's
        //    callback with null location (look above).
        //    This is for cases when before location is provided (asynchronously, by LocReceiver)
        //    it became blocked by some problem (like GPS switch-off or whatever). This way
        //    we guarantee MainLoop will repeat call to releasePacketsWaitingForPosition after timeout.
        //    If location comes before timeout then MainLoop.RELEASE_PACKETS_IF_TIMEOUT_EXPIRED
        //    will be turned off in repeatReleaseIfTimeout(false) - see the following code.
        if (locReceiver.isLocatingAvailable(checkProblems())) {

            // check the 0 - not to restart on another call if it is already running
            if (nRepsAdjustAccuracy == 0)
                nRepsAdjustAccuracy = config.N_REPS_ADJUST_LOC_ACCURACY;

            enableTaskSingleRun(RELEASE_PACKETS_WITH_POSITION, false, false);
            mainLoop.enableTaskSingleRun(RELEASE_PACKETS_IF_TIMEOUT_EXPIRED, false, false);
        }

        // Locating is unavailable - we try to use last good location. We:
        // - use the last good location right away and do not speed-up LocTracker (to save resources).
        // - if we have no last good location - null will be provided
        // - if we have no last good location - show the user dialog demanding they fix location
        // problems
        // - turn off MainLoop.RELEASE_PACKETS_IF_TIMEOUT_EXPIRED()
        else {
            releaseWaitingPacketsNow();

            if (locReceiver.getLastGoodLocation() == null)
                checkShowProblemsDialog();
        }
    }


    /** SPEED-UP, SLOW-DOWN TRACKING */
    // ==============================================================================================

    /**
     * <p>1. Enables <tt>MainLoop's</tt> task <tt>SLOW_DOWN_TRACKING</tt> which will
     * automatically slow down tracking to <tt>{@link Config#INTERVAL_TRACKING_SLOW}</tt>
     * after shorter of times:
     * <br>  - <tt>fastTrackingDurationSec</tt>
     * <br>  - <tt>{@link Config#TIMEOUT_SLOW_DOWN_TRACKING}</tt>
     * <br><br> 2. Sets <tt>SAVE_POSITION</tt> task interval to <tt>{@link Config#INTERVAL_TRACKING_FAST}</tt>
     * <br><br>3. Adjusts <tt>loopInterval</tt> - via {@link TaskRunner#enableTaskRepsLimited(IELoopTask, boolean, Integer, boolean)}.     *
     *
     * @param fastTrackingDurationSec time in s for which server asked for tracking to keep fast frequency
     */
    public void speedUpTracking(long fastTrackingDurationSec) {
        long durationSec = Math.min(fastTrackingDurationSec, config.TIMEOUT_SLOW_DOWN_TRACKING / 1000);
        long endTimestamp = (timeSecondsNow() + durationSec);
        locStorage.setTimeEndFastTracking(endTimestamp);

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
