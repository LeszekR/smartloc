package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import android.location.Location;
import android.location.LocationManager;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.testTools.DebugSettings;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.testTools.MyLog.shortHash;

public class InstrTestLocReceiverNet extends LocReceiverNet {

    private final String TAG = getClass().getSimpleName() + "@" + shortHash(this);

    private final InstrTestLocationManager mockLocationManager;

    public InstrTestLocReceiverNet(@NonNull Main main,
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
//        MyLog.d(TAG, "*** LOCATING_NET startTracking() ***");
        super.startTracking(interval);
        locationManager.removeUpdates(this);
        mockLocationManager.tRequestLocationUpdates(interval, this);
    }

    @Override
    public void stopTracking() {
//        MyLog.d(TAG, "*** LOCATING_NET stopTracking() ***");
        super.stopTracking();

        if (!this.isRunning())
            return;
        mockLocationManager.tRemoveUpdates(this);
    }

    @Override
    public void onLocationChanged(Location location) {
        super.onLocationChanged(location);
        MyLog.d(TAG, "*** LOCATING_NET onLocationChanged() ***");
    }
}
