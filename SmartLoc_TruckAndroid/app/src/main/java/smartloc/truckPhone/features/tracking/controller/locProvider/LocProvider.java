package smartloc.truckPhone.features.tracking.controller.locProvider;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.components.problemList.ProblemArr;
import smartloc.truckPhone.components.taskRunner.TaskRunnerEngine;
import smartloc.truckPhone.main.controller.main.Config;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.utils.Util;


// ================================================================================================
@Singleton
public class LocProvider extends TaskRunnerEngine<Location> {

    private AppState appState;
    private LocProviderGps locProviderGps;
    private LocProviderNet locProviderNet;
    private Util util;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public LocProvider(
            @NonNull AppState appState,
            @NonNull LocProviderGps locProviderGps,
            @NonNull LocProviderNet locProviderNet,
            @NonNull Util util) {

        this.appState = appState;
        this.locProviderGps = locProviderGps;
        this.locProviderNet = locProviderNet;
        this.util = util;

        // Circular dependencies
        // For LocProviderGps and LocProviderNet to call runLocTrackerTasks(location) callback here
        this.locProviderGps.setLocProvider(this);
        this.locProviderNet.setLocProvider(this);
    }

    // TASK_RUNNER_ENGINE
    // ============================================================================================
    @Override
    public void startLoop(ProblemArr problems, int interval) {
        if (appState.isGpsOn()) {
            if (locProviderNet.isRunning())
                locProviderNet.stopTracking();

            if (!locProviderGps.isRunning())
                locProviderGps.startTracking(interval);
            else if (locProviderGps.getLastInterval() != interval)
                locProviderGps.restartTracking(interval);
        } else {
            if (locProviderGps.isRunning())
                locProviderGps.stopTracking();

            if (!locProviderNet.isRunning())
                locProviderNet.startTracking(interval);
            else if (locProviderNet.getLastInterval() != interval)
                locProviderNet.restartTracking(interval);
        }
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void stopLoop() {
        locProviderGps.stopTracking();
        locProviderNet.stopTracking();
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public Location getLastGoodLocation() {
        Location location;

        location = locProviderGps.getLocation();
        if (isLocationGood(location))
            return location;

        location = locProviderNet.getLocation();
        if (isLocationGood(location))
            return location;

        return null;
    }


    // FORWARD CALL FROM LOC_MANAGER -> THROUGH LOC_PROVIDER -> TO LOC_TRACKER
    // ============================================================================================
    void runLocTrackerTasks(Location location) {
        runListenerTasks(location);
    }


    // PRIVATE
    // ============================================================================================
    private boolean isLocationGood(@Nullable Location location) {
        if (location == null)
            return false;
        return (util.getCurrentTimestamp() - location.getTime()) < Config.MAX_AGE_LAST_LOC;
    }
}
