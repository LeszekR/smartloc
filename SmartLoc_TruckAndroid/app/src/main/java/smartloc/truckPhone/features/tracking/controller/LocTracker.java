package smartloc.truckPhone.features.tracking.controller;

import android.location.Location;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckPhone.R;
import smartloc.truckPhone.components.problemList.ProblemArr;
import smartloc.truckPhone.components.taskRunner.TaskParams;
import smartloc.truckPhone.features.tracking.controller.locTaskRunner.ELocTask;
import smartloc.truckPhone.features.tracking.controller.locTaskRunner.LocTaskRunner;
import smartloc.truckPhone.features.tracking.controller.loc_provider.LocProvider;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.features.tracking.model.StorageTrack;
import smartloc.truckPhone.info.infoForPhoneUser.controller.Info;
import smartloc.truckPhone.info.infoForServer.EventReport;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.main.mainTaskRunner.EMainTask;
import smartloc.truckPhone.main.controller.main.mainTaskRunner.MainTaskRunner;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Scheduler;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;

import static smartloc.truckPhone.features.tracking.controller.locTaskRunner.ELocTask.SAVE_POSITION;


/**
 * Keeps the last locations received by its objects locProviderGps and locProviderNet of class <code>LocProviderBase</code>}.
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
 * - w scheduler'ze - jest umieszczana w array z pozycjami i innymi wiadomościami
 * do wysłania (Packet'ami) a następnie wysyłana do serwera przez sender.update()
 * <br><br>
 */
//==================================================================================================
public class LocTracker {

    private final String TAG = "LocTracker";

    private boolean isRunning = false;

    private Main main;
    private AppState appState;
    private Info info;
    private LocTaskRunner locTaskRunner;
    private LocProvider locProvider;
    private Scheduler scheduler;
    private StorageTrack storageTrack;

    @Setter
    private MainTaskRunner mainTaskRunner;
    @Setter
    private EventReport eventReport;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public LocTracker(@NonNull Main main,
                      @NonNull AppState appState,
                      @NonNull Info info,
                      @NonNull LocTaskRunner locTaskRunner,
                      @NonNull LocProvider locProvider,
                      @NonNull Scheduler scheduler,
                      @NonNull StorageTrack storageTrack) {

        this.main = main;
        this.appState = appState;
        this.info = info;
        this.locTaskRunner = locTaskRunner;
        this.locProvider = locProvider;
        this.scheduler = scheduler;
        this.storageTrack = storageTrack;

        // This creates circular dependency.
        // Yet it delivers necessary feedback line for locTaskRunner to adjust locProvider's interval
        // according to locTaskRunner's tasks shortest interval.
        locTaskRunner.setLocTracker(this);
    }


    // PUBLIC (LOCATION TRACKER implementation)
    //==============================================================================================
//    public void start() {
//        if (!isRunning) {
//            //    Config.LOCATION_READSAVE_INTERVAL_MS
////            locProvider.startLocating();
//            isRunning = true;
//        }
//    }

    //    public void startStop (boolean canTrack) {
//        if (canTrack) {
//            setSavePositionInterval();
//            int interval = locTaskRunner.ad
//        }
//    }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
//    public void enableLocTask(LocTaskRunner.ELocTask id, TaskParams params) {
//        int interval = locTaskRunner.enableTask(id, params);
//        adaptLocProviderInterval(interval);
//    }
//
//    // ----------------------------------------------------------------------------------------------
    public void runTaskWithFreshLoc(ELocTask id) {

        Location location = getLastLocation();

        // We have fresh location
        if (location != null) {
            locTaskRunner.runTaskWithLocation(id, location);
            return;
        }

        ProblemArr problems = appState.checkForTracking();
        String title = main.getString(R.string.info_title_tracking);
        info.askTrackingUpdateStatus(title, problems, false);

        // No fresh location but we can get one
        if (problems == null) {
            int interval = locTaskRunner.enableOneRunTask(id);
            adaptLocProviderInterval(interval);
            return;
        }

        // No fresh location and we can't get one at the moment
        locTaskRunner.runTaskWithLocation(id, null);
    }

//    // ----------------------------------------------------------------------------------------------
//    public void runAllTasksWithFreshLoc() {
//
//
//        ProblemArr problems = appState.checkForTracking();
//        info.askTrackingUpdateStatus("SmartLoc needs to get your location but it can't because of the following problems:", problems, false);
//
//        if (problems != null)
//            runbl.run(null)    // runbl MUST implement case for null location;
//        else
//            THIS.addNewTask(runbl);
//        if taskList.length > 3
//        return;
//        if not isBusy
//        THIS.speedFast(true);
//    }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    // singlePositionRequest () {
    //     THIS.runAllTasksWithFreshLoc (run -> ...;
    //     if location = null
    //     if APP_ST.checkForSender = null
    //         EVENT_RAPORT.sendEventPosition = locating unavailable;
    //     else
    //         ...make packet: position;
    //     SCHEDULER.schedSendNow (packet);
    // }


