package smartloc.truckphone.features.tracking.controller;

import android.location.Location;
import android.location.LocationManager;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.TaskRunner;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.features.tracking.controller.ELocTask.LOCTRACK_RELEASE_PACKETS_WITH_LOCATION;
import static smartloc.truckphone.features.tracking.controller.ELocTask.LOCTRACK_SAVE_POSITION;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_NEVER;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT;
import static smartloc.truckphone.main.controller.main.mainLoop.EMainTask.MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION;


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

    @Setter
    private MainLoop mainLoop;

    // protected for tests only - must be accessible in TestLocTracker
    protected EShowAskTracking showProblemsDialog = DIALOG_NEVER;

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
            @NonNull SchedulerPositionedWaitingRoom waitingRoom) {

        super(config, locStorage, utilsTime, locReceiver, waitingRoom);

        this.appState = appState;
        this.locReceiver = locReceiver;
        this.locStorage = locStorage;
        this.schedulerMailbox = schedulerMailbox;
        this.positionFactory = positionFactory;
        this.waitingRoom = waitingRoom;

        isInputNullable = true;
    }


    /**
     * TASK_RUNNER
     */
    //==============================================================================================
    @Override
    protected void createTasks() {
        addPermanentTask(
                LOCTRACK_SAVE_POSITION,
                config.INTERVAL_TRACKING_SLOW,
                null,
                null,
                this::saveNewPosition);

        addSingleRunTask(
                LOCTRACK_RELEASE_PACKETS_WITH_LOCATION,
                config.INTERVAL_RELEASE_PACKETS_WITH_LOCATION,
                config.INTERVAL_RELEASE_PACKETS_WITH_LOCATION,
                SchedulerPositionedWaitingRoom.class,
                this::releaseWaitingPacketsTaskCallback,
                false);
    }

    @Override
    @Nullable
    protected ProblemArr checkProblems() {
        return appState.checkForTrackingNow();
    }

    /**
     * For code clarity - only call this method in {@link LocActivator#tryStartStopLocTracker(ProblemArr)}.
     * This way in case we decide to add any logic to this call (like sending {@link EventReport})
     * it will be done in <tt>LocActivator</tt>, which already is responsible for scheduling
     * {@link EEventReport#TRACKING_ON} and {@link EEventReport#TRACKING_OFF}.
     *
     * @param problems {@link ProblemArr} of problems preventing this <tt>TaskRunner</tt> from running
     */
    @Override
    public /*final*/ void startTaskLoop(@Nullable ProblemArr problems) {
        if (problems == null)
            problems = checkProblems();

        if (appState.isLocatingAvailable(problems)) {
            if (!locReceiver.isRunning())
                super.startTaskLoop(problems);

        } else if (locStorage.getPacketsWaitingForPosition().size() > 0)
            releaseWaitingPacketsNow();
    }

    @Override
    public /*final*/ void stop() {
        super.stop();
        releaseWaitingPacketsNow();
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
        MyLog.d(TAG, "NEW POSITION: time: " + position.getTime() + ", lat: " + position.getLatitude() + ", lng: " + position.getLongitude());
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
        boolean doRelease = (nRepsAdjustAccuracy == 0)
                || (input.hasAccuracy() && input.getAccuracy() <= config.MIN_LOCATION_ACCURACY);

        if (doRelease) {
            waitingRoom.sendAllPackets(input);

            // After release no packets are waiting - we disable the task
            if (locStorage.getPacketsWaitingForPosition().isEmpty()) {
                nRepsAdjustAccuracy = 0; // to unlock setting it next time in releasePacketsWaitingForLocation()
                disableMainLoopLocWaitingTasks();
            }

            // In case new packet waiting for location was scheduled right after waitingRoom released
            // previous ones but before this method returned. In this case MainLoop must continue
            // making sure that releasing packets will be eventually called even if LocationManager
            // fails to call onLocationChanged() ever again.
            else
                mainLoop.enableTaskReleasePacketsOnTimeout(false, true);
//                mainLoop.enableTaskSingleRun(MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT, false, true);
        }
    }

    public void releaseWaitingPacketsNow() {

        // We only use the last location if the user consents to it
        // WARNING: in case releaseWaitingPacketsNow() is called as a consequence of the user
        // just turning location off - perhaps we should send the location here as the last point
        // the user was locatable - consider this, maybe add this feature. Otherwise when the
        // user turns location off EventReport will not carry any information where it happened.
        if (appState.isTrackingOn())
            // if the last location is not good - null-location will be provided by LocReceiver
            waitingRoom.sendAllPackets(locReceiver.getLastGoodLocation());
        else
            waitingRoom.sendAllPackets(null);

        // Here release may be called not by LocationManager but by other class. If this is because
        // LocationManager may not have started, then it is MainLoop who is forcing the release.
        // In such a case we disable the task to avoid it staying active with no packets waiting
        // for position. This will also call readjustment of LocationManager interval.
        disableTask(LOCTRACK_RELEASE_PACKETS_WITH_LOCATION);
        disableMainLoopLocWaitingTasks();
    }

    private void disableMainLoopLocWaitingTasks() {
        mainLoop.disableTask(
                MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT,
                MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION
        );
    }


    /** RUN TASK IMMEDIATELY WITH FRESH LOCATION - GET THE LOCATION IF NECESSARY */
    // ==============================================================================================

    /**
     * Tries to release all <tt>Packets</tt> waiting in {@link SchedulerPositionedWaitingRoom} for
     * <tt>Location</tt> with either fresh or <tt>null Location</tt> according to the following:
     * <p><br>
     * <ul><li>
     * If can get fresh <tt>Location</tt> now:
     * <br>1. enables <tt>RELEASE_PACKETS_WAITING_FOR_POSITION</tt> task (this speeds up <tt>LocReceiver</tt>
     * to get the new location as soon as possible),
     * <br>2. enables <tt>MainLoop.RELEASE_LOCATION_PACKETS_ON_TIMEOUT</tt> task as safety-timeout
     * (read on below for explanation)
     * <br>3. the moment fresh <tt>Location</tt> is delivered by the <tt>{@link LocReceiver}</tt> calls
     * <tt>runAllTasks</tt> => which will call {@link LocTracker#releaseWaitingPacketsTaskCallback}
     * => which will set <tt>{@link Location}</tt> in every <tt>{@link PacketToServer}</tt> waiting in
     * <tt>{@link SchedulerPositionedWaitingRoom}</tt> for fresh location and then call <tt>{@link Sender}</tt>
     * to try and them all immediately.</li>
     * <br> <li>
     * Else if can not get new location but <tt>LocReceiver</tt> has fresh enough <tt>Location</tt>:
     * <br>then runs the task's callback
     * using this <tt>location</tt> - <tt>Location</tt> is considered fresh when its
     * <tt>timestamp</tt> is no older than <tt>{@link Config#MAX_AGE_LAST_LOC}</tt>.</li>
     * <br> <li>
     * Else if locating is unavailable for any reason then:
     * <br>- starts waiting timeout (approx. 1 min) for the user to fix the problems by enabling
     * {@link MainLoop} task {@link EMainTask#MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION}
     * <br>- if locating is restored - {@link MainLoop} will call back <tt>releasePacketsWaitingForLocation</tt>
     * to try and get fresh location
     * <br>- else after the timeout <tt>MainLoop</tt> will call {@link LocTracker#releaseWaitingPacketsNow()}
     * </li></ul>
     * <p><br>
     * Immediately after adding trying to release the packets it shows the user current status of
     * tracking problems:
     * <ul> <li> if problems were found - shows notification and dialog demanding they fix location problems,
     * and updates color of button "Tracking" to red, </li>
     * <li> else - cancels the notification and updates button "Tracking" to green. </li> </ul>
     * <p><br>
     * <tt>EXPLANATION what MainLoop.RELEASE_LOCATION_PACKETS_ON_TIMEOUT</tt> does:
     * <br>1. waits for {@link Config#TIMEOUT_RELEASE_LOCATION_PACKETS_ON_TIMEOUT}
     * <br>2. if by the time the timeout expired it has not been disabled then it calls
     * {@link LocTracker#releaseWaitingPacketsNow()}
     * <br>- now all packets waiting for location get released - either with last location (if fresh
     * enough can be provided by {@link LocReceiver}) or with null location.
     * <br>3. else if packets are released before timeout <tt>LocTracker</tt> disables this
     * <tt>MainLoop</tt> task.
     * <br>This is a safety-valve for cases when <tt>LocReceiver</tt>, who should call
     * {@link LocTracker#releaseWaitingPacketsTaskCallback()} fails to do so for any reason - possibly
     * because independent from us {@link LocationManager} fails to provide location.
     *
     * @param problems
     */
    public void releasePacketsWaitingForLocation(@Nullable ProblemArr problems) {

        // Tracking is off - the user does not want to send any locations now
        // - we release the packets with null location
        // - and turn off all tasks started to get new location
        if (!appState.isTrackingOn())
            releaseWaitingPacketsNow();
            // Tracking is on, we can get fresh location. We:
            // - activate task RELEASE_PACKETS_WAITING_FOR_POSITION
            // - activate MainLoop.RELEASE_LOCATION_PACKETS_ON_TIMEOUT (in repeatReleaseIfTimeout)
            //   It starts waiting 30s (or whatever is set in Config.INTERVAL_TIMEOUT_WAIT_FOR_LOCATION).
            //   When this timeout expires and we did not get new location- we will run the task's
            //   callback with null location (look above).
            //   This is for cases when before location is provided (asynchronously, by LocReceiver)
            //   it became blocked by some problem (like GPS switch-off or whatever). This way
            //   we guarantee MainLoop will repeat call to releasePacketsWaitingForLocation after timeout.
            //   If location comes before timeout then MainLoop.RELEASE_LOCATION_PACKETS_ON_TIMEOUT
            //   will be turned off in repeatReleaseIfTimeout(false) - see the following code.
        else if (appState.isLocatingAvailable(problems)) {

            // We
            // - start counting attempts to get location with desired accuracy
            // - check the 0 - not to restart on another call if it is already running
            if (nRepsAdjustAccuracy == 0)
                nRepsAdjustAccuracy = config.N_REPS_ADJUST_LOC_ACCURACY;

            enableTaskSingleRun(LOCTRACK_RELEASE_PACKETS_WITH_LOCATION, false, false);
            mainLoop.enableTaskReleasePacketsOnTimeout(false, false);
//            mainLoop.enableTaskSingleRun(MAINLOOP_RELEASE_LOCATION_PACKETS_ON_TIMEOUT, false, false);
        }

        // Tracking is on, locating is unavailable but we have fresh location. We:
        // - use it and do not restart or speed-up LocTracker (to save resources).
        // - turn off MainLoop.RELEASE_LOCATION_PACKETS_ON_TIMEOUT()
        else if (locReceiver.getLastGoodLocation() != null)
            releaseWaitingPacketsNow();

        // Tracking is on but no fresh location, can't get one at the moment, we need the user to
        // fix the problems. To give them the chance we:
        // - start waiting timeout (approx. 1 min) for the user to fix the problems
        // - after the timeout MainLoop will release the packets waiting no longer
        else {
            mainLoop.enableTaskRepsLimited(
                    EMainTask.MAINLOOP_RELEASE_PACKETS_ON_RESTORED_LOCATION,
                    false,
                    (int) (config.TIMEOUT_RELEASE_PACKETS_ON_RESTORED_LOCATION / config.INTERVAL_RELEASE_PACKETS_ON_RESTORED_LOCATION),
                    false);
        }
    }


    /** SPEED-UP, SLOW-DOWN TRACKING */
    // ==============================================================================================

    /**
     * <p>1. Enables <tt>MainLoop's</tt> task <tt>MAINLOOP_SLOW_DOWN_TRACKING</tt> which will
     * automatically slow down tracking to <tt>{@link Config#INTERVAL_TRACKING_SLOW}</tt>
     * after shorter of times:
     * <br>  - <tt>fastTrackingDurationSec</tt>
     * <br>  - <tt>{@link Config#TIMEOUT_SLOW_DOWN_TRACKING}</tt>
     * <br><br> 2. Sets <tt>LOCTRACK_SAVE_POSITION</tt> task interval to <tt>{@link Config#INTERVAL_TRACKING_FAST}</tt>
     * <br><br>3. Adjusts <tt>loopInterval</tt> - via {@link TaskRunner#enableTaskRepsLimited(IELoopTask, boolean, Integer, boolean)}.     *
     *
     * @param fastTrackingDurationSec time in s for which server asked for tracking to keep fast frequency
     */
    public void speedUpTracking(long fastTrackingDurationSec) {
        long durationSec = Math.min(fastTrackingDurationSec, config.TIMEOUT_SLOW_DOWN_TRACKING / 1000);
        long endTimestamp = (timeSecondsNow() + durationSec);
        locStorage.setTimeEndFastTracking(endTimestamp);

        mainLoop.setSlowDownTrackingTimeout(durationSec);
        mainLoop.enableTaskSingleRun(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING, false, true);

        getTask(LOCTRACK_SAVE_POSITION).setInterval(config.INTERVAL_TRACKING_FAST);
        restartPermanentTask(LOCTRACK_SAVE_POSITION);
    }

    public void slowDownTracking() {
        getTask(LOCTRACK_SAVE_POSITION).setInterval(config.INTERVAL_TRACKING_SLOW);
        restartPermanentTask(LOCTRACK_SAVE_POSITION);

        mainLoop.disableTask(EMainTask.MAINLOOP_SLOW_DOWN_TRACKING);
    }
}
