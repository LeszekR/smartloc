package smartloc.truckphone.features.tracking.controller.locReceiver;

import android.location.LocationManager;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.testTools.DebugSettings;

@Singleton
public class LocReceiverGps extends LocReceiverBase {

    public LocReceiverGps(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull UtilsTime utilsTime,
            @NonNull Permissions permissions,
            @NotNull ILocationManagerWrapper locationManager,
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
