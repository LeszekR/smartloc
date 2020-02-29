package smartloc.truckPhone.features.tracking.controller.locProvider;

import android.location.LocationManager;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.utils.debugTools.DebugSettings;

//==================================================================================================
@Singleton
public class LocProviderNet extends LocProviderBase {

    @Inject
    LocProviderNet(
            @NonNull Main main,
            @NonNull Permissions permissions,
            @NonNull LocationManager locationManager,
            @NonNull DebugSettings debugSettings) {

        super(
                main,
                permissions,
                locationManager,
                LocationManager.NETWORK_PROVIDER,
                debugSettings);
    }
}
