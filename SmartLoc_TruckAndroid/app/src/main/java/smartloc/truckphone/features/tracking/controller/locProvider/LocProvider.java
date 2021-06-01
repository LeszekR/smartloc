package smartloc.truckphone.features.tracking.controller.locProvider;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.globals.components.problemList.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.TaskRunnerEngine;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;


@Singleton
public class LocProvider extends TaskRunnerEngine<Location> {

    private final String TAG = getClass().getSimpleName();

    private final Config config;
    private final LocProviderGps locProviderGps;
    private final LocProviderNet locProviderNet;
    private final UtilsTime utilsTime;


    @Inject
    public LocProvider(
            @NonNull Config config,
            @NonNull LocProviderGps locProviderGps,
            @NonNull LocProviderNet locProviderNet,
            @NonNull UtilsTime utilsTime) {

        this.config = config;
        this.locProviderGps = locProviderGps;
        this.locProviderNet = locProviderNet;
        this.utilsTime = utilsTime;

        // Circular dependencies
        // For LocProviderGps and LocProviderNet to call runLocTrackerTasks(location) callback here
        this.locProviderGps.setLocProvider(this);
        this.locProviderNet.setLocProvider(this);
    }

    // TASK_RUNNER_ENGINE
    // =============================================================================================
    @Override
    public void startLoop(ProblemArr problems, long interval) {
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
        else {
            if (locProviderGps.isRunning()) locProviderGps.stopTracking();
            if (locProviderNet.isRunning()) locProviderNet.stopTracking();
        }
    }

    @Override
    public void stopLoop() {
        locProviderGps.stopTracking();
        locProviderNet.stopTracking();
    }

    @Override
    public  boolean isRunning() {
        return locProviderGps.isRunning() || locProviderNet.isRunning();
    }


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
    public boolean isLocatingAvailable(ProblemArr problems) {
        return isGPSLocatingAvailable(problems) || isNETLocatingAvailable(problems);
    }


    private boolean isGPSLocatingAvailable(ProblemArr problems) {
        // TODO 9: implement gpsLocatingAvailable
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "gpsLocatingAvailable", TAG);
        // TODO 9: remove temp stub!
        return false;
    }


    private boolean isNETLocatingAvailable(ProblemArr problems) {
        // TODO 9: implement netLocatingAvailable
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, "netLocatingAvailable", TAG);
        // TODO 9: remove temp stub!
        return false;
    }
}
