package smartloc.truckphone.features.tracking.controller.locReceiver;

import android.location.LocationManager;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.testTools.DebugSettings;

@Singleton
public class LocReceiverNet extends LocReceiverBase {

    public LocReceiverNet(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull UtilsTime utilsTime,
            @NonNull Permissions permissions,
            @NonNull ILocationManagerWrapper locationManager,
            @NonNull DebugSettings debugSettings) {

        super(
                main,
                config,
                utilsTime,
                permissions,
                locationManager,
                LocationManager.NETWORK_PROVIDER,
                debugSettings);
    }

    @Override
    protected boolean checkPermission() {
        // TODO 9: when implementation of AppState and Permissions is finished then verify and adjust
        //  or maybe even remove this call to make it as small as necessary for compiler to
        //  accept in startTracking()
        return permissions.hasNetLocationPermission();
    }
}
