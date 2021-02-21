package smartloc.globals.dagger;


import android.content.Context;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.GoogleApiAvailability;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import dagger.Module;
import dagger.Provides;
import smartloc.main.controller.main.Main;

@Module
class AppModule {

    @Provides @Singleton
    LocationManager locationManager(@NonNull Main main) {
        return (LocationManager) main.getSystemService(Context.LOCATION_SERVICE);
    }

    @Provides @Singleton
    TelephonyManager telephonyManager(@NonNull Main main) {
        return (TelephonyManager) main.getSystemService(Context.TELEPHONY_SERVICE);
    }

    @Provides @Singleton
    WifiManager wifiManager(@NonNull Main main) {
        return (WifiManager) main.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    }

    @Provides @Singleton
    ConnectivityManager  connectivityManager(@NonNull Main main) {
        return (ConnectivityManager) main.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    @Provides @Singleton
    GoogleApiAvailability googleApiAvailability(@NonNull Main main) {
        return GoogleApiAvailability.getInstance();
    }
}
