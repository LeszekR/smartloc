package smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestOverrideClasses;

import android.content.Context;
import android.location.LocationManager;

import org.robolectric.Shadows;
import org.robolectric.shadows.ShadowLocationManager;

import androidx.annotation.NonNull;
import androidx.test.core.app.ApplicationProvider;
import smartloc.truckphone.features.tracking.controller.locProvider.LocProvider;
import smartloc.truckphone.features.tracking.controller.locProvider.LocProviderGps;
import smartloc.truckphone.features.tracking.controller.locProvider.LocProviderNet;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.controller.main.AppState;

public class UnitTestLocProvider extends LocProvider {

    private final ShadowLocationManager shadowLocationManager;

    public UnitTestLocProvider(@NonNull Config config, @NonNull AppState appState, @NonNull LocProviderGps locProviderGps, @NonNull LocProviderNet locProviderNet, @NonNull UtilsTime utilsTime) {
        super(config, appState, locProviderGps, locProviderNet, utilsTime);
        LocationManager locationManager = (LocationManager) ApplicationProvider.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
        shadowLocationManager = Shadows.shadowOf(locationManager);
    }

    @Override
    public void stopLoop() {
        super.stopLoop();

        // The following serves this:
        // - Robolectric ShadowLocationManager (SLM) changes how LocationManager (LM) actually works.
        // - While LM in removeUpdates(LocationListener listener) immediately removes listener - SLM
        //   does not - instead it puts the listener to be removed in removedLocationListeners ArrayList.
        // - While LM in requestLocationUpdates (String provider, long minTime, float minDistance,
        //   LocationListener listener) never touches mListeners HashMap containing our listener passed
        //   here to be called in onLocationChange() - SLM in simulateLocation() (so far I failed
        //   to make SLM automatically periodically simulate location after requestLocationUpdates)
        //   - SLM actually only there calls cleanupRemovedLocationListeners() where it removes
        //   all listeners put in removedLocationListeners before
        // - as a result at the moment of calling simulateLocation() only after first call to
        //   LocProvider.startLoop() our listener (LocProvider) is not in removedLocationListeners -
        //   after that with each stopLoop() LocProvider is BOTH in SLM.removedLocationListeners AND
        //   SLM.locationListeners;
        // - now what SLM.simulateLocation() does first is cleanupRemovedLocationListeners() which
        //   removes LocProvider from listeners ! SLM.locationListeners is now EMPTY so no call
        //   to LocProvider.onLocationChange() is performed.
        // Therefore here we overload stopLoop() adding call to getRequestLocationUpdateListeners()
        // which calls cleanupRemovedLocationListeners(), which is private so cannot be called
        // directly.

        shadowLocationManager.getRequestLocationUpdateListeners();
    }
}
