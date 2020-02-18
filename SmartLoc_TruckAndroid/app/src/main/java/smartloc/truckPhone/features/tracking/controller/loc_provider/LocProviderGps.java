package smartloc.truckPhone.features.tracking.controller.loc_provider;

import android.location.LocationManager;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.features.tracking.controller.locTaskRunner.LocTaskRunner;
import smartloc.truckPhone.info.infoForServer.EventTaskRunner;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.requirements.Permissions;

@Singleton
public class LocProviderGps extends LocProviderBase {

    @Inject
    public LocProviderGps(
            Main main,
            Permissions permissions,
            LocTaskRunner locTaskRunner,
            LocationManager locationManager,
            EventTaskRunner eventTaskRunner) {

        super(
                main,
                permissions,
                locTaskRunner,
                locationManager,
                eventTaskRunner,
                LocationManager.GPS_PROVIDER);
    }
}
