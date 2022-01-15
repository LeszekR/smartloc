package smartloc.truckphone.features.tracking.controller;

import android.content.Context;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Looper;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.RequiresPermission;
import smartloc.truckphone.main.controller.main.Main;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

/** Wrapper making it possible to mock {@link LocationManager} in tests.
 * @see ILocationManagerWrapper
 */
public class LocationManagerWrapper implements ILocationManagerWrapper {

    private final LocationManager locationManager;

    public LocationManagerWrapper(@NotNull Main main) {
        locationManager = (LocationManager) main.getSystemService(Context.LOCATION_SERVICE);
    }

    @Override
    @RequiresPermission(anyOf = {ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION})
    public void requestLocationUpdates(String provider, long minTime, float minDistance,
                                       LocationListener listener) {
        locationManager.requestLocationUpdates(provider, minTime, minDistance, listener);
    }

    @Override
    @RequiresPermission(anyOf = {ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION})
    public void requestLocationUpdates(String provider, long minTime, float minDistance,
                                       LocationListener listener, Looper looper) {
        locationManager.requestLocationUpdates(provider, minTime, minDistance, listener, looper);
    }

    @Override
    public void removeUpdates(LocationListener listener) {
        locationManager.removeUpdates(listener);
    }

    @Override
    public boolean isProviderEnabled(String provider) {
        return locationManager.isProviderEnabled(provider);
    }
}
