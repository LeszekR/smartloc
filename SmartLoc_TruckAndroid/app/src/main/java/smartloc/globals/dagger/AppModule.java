package smartloc.globals.dagger;


import android.content.Context;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import androidx.annotation.NonNull;
import dagger.Module;
import dagger.Provides;
import smartloc.main.controller.main.Main;

@Module
class AppModule {

    @Provides
    LocationManager locationManager(@NonNull Main main) {
        return (LocationManager) main.getSystemService(Context.LOCATION_SERVICE);
    }

    @Provides
    TelephonyManager telephonyManager(@NonNull Main main) {
        return (TelephonyManager) main.getSystemService(Context.TELEPHONY_SERVICE);
    }

    @Provides
    WifiManager wifiManager(@NonNull Main main) {
        return (WifiManager) main.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    }

    @Provides
    ConnectivityManager  connectivityManager(@NonNull Main main) {
        return (ConnectivityManager) main.getSystemService(Context.CONNECTIVITY_SERVICE);
    }
}
