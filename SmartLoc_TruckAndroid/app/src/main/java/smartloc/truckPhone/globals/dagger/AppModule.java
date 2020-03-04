package smartloc.truckPhone.globals.dagger;


import android.content.Context;
import android.location.LocationManager;
import android.telephony.TelephonyManager;

import androidx.annotation.NonNull;
import dagger.Module;
import dagger.Provides;
import smartloc.truckPhone.main.controller.main.Main;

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
}
