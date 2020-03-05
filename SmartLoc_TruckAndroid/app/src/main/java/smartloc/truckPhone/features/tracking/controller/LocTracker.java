package smartloc.truckPhone.features.tracking.controller;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckPhone.R;
import smartloc.truckPhone.features.tracking.controller.locProvider.LocProvider;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.features.tracking.model.PositionFactory;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskParams;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunner;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.info.infoForPhoneUser.controller.Info;
import smartloc.truckPhone.info.infoForServer.EventReport;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckPhone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;

import static smartloc.truckPhone.features.tracking.controller.ELocTask.RELEASE_PACKETS_WITH_POSITION;
import static smartloc.truckPhone.features.tracking.controller.ELocTask.SAVE_POSITION;
import static smartloc.truckPhone.main.controller.main.mainLoop.EMainTask.RELEASE_PACKETS_IF_LOCATING_RESTORED;


/**
 * _________________________________________________________<br><br>
 * MECHANIZM REJESTROWANIA POZYCJI:<br>
 * 1. metoda Main.init()-> LocTracker.startTracking() uruchamia
 * serwis Android, który cyklicznie wywołuje callback LocationTrackerProvider.onLocationChanged()
 * <br><br>
 * 2. ten callback wykonuje czynności gdy upłynie wymagany okres od ostatniego odczytu pozycji
 * oraz zmiana pozycji przekroczy próg zadeklarowany w Cofig.java:<br>
 * - zapamiętuje najnowszą odczytana pozycję<br>
 * - wywołuje LocationReadSave_receiver.saveCurrentLocation() - zapisuje odczytaną
 * pozycję w schedulerze aby została później wysłana<br>
 * <br><br>
 * 3. pozycja zapamiętana w ten sposób:<br>
 * - w LocationTrackerProvider'ze - jest odczytywana przez inne metody, które
 * potrzebują dostać aktualną pozycję - np metoda wysyłająca wiadomość, pobiera tu pozycję<br>
 * - w schedulerMailbox'ze - jest umieszczana w array z pozycjami i innymi wiadomościami
 * do wysłania (Packet'ami) a następnie wysyłana do serwera przez schedulerMailbox.update()
 * <br><br>
 */
//==================================================================================================
@Singleton
public class LocTracker extends TaskRunner<Location> {

    private final String TAG = "LocTracker";

    private Main main;
    private AppState appState;
    private Info info;
    private LocStorage locStorage;
    private LocProvider locProvider;
    private PositionFactory positionFactory;
    private SchedulerMailbox schedulerMailbox;
    private SchedulerPositionedWaitingRoom waitingRoom;
    private Util util;

    @Setter private MainLoop mainLoop;
    @Setter
    private EventReport eventReport;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public LocTracker(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull AppState appState,
            @NonNull Info info,
            @NonNull LocStorage locStorage,
            @NonNull LocProvider locProvider,
            @NonNull PositionFactory positionFactory,
            @NonNull SchedulerMailbox schedulerMailbox,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull Util util) {

        super(config, locStorage, locProvider, util);

        this.main = main;
        this.config = config;
        this.appState = appState;
        this.info = info;
        this.locProvider = locProvider;
        this.locStorage = locStorage;
        this.schedulerMailbox = schedulerMailbox;
        this.positionFactory = positionFactory;
        this.waitingRoom = waitingRoom;
        this.util = util;

        // Circular dependency
        // For LocProvider to call runAllTasks(location) callback here
        locProvider.setListener(this);
    }


    // TASK_RUNNER
    //==============================================================================================
    @Override
    protected void createTasks() {
        addNewTask(
                ELocTask.SAVE_POSITION,
                config.TRACKING_SLOW_INTERVAL,
                true, null, true, false,
                this::saveNewPosition);

        addNewTask(
                ELocTask.RELEASE_PACKETS_WITH_POSITION,
                config.TRACKING_IMMEDIATE_INTERVAL,
                false, null, false, false,
                this::releaseWaitingPackets);
    }

