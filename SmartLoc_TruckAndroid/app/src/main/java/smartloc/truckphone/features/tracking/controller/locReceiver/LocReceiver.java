package smartloc.truckphone.features.tracking.controller.locReceiver;

import android.location.Location;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.testTools.MyLog;


@Singleton
public class LocReceiver extends TaskRunnerEngine<Location> {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private final Config config;
    private final AppState appState;
    private final LocReceiverGps locReceiverGps;
    private final LocReceiverNet locReceiverNet;
    private final UtilsTime utilsTime;

    // TODO 2: possibly use more providers  https://learntutorials.net/pl/android/topic/1837/lokalizacja

    public LocReceiver(
            @NonNull Config config,
            @NonNull AppState appState,
            @NonNull LocReceiverGps locReceiverGps,
            @NonNull LocReceiverNet locReceiverNet,
            @NonNull UtilsTime utilsTime) {

        this.config = config;
        this.appState = appState;
        this.locReceiverGps = locReceiverGps;
        this.locReceiverNet = locReceiverNet;
        this.utilsTime = utilsTime;

        // Circular dependencies
        // For LocReceiverGps and LocReceiverNet to call runLocTrackerTasks(location) callback here
        this.locReceiverGps.setLocReceiver(this);
        this.locReceiverNet.setLocReceiver(this);
    }

    // TASK_RUNNER_ENGINE
    // =============================================================================================
    @Override
    public void startLoop(@Nullable ProblemArr problems, long interval) {
        if (isGpsLocatingAvailable(problems)) {
            locReceiverNet.stopTracking();

            if (!locReceiverGps.isRunning())
                locReceiverGps.startTracking(interval);
            else if (locReceiverGps.getLastInterval() != interval)
                locReceiverGps.restartTracking(interval);

        } else if (isNetLocatingAvailable(problems)) {
            MyLog.d(TAG, "........... LOCATING NET START (STOP GPS)");
            locReceiverGps.stopTracking();

            if (!locReceiverNet.isRunning()) {
                MyLog.d(TAG, "........... LOCATING NET JUST START");
                locReceiverNet.startTracking(interval);
            }
            else if (locReceiverNet.getLastInterval() != interval) {
                MyLog.d(TAG, "........... LOCATING NET START NEW INTERVAL");
                locReceiverNet.restartTracking(interval);
            }
        }
        else {
            if (locReceiverGps.isRunning()) locReceiverGps.stopTracking();
            if (locReceiverNet.isRunning()) locReceiverNet.stopTracking();
        }
    }

    @Override
    public void stopLoop() {
        locReceiverGps.stopTracking();
        locReceiverNet.stopTracking();
    }

    @Override
    public  boolean isRunning() {
        return locReceiverGps.isRunning() || locReceiverNet.isRunning();
    }


    @Nullable
    public Location getLastGoodLocation() {
        Location location;

        location = locReceiverGps.getLocation();
        if (isLocationGood(location))
            return location;

        location = locReceiverNet.getLocation();
        if (isLocationGood(location))
            return location;

        return null;
    }


    // FORWARD CALL FROM LOC_MANAGER -> THROUGH LOC_PROVIDER -> TO LOC_TRACKER
    // =============================================================================================
    void runLocTrackerTasks(Location location) {
        runListenerTasks(location);
    }


    // PRIVATE
    // =============================================================================================
    private boolean isLocationGood(@Nullable Location location) {
        if (location == null)
            return false;
        return (utilsTime.nowMillis() - location.getTime()) < config.MAX_AGE_LAST_LOC;
    }


    // IS LOCATING POSSIBLE
    // ==============================================================================================
    public boolean isLocatingAvailable(@Nullable ProblemArr problems) {
        return problems == null || isGpsLocatingAvailable(problems) || isNetLocatingAvailable(problems);
    }

    private boolean isGpsLocatingAvailable(@Nullable ProblemArr problems) {
        return problems == null || problems.containsNone(appState.REQUIREMENTS_TRACKING_GPS_ALL);
    }

    private boolean isNetLocatingAvailable(@Nullable ProblemArr problems) {
        return problems == null || problems.containsNone(appState.REQUIREMENTS_TRACKING_NET_ALL);
    }
}
