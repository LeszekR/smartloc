package smartloc.truckphone.features.tracking.controller;

import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Looper;

import androidx.annotation.RequiresPermission;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

/**
 * Wrapper for Android {@link LocationManager} created to enable mocking it in tests.
 * <br><br>Since <tt>LocationManager</tt> does not expose public constructor it is not possible to
 * implement its proxy. This class is workaround for the problem. All it does is call native methods
 * of LocationManager.
 * <br><br>In tests it is replaced with implementation which never uses native
 * <tt>LocationManager</tt> since for unknown reason it does not properly sets test location
 * (problem described on dev forums). Instead it has its own timer which simulates behaviour
 * of <tt>LocationManger</tt> by periodic calling {@link LocReceiverGps#onLocationChanged(Location)}
 * or {@link LocReceiverNet#onLocationChanged(Location)}.
 * <br><br>
 */
public interface ILocationManagerWrapper {

    // Location Services is part of the Google Play services APK. Since it's hard to anticipate
    // the state of the user's device, you should always check that the APK is installed before you
    // attempt to connect to Location Services.
    // https://docs.huihoo.com/android/4.4/training/location/retrieve-current.html
    @RequiresPermission(anyOf = {ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION})
    void requestLocationUpdates(String provider, long minTime, float minDistance,
                                LocationListener listener);

    @RequiresPermission(anyOf = {ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION})
    void requestLocationUpdates(String provider, long minTime, float minDistance,
                                LocationListener listener, Looper looper);

    void removeUpdates(LocationListener listener);

    boolean isProviderEnabled(String provider);
}