    // ----------------------------------------------------------------------------------------------
    @Override
    protected void enableUnfinishedTasks() {
        if (!waitingRoom.isEmpty())
            setTaskActive(RELEASE_PACKETS_WITH_POSITION, true);
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    protected void disableFinishedTasks() {
        if (waitingRoom.isEmpty())
            setTaskActive(RELEASE_PACKETS_WITH_POSITION, false);
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    protected ProblemArr checkProblems() {
        ProblemArr problems = appState.checkForTracking();
        String title = main.getString(R.string.info_title_tracking);
        info.askTrackingUpdateStatus(title, problems, false);
        return problems;
    }


    // TASK CALLBACKS
    // =============================================================================================

    // SAVE POSTION
    // ---------------------------------------------------------------------------------------------
    private void saveNewPosition() {
        schedulerMailbox.savePosition(positionFactory.getShort(input));

        Position position = positionFactory.getShort(input);
        MyLog.d(TAG, "NEW LOCATION: time: " + position.getTime() + ", lat: " + position.getLatitude() + ", lng: " + position.getLongitude());
    }


    // RELEASE PACKETS WAITING FOR FRESH LOCATION
    // ---------------------------------------------------------------------------------------------
    /**
     * Called in <tt>runAllFreshLocTasks</tt>.
     * <br><br>
     * When this callback finished then <tt>runAllFreshLocTasks</tt> will take care of adjusting
     * the <tt>LocTracker'S</tt> location-read interval to shortest interval of all its active
     * <tt>LocTask</tt>s.
     * <br><br>
     * Makes <tt>{@link SchedulerPositionedWaitingRoom}</tt> release all <tt>{@link Packet}s</tt>
     * waiting for <tt>{@link Position}</tt> with currently best obtainable <tt>Location</tt> .
     */
    private void releaseWaitingPackets() {
        // The following line must NOT be moved to LocTracker since this method
        // is called asynchronously as callback to onLocationChanged from LocProvider.
        // We can stop waiting for location only after releasing packets, what happens here and
        // is not controlled by LocTracker.
        waitForLocation(false);
        waitingRoom.scheduleAllPackets(input);
    }


    // RUN TASK IMMEDIATELY WITH FRESH LOCATION - GET THE LOCATION IF NECESSARY
    // =============================================================================================
    /** Runs task immediately with either fresh of <tt>null Position</tt> according to the following:
     * <p><br>
     *     If the user turned tracking off - then runs the <tt>LoopTask.callback</tt> using null
     * location.
     * <p><br>
     *     Else if has fresh enough <tt>Location</tt> - then runs the <tt>LoopTask.callback</tt> using this
     * location - <tt>Location</tt> is considered fresh when its <tt>timestamp</tt> is no older than
     * <tt>{@link Config#MAX_AGE_LAST_LOC}</tt>.
     * <p><br>
     *     Else if has no fresh <tt>Location</tt> but can get one now:
     * <br>1. enables <tt>RELEASE_PACKETS_WITH_POSITION</tt> task,
     * <br>2. speeds up <tt>LocProvider</tt> to get the new location as soon as possible,
     * <br>3. the moment fresh <tt>Location</tt> is delivered by the <tt>{@link LocProvider}</tt> calls
     * <tt>runAllTasks</tt> => which will call <tt>RELEASE_PACKETS_WITH_POSITION.callback</tt>
     * => which will set <tt>{@link Location}</tt> in every <tt>{@link Packet}</tt> waiting in
     * <tt>{@link SchedulerPositionedWaitingRoom}</tt> for fresh location and then call <tt>{@link Sender}</tt>
     * to try and them all immediately.
     * <p><br>
     *     If this is not the first call and timeout of waiting for fresh location expired
     * (the timeout is set in <tt>{@link Config#TRACK_WAIT_FOR_FRESH_LOC_TIMEOUT}</tt>)
     * and getting fresh location is still impossible - calls the <tt>LoopTask.callback</tt>
     * with <tt>Location = null</tt>.
     * <p><br>
     *     Else if timeout has not run yet - does nothing (will be called again by <tt>{@link MainLoop}</tt>).
     * <p><br>
     *     Finally if it is the first call and previous conditions were not fulfilled - activates
     * waiting for fresh location by setting timeout in <tt>{@link LocStorage}</tt> and activating
     * <tt>{@link MainLoop}.RELEASE_PACKETS_IF_LOCATING_RESTORED</tt> task.
     */
    public void runTaskWithFreshLoc() {

        // The user turned tracking off
        if (!appState.isTrackingOn()) {

            // Fresh Position request is pending in SchedulerPositionedWaitingRoom
            if (shouldAskForTracking()) {
                checkProblems();
                waitForLocation(true);
                enableTaskAndAdjust(RELEASE_PACKETS_WITH_POSITION, null);
                return;
            }
            // No fresh Position request is pending
            runTask(RELEASE_PACKETS_WITH_POSITION, null);
            return;
        }

        // We have fresh location.
        Location location = getLastLocation();
        if (location != null) {
            runTask(RELEASE_PACKETS_WITH_POSITION, location);
            return;
        }

        // No fresh location but we can get one.
        // We activate waitForLocation for cases when before location is provided (asynchronously)
        // it became blocked by some problem (like switch-off or whatever). This way
        // we guarantee attempts to run tasks will continue.
        if (locProvider.isLocatingAvailable(checkProblems())) {
            waitForLocation(true);
            enableTaskAndAdjust(RELEASE_PACKETS_WITH_POSITION, null);
            return;
        }

        // No fresh location and we can't get one at the moment.
        // We have waited 5 min, and problems are not fixed - we run tasks with null location.
        if (waitingForLocationIsOver()) {
            runTask(RELEASE_PACKETS_WITH_POSITION, null);
            return;
        }

        // No fresh location and we can't get one at the moment.
        // We are waiting for location.
        if (locStorage.getTimeoutWaitFreshLoc() > 0)
            return;

        // No fresh location and we can't get one at the moment.
        // We start waiting 5 min (or whatever is set in Config) for the user to enable tracking.
        // Only when this timeout expires and still locating is unavailable - we will run the task
        // with null location (look above).
        waitForLocation(true);
    }


    // ---------------------------------------------------------------------------------------------
    /**
     * Makes app wait for the user to fix problems with getting fresh location.
     * <br><br>
     * This gives <tt>PacketS</tt> waiting for being sent with fresh <tt>Position</tt>
     * the chance to receive it whenever for some reason <tt>LocTracker</tt> does not have fresh one
     * and can not receive one at the moment.
     * <br><br>
     * Waiting time is set in <tt>{@link Config#TRACK_WAIT_FOR_FRESH_LOC_TIMEOUT}</tt>.
     * It should be in the region of 5 min.
     * <br><br>
     * @param wait <tt>true</tt>: start waiting | <tt>false</tt>: stop waiting
     */
    private void waitForLocation(boolean wait){

        if (wait) {
            long timeout = util.getCurrentTimestamp() + config.TRACK_WAIT_FOR_FRESH_LOC_TIMEOUT;

            locStorage.setTimeoutWaitFreshLoc(timeout);
            mainLoop.enableTaskAndAdjust(
                    RELEASE_PACKETS_IF_LOCATING_RESTORED,
                    new TaskParams(false, null, false));

        } else {
            locStorage.setTimeoutWaitFreshLoc(-1);
            mainLoop.disableTaskAndAdjust(
                    RELEASE_PACKETS_IF_LOCATING_RESTORED);
        }
    }

    // ---------------------------------------------------------------------------------------------
    private boolean waitingForLocationIsOver() {
        return util.getCurrentTimestamp() > locStorage.getTimeoutWaitFreshLoc();
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public Location getLastLocation() {
        return locProvider.getLastGoodLocation();
    }


    // SPEED-UP, SLOW-DOWN TRACKING
    // =============================================================================================
    /**
     * <p>1. Enables <tt>MainLoop's</tt> task <tt>SLOW_DOWN_TRACKING</tt> which will
     * automatically slow down tracking to <tt>{@link Config#TRACKING_SLOW_INTERVAL}</tt>
     * after shorter of times:
     * <br>  - <tt>fastTrackDuration</tt>
     * <br>  - <tt>{@link Config#TRACK_FAST_MAX_DURATION}</tt>
     * <br><br> 2. Sets <tt>SAVE_POSITION</tt> task interval to <tt>{@link Config#TRACKING_FAST_INTERVAL}</tt>
     * <br><br>3. Adjusts <tt>loopInterval</tt>
     * @param fastTrackDuration time in s for which server asked for tracking to keep fast frequency
     */
    public void speedUpTracking(long fastTrackDuration) {
        long extension = Math.min(fastTrackDuration, config.TRACK_FAST_MAX_DURATION);
        long endTime = util.getCurrentTimestamp() + extension;
        locStorage.setTimeEndFastTracking(endTime);

        mainLoop.enableTaskAndAdjust(EMainTask.SLOW_DOWN_TRACKING, null);

        setTaskInterval(SAVE_POSITION, config.TRACKING_FAST_INTERVAL);
        enableTaskAndAdjust(SAVE_POSITION, new TaskParams(true, null, true));
    }

    //----------------------------------------------------------------------------------------------
    public void slowDownTracking() {
        setTaskInterval(SAVE_POSITION, config.TRACKING_SLOW_INTERVAL);
        enableTaskAndAdjust(SAVE_POSITION, new TaskParams(false, null, true));

        mainLoop.disableTaskAndAdjust(EMainTask.SLOW_DOWN_TRACKING);
    }


    // PRIVATE
    // ============================================================================================
    private boolean shouldAskForTracking() {
        return appState.hasFreshLocationRequest();
    }
}