    //----------------------------------------------------------------------------------------------
    public void startStop(boolean canTrack) {
        if (canTrack) {
            int interval = setSavePositionInterval();
            startLocProvider(interval);
        } else
            stopLocProvider();
    }

    //----------------------------------------------------------------------------------------------
    public void speedUpTracking(long fastTrackDuration) {
        long extension = Math.min(fastTrackDuration, Config.TRACK_FAST_MAX_DURATION);
        long endTime = Util.getCurrentTimestamp() + extension;
        storageTrack.setTimeFastTracking(endTime);

        TaskParams params = new TaskParams(true, null, false);
        int interval = locTaskRunner.enableTask(SAVE_POSITION, params);
        adaptLocProviderInterval(interval);
    }

    //----------------------------------------------------------------------------------------------
    public void adaptLocProviderInterval(int newInterval) {
        locProvider.adaptLocatingInterval(newInterval);
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Sequence:
     * <p> 1. Calls <tt>setSavePositionInterval</tt> (see its docs)
     * <p> 2. If tracking is fast then enables <tt>MainTaskRunner's</tt> task <tt>SLOW_DOWN_TRACKING</tt>
     * which will automatically slow down tracking to interval as in <tt>Config.TRACKING_SLOW_INTERVAL</tt>
     * after time of <tt>Config.TRACK_FAST_MAX_DURATION</tt> or shorter.
     */
    public void setLocSaveInterval() {
        setSavePositionInterval();

        if (appState.isFastTracking())
            mainTaskRunner.enableTask(EMainTask.SLOW_DOWN_TRACKING, null);
        else
            mainTaskRunner.disableTask(EMainTask.SLOW_DOWN_TRACKING);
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
    private int setSavePositionInterval() {

        // TODO adjust - 1 min for geofencing, 5s for immediate one-run tasks
        int interval = appState.isFastTracking() ?
                Config.TRACKING_FAST_INTERVAL :
                Config.TRACKING_SLOW_INTERVAL;

        int newInterval = locTaskRunner.setTaskInterval(SAVE_POSITION, interval);

        locProvider.adaptLocatingInterval(newInterval);

        return newInterval;
    }

    //----------------------------------------------------------------------------------------------
    private void savePosition(Location location) {
        if (location != null) {
            Position position = new Position(location, true);
            scheduler.savePosition(position);

            MyLog.d(TAG, "NEW LOCATION: time: " + position.getTime() + ", lat: " + position.getLatitude() + ", lng: " + position.getLongitude());
        }
    }

    //----------------------------------------------------------------------------------------------
    private void speedFast(boolean speedUp) {
        storageTrack.setWaitingForFreshLoc(speedUp);
        setLocSaveInterval();
    }

    //----------------------------------------------------------------------------------------------
    private void startLocProvider(int interval) {
        locProvider.startLocating(interval);
    }

    //----------------------------------------------------------------------------------------------
    private void stopLocProvider() {
        locProvider.stopLocating();
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public Location getLastLocation() {
        return locProvider.getLastGoodLocation();
    }


    // GETTERS
    //==============================================================================================
    public boolean isRunning() {
        return isRunning;
    }
}
