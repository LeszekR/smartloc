package smartloc.truckphone.features.tracking.controller.locProvider;

import android.location.LocationManager;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.utils.debugTools.DebugSettings;

@Singleton
public class LocProviderGps extends LocProviderBase {

    @Inject
    LocProviderGps(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull UtilsTime utilsTime,
            @NonNull Permissions permissions,
            @NonNull LocationManager locationManager,
            @NonNull DebugSettings debugSettings) {

        super(
                main,
                config,
                utilsTime,
                permissions,
                locationManager,
                LocationManager.GPS_PROVIDER,
                debugSettings);
    }

    @Override
    protected boolean checkPermission() {
        // TODO 9: when implementation of AppState and Permissions is finished then verify and adjust
        //  or maybe even remove this call to make it as small as necessary for compiler to
        //  accept in startTracking()
        return permissions.hasGpsPermissions();
    }
}
