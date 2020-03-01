package smartloc.truckPhone.features.tracking.controller;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckPhone.R;
import smartloc.truckPhone.components.problemList.ProblemArr;
import smartloc.truckPhone.components.taskRunner.TaskParams;
import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.components.taskRunner.TaskRunnerEngine;
import smartloc.truckPhone.features.tracking.controller.locProvider.LocProvider;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.features.tracking.model.PositionFactory;
import smartloc.truckPhone.info.infoForPhoneUser.controller.Info;
import smartloc.truckPhone.info.infoForServer.EventReport;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckPhone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;

import static smartloc.truckPhone.features.tracking.controller.ELocTask.RELEASE_PACKETS_WITH_POSITION;
import static smartloc.truckPhone.features.tracking.controller.ELocTask.RUN_ALL_ON_START;
import static smartloc.truckPhone.features.tracking.controller.ELocTask.SAVE_POSITION;
import static smartloc.truckPhone.main.controller.main.mainLoop.EMainTask.RELEASE_PACKETS_IF_LOCATING_RESTORED;


/**
 * Keeps the last locations received by its objects locProviderGps and locProviderNet of class
 * <code>LocProviderBase</code>}.
 * <p>
 * Returns the best location it has access to at given moment by trying to get it:<br>
 * 1. from locProviderGps,<br>
 * 2. if not possible then from locProviderNet<br>
 * 3. (not implemented since seems conterproductive to the app's goal: there is possibility to do this:
 * if reading current location is not permitted at the moment then it might return the last
 * known location from those sources.)<br>
 * <p>
 * <p>
 * =================================================================================================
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

    private boolean isRunning = false;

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
    @Setter private EventReport eventReport;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public LocTracker(@NonNull Main main,
                      @NonNull AppState appState,
                      @NonNull Info info,
                      @NonNull LocStorage locStorage,
                      @NonNull LocProvider locProvider,
                      @NonNull PositionFactory positionFactory,
                      @NonNull SchedulerMailbox schedulerMailbox,
                      @NonNull SchedulerPositionedWaitingRoom waitingRoom,
                      @NonNull Util util) {

        super(locStorage, locProvider, util);

        this.main = main;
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
                ELocTask.RUN_ALL_ON_START,
                Config.TRACKING_FAST_INTERVAL,
                true, 1, false, false,
                this::runAllOnStart);

        addNewTask(
                ELocTask.SAVE_POSITION,
                Config.TRACKING_SLOW_INTERVAL,
                true, null, true, false,
                this::saveNewPosition);

        addNewTask(
                ELocTask.RELEASE_PACKETS_WITH_POSITION,
                Config.TRACKING_FAST_INTERVAL,
                false, null, false, false,
                this::releaseWaitingPackets);
    }

    // ----------------------------------------------------------------------------------------------
    @Override
    protected void enableUnfinishedTasks() {
        if (!waitingRoom.isEmpty())
            enableTask(RELEASE_PACKETS_WITH_POSITION, null, null);
    }

    // ----------------------------------------------------------------------------------------------
    @Override
    protected void disableFinishedTasks() {
        if (waitingRoom.isEmpty())
            disableTask(RELEASE_PACKETS_WITH_POSITION);
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    protected ProblemArr checkProblems() {
        ProblemArr problems = appState.checkForTracking();
        String title = main.getString(R.string.info_title_tracking);
        info.askTrackingUpdateStatus(title, problems, false);
        return problems;
    }


    // PRIVATE
    // =============================================================================================
    /** Runs task immediately.
     * <p><br>If has fresh enough <tt>Location</tt> - then runs the <tt>LoopTask.callback</tt> using this
     * location.
     * <p><br>
     *     If has no fresh <tt>Location</tt> but can get one now:
     * <br>1. enables <tt>RELEASE_PACKETS_WITH_POSITION</tt>
     * task
     * <br>2. speeds up <tt>LocProvider</tt> to get the new location as soon as possible,
     * <br>3. the moment fresh <tt>Location</tt> is delivered by the <tt>LocProvider</tt> it calls
     * <tt>runAllTasks</tt> => which will call <tt>RELEASE_PACKETS_WITH_POSITION.callback</tt>
     * => which will set <tt>Location</tt> in every task waiting in <tt>SchedulerPositionedWaitingRoom</tt>
     * for fresh location and then call <tt>Sender</tt> to try and them all immediately.
     * <p><br>
     *     If this is not the first call and timeout of waiting for fresh location expired
     * (the timeout is set in <tt>{@link Config#TRACK_WAIT_FOR_FRESH_LOC_MAX_DURATION}</tt>)
     * and getting fresh location is still impossible - calls the <tt>LoopTask.callback</tt>
     * with <tt>Location = null</tt>.
     * <p><br>
     * If timeout has not run yet - does nothing (will be called again by <tt>{@link MainLoop}</tt>).
     * <p><br>
     * Finally if it is the first call and previous conditions were not fulfilled - activates
     * waiting for fresh location by setting timeout in <tt>{@link LocStorage}</tt> and activating
     * <tt>{@link MainLoop}.RELEASE_PACKETS_IF_LOCATING_RESTORED</tt> task.
     */
    public void runTaskWithFreshLoc() {

        // We have fresh location.
        Location location = getLastLocation();
        if (location != null) {
            runTask(RELEASE_PACKETS_WITH_POSITION, location);
            return;
        }

        // No fresh location but we can get one.
        // We activate waiting for location in case when before location is (asynchronously)
        // provided it became blocked by some problem (like switch-off or whatever). This way
        // we guarantee attempts to run tasks will continue.
        if (checkProblems() == null) {
            waitForLocation(true);
            enableTask(RELEASE_PACKETS_WITH_POSITION, null, null);
            return;
        }

        // No fresh location and we can't get one at the moment.
        // We have waited 5 min, and problems are not fixed - we run tasks with null location.
        if (waitForLocationExpired()) {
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
     * Waiting time is set in <tt>{@link Config#TRACK_WAIT_FOR_FRESH_LOC_MAX_DURATION}</tt>.
     * It should be in the region of 5 min.
     * <br><br>
     * @param wait <tt>true</tt>: start waiting | <tt>false</tt>: stop waiting
     */
    private void waitForLocation(boolean wait){

        if (wait) {
            long timeout = util.getCurrentTimestamp() + Config.TRACK_WAIT_FOR_FRESH_LOC_MAX_DURATION;

            locStorage.setTimeoutWaitFreshLoc(timeout);
            mainLoop.enableTask(
                    RELEASE_PACKETS_IF_LOCATING_RESTORED,
                    new TaskParams(false, null, false),
                    null);

        } else {
            locStorage.setTimeoutWaitFreshLoc(-1);
            mainLoop.disableTask(
                    RELEASE_PACKETS_IF_LOCATING_RESTORED);
        }
    }

    // ---------------------------------------------------------------------------------------------
    private boolean waitForLocationExpired() {
        return util.getCurrentTimestamp() > locStorage.getTimeoutWaitFreshLoc();
    }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    public void startStop(boolean canTrack) {
        if (canTrack) {
            setSavePositionInterval();
            startTaskLoop();
            runAllNow();
        } else
            stopTaskLoop();
    }

    //----------------------------------------------------------------------------------------------
    private void runAllNow() {
        TaskParams params = new TaskParams();
        params.nReps = 1;
        enableTask(RUN_ALL_ON_START, params, null);
    }

    //----------------------------------------------------------------------------------------------
    public void speedUpTracking(long fastTrackDuration) {
        long extension = Math.min(fastTrackDuration, Config.TRACK_FAST_MAX_DURATION);
        long endTime = util.getCurrentTimestamp() + extension;
        locStorage.setTimeFastTracking(endTime);

        TaskParams params = new TaskParams(false, null, true);
        enableTask(SAVE_POSITION, params, null);
        setTaskInterval(SAVE_POSITION, Config.TRACKING_MEDIUM_INTERVAL);
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Sequence:
     * <p> 1. Calls <tt>setSavePositionInterval</tt> (see its docs)
     * <p> 2. If tracking is fast then enables <tt>MainLoop's</tt> task <tt>SLOW_DOWN_TRACKING</tt>
     * which will automatically slow down tracking to interval as in <tt>Config.TRACKING_SLOW_INTERVAL</tt>
     * after time of <tt>Config.TRACK_FAST_MAX_DURATION</tt> or shorter.
     */
    public void setLocSaveInterval() {
        setSavePositionInterval();

        if (appState.isFastTracking())
            mainLoop.enableTask(EMainTask.SLOW_DOWN_TRACKING, null, null);
        else
            mainLoop.disableTask(EMainTask.SLOW_DOWN_TRACKING);
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Sequence:
     * <p> 1. Checks with AppState if tracking should be fast or slow now
     * <p> 2. Accordingly sets <tt>LocTaskRunner</tt> task <tt>SAVE_POSITION</tt> interval (the
     * interval will only be adjusted if is different now), what also makes <tt>LocTaskRunner</tt>
     * calculate its new <tt>loopInterval</tt>
     * <p> 3. Gets the new <tt>loopInterval</tt> from  <tt>LocTaskRunner</tt>
     * <p> 4. Makes <tt>LocProvider</tt> adjust its interval (if it is different, otherwise
     * <tt>LocProvider</tt> does nothing)
     * <p> 5. Returns the new interval
     *
     * @return new <tt>LocTaskRunner</tt> interval
     */
    private void setSavePositionInterval() {

        // TODO add speeds to Config and here:
        //  - 1 min for geofencing,
        //  - 5s for immediate one-run tasks
        //  - 15 min for regular route-recording
        int interval = appState.isFastTracking() ?
                Config.TRACKING_FAST_INTERVAL :
                Config.TRACKING_SLOW_INTERVAL;

        setTaskInterval(SAVE_POSITION, interval);
    }

    //----------------------------------------------------------------------------------------------
    private void speedFast(boolean speedUp) {
        locStorage.setLocatingFreqFast(speedUp);
        setLocSaveInterval();
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public Location getLastLocation() {
        return locProvider.getLastGoodLocation();
    }


//    // GETTERS
//    //==============================================================================================
//    public boolean isRunning() {
//        return isRunning;
//    }


    // CALLBACKS
    // =============================================================================================
    /**
     * This callback will only run once on <tt>LocTracker</tt> start since its <tt>nReps = 1</tt>.
     * <br><br>Its purpose is to set <tt>LocTracker's interval</tt> to fast at the start, to make it
     * run all tasks whose <tt>timeNextRun</tt> is due without waiting for their <tt>interval</tt>
     * to expire. Immediately after that this task <tt>nReps</tt> will be 0, so it will be
     * disabled until next restart of <tt>LocTracker</tt>.
     * <br><br>This is only necessary in <tt>{@link TaskRunner}</tt> implementations whose <tt>T</tt>
     * is not <tt>Void</tt> - which means their callbacks need to get fresh data, and the data
     * is provided asynchronously by their <tt>{@link TaskRunnerEngine}s</tt>. Others can simply
     * call <tt>{@link TaskRunner#runAllTasks}</tt> at the start to achieve the same effect.
     */
    private void runAllOnStart() {
        // no-op
    }

    // ---------------------------------------------------------------------------------------------
    /**
     * Called in <tt>runAllFreshLocTasks</tt>.
     * <br><br>
     * Once called <tt>runAllFreshLocTasks</tt> will take care of adjusting the <tt>LocTracker'S</tt> location-read
     * interval to shortest interval of all active <tt>LocTaskS</tt> in <tt>LocTaskRunner</tt>.
     * <br><br>
     * Uses <tt>Location</tt> set here as <tt>input</tt> by its base class <tt>{@link TaskRunner}</tt>
     * in its <tt>runAllTasks()</tt> or <tt>runTask()</tt>.
     */
    private void saveNewPosition() {
        schedulerMailbox.savePosition(positionFactory.getShort(input));

        Position position = positionFactory.getShort(input);
        MyLog.d(TAG, "NEW LOCATION: time: " + position.getTime() + ", lat: " + position.getLatitude() + ", lng: " + position.getLongitude());
    }

    // ---------------------------------------------------------------------------------------------
    /**
     * Called in <tt>runAllFreshLocTasks</tt>.
     * <br><br>
     * When this callback finished then <tt>runAllFreshLocTasks</tt> will take care of adjusting
     * the <tt>LocTracker'S</tt> location-read interval to shortest interval of all its active
     * <tt>LocTask</tt>s.
     * <br><br>
     * Uses <tt>Location</tt> set here as <tt>input</tt> by its base class <tt>{@link TaskRunner}</tt>
     * in <tt>runAllTasks()</tt> or <tt>runTask()</tt>.
     */
    private void releaseWaitingPackets() {
        // The following line must NOT be moved to LocTracker since this method
        // is called asynchronously as callback to onLocationChanged from LocProvider.
        // We can stop waiting for location only after releasing packets, what happens here and
        // is not controlled by LocTracker.
        waitForLocation(false);
        waitingRoom.scheduleAllPackets(input);
    }
}
