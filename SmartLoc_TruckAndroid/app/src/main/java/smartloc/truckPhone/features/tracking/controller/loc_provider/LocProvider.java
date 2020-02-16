package smartloc.truckPhone.features.tracking.controller.loc_provider;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import smartloc.truckPhone.main.model.AppState;

@Singleton
public class LocProvider {

    private AppState appState;
    private LocProviderGps locProviderGps;
    private LocProviderNet locProviderNet;

    @Getter
    private int lastInterval = -1;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public LocProvider(
            @NonNull AppState appState,
            @NonNull LocProviderGps locProviderGps,
            @NonNull LocProviderNet locProviderNet) {

        this.appState = appState;
        this.locProviderGps = locProviderGps;
        this.locProviderNet = locProviderNet;
    }


    //----------------------------------------------------------------------------------------------
    public void startLocating(int interval) {
        if (appState.isGpsOn()){
            if (locProviderNet.isRunning())
                locProviderNet.stopTracking();

            if (!locProviderGps.isRunning())
                locProviderGps.startTracking(interval);
            else if (locProviderGps.getLastInterval() != interval)
                locProviderGps.restartTracking(interval);
        }
        else {
            if (locProviderGps.isRunning())
                locProviderGps.stopTracking();

            if (!locProviderNet.isRunning())
                locProviderNet.startTracking(interval);
            else if (locProviderNet.getLastInterval() != interval)
                locProviderNet.restartTracking(interval);
        }
    }

    //----------------------------------------------------------------------------------------------
    public void stopLocating() {
        locProviderGps.stopTracking();
        locProviderNet.stopTracking();
    }

    //----------------------------------------------------------------------------------------------
    public void changeLocatingInterval (int interval) {
        if (lastInterval == interval)
            return;
        stopLocating();
        startLocating(interval);
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public Location getLastGoodLocation() {
        Location location = locProviderGps.getLocation();
        if (location != null)
            return location;
        return locProviderNet.getLocation();
    }
}
