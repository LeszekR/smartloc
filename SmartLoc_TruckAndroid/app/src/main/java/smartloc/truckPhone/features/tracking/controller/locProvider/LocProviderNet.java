package smartloc.truckPhone.features.tracking.controller.locProvider;

import android.location.LocationManager;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.globals.configuration.Config;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.utils.debugTools.DebugSettings;

//==================================================================================================
@Singleton
public class LocProviderNet extends LocProviderBase {

    @Inject
    LocProviderNet(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull Permissions permissions,
            @NonNull LocationManager locationManager,
            @NonNull DebugSettings debugSettings) {

        super(
                main,
                config,
                permissions,
                locationManager,
                LocationManager.NETWORK_PROVIDER,
                debugSettings);
    }

    @Override
    protected boolean checkPermission() {
        // TODO when implementation of AppState and Permissions is finished then verify and adjust
        //  or maybe even remove this call to make it as small as necessary for compiler to
        //  accept in startTracking()
        return permissions.hasNetLocationPermission();
    }
}
