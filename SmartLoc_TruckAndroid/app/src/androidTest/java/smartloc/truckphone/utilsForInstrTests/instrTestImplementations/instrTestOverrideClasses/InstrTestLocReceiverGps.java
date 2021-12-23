package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import android.location.LocationManager;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.testTools.DebugSettings;

public class InstrTestLocReceiverGps extends LocReceiverGps {

    private final InstrTestLocationManager mockLocationManager;

    public InstrTestLocReceiverGps(@NonNull Main main,
                                   @NonNull Config config,
                                   @NonNull UtilsTime utilsTime,
                                   @NonNull Permissions permissions,
                                   @NonNull LocationManager locationManager,
                                   @NonNull DebugSettings debugSettings) {
        super(main, config, utilsTime, permissions, locationManager, debugSettings);
        this.mockLocationManager = InstrTestLocationManager.getInstance();
    }

    @Override
    public void startTracking(long interval) {
        super.startTracking(interval);
        locationManager.removeUpdates(this);
        mockLocationManager.tRequestLocationUpdates(interval, this);
    }

    @Override
    public void stopTracking() {
        super.stopTracking();
        mockLocationManager.tRemoveUpdates(this);
    }
}
