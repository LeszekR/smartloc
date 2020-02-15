package smartloc.truckPhone.main.controller.dagger;


import android.content.Context;
import android.location.LocationManager;

import androidx.annotation.NonNull;
import dagger.Module;
import dagger.Provides;
import smartloc.truckPhone.main.controller.main.Main;

@Module
class AppModules {

    @Provides
    LocationManager locationManager(@NonNull Main main) {
        return (LocationManager) main.getSystemService(Context.LOCATION_SERVICE);
    }
}
