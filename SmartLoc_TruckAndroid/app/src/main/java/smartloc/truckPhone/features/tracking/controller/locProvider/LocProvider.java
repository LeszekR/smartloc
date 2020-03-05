package smartloc.truckPhone.features.tracking.controller.locProvider;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.exceptions.EProdException;
import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.utils.Util;


// ================================================================================================
@Singleton
public class LocProvider extends TaskRunnerEngine<Location> {

    private final String TAG = getClass().getSimpleName();

    private Config config;
    private LocProviderGps locProviderGps;
    private LocProviderNet locProviderNet;
    private Util util;

    // LocTracker is TaskRunnerListener here - it is set via parent class setter in LocTracker constructor


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public LocProvider(
            @NonNull Config config,
            @NonNull LocProviderGps locProviderGps,
            @NonNull LocProviderNet locProviderNet,
            @NonNull Util util) {

        this.config = config;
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

        if (isGPSLocatingAvailable(problems)) {
            locProviderNet.stopTracking();

            if (!locProviderGps.isRunning())
                locProviderGps.startTracking(interval);
            else if (locProviderGps.getLastInterval() != interval)
                locProviderGps.restartTracking(interval);

        } else if (isNETLocatingAvailable(problems)) {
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
        return (util.getCurrentTimestamp() - location.getTime()) < config.MAX_AGE_LAST_LOC;
    }


    // IS LOCATING POSSIBLE
    // =============================================================================================
    public boolean isLocatingAvailable(ProblemArr problems) {
        return isGPSLocatingAvailable(problems) || isNETLocatingAvailable(problems);
    }

    // ---------------------------------------------------------------------------------------------
    private boolean isGPSLocatingAvailable(ProblemArr problems) {
        // TODO implement gpsLocatingAvailable
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "gpsLocatingAvailable", TAG);
    }

    // ---------------------------------------------------------------------------------------------
    private boolean isNETLocatingAvailable(ProblemArr problems) {
        // TODO implement netLocatingAvailable
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "netLocatingAvailable", TAG);
    }
}
