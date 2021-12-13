package smartloc.truckphone.features.tracking.controller.locProvider;

import android.location.LocationManager;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.utils.debugTools.DebugSettings;

@Singleton
public class LocProviderGps extends LocProviderBase {

    public LocProviderGps(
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
        return permissions.hasGpsPermissions();
    }
}
