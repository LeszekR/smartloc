package smartloc.truckPhone.features.tracking.controller.loc_provider;

import android.location.LocationManager;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.features.tracking.controller.locTaskRunner.LocTaskRunner;
import smartloc.truckPhone.info.infoForServer.EventTaskRunner;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.requirements.Permissions;

@Singleton
public class LocProviderNet extends LocProviderBase {

    @Inject
    public LocProviderNet(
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
                eventTaskRunner,LocationManager.NETWORK_PROVIDER);
    }
}
