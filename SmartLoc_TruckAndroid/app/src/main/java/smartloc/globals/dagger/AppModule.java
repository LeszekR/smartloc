package smartloc.globals.dagger;


import android.content.Context;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.GoogleApiAvailability;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import dagger.Module;
import dagger.Provides;
import smartloc.features.geofencing.model.GeofStorage;
import smartloc.features.messages.model.MessagesStorage;
import smartloc.features.orders.model.OrdersStorage;
import smartloc.features.tracking.model.LocStorage;
import smartloc.globals.configuration.Config;
import smartloc.globals.utils.UtilsTime;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.controller.main.VisibilityChecker;
import smartloc.main.controller.requirements.Permissions;
import smartloc.main.model.MainStorage;
import smartloc.main.model.ReqsStorage;
import smartloc.netGsmComm.model.SendStorage;
import smartloc.utils.debugTools.DebugSettings;

@Module
public class AppModule {

    @Singleton
    @Provides
    LocationManager locationManager(@NonNull Main main) {
        return (LocationManager) main.getSystemService(Context.LOCATION_SERVICE);
    }

    @Singleton
    @Provides
    TelephonyManager telephonyManager(@NonNull Main main) {
        return (TelephonyManager) main.getSystemService(Context.TELEPHONY_SERVICE);
    }

    @Singleton
    @Provides
    WifiManager wifiManager(@NonNull Main main) {
        return (WifiManager) main.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    }

    @Singleton
    @Provides
    ConnectivityManager connectivityManager(@NonNull Main main) {
        return (ConnectivityManager) main.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    @Singleton
    @Provides
    GoogleApiAvailability googleApiAvailability(@NonNull Main main) {
        return GoogleApiAvailability.getInstance();
    }


    @Singleton
    @Provides
    protected AppState provideAppState(@NotNull TelephonyManager telephonyManager,
                             @NotNull LocationManager locationManager,
                             @NotNull WifiManager wifiManager,
                             @NotNull ConnectivityManager connectivityManager,
                             @NotNull GoogleApiAvailability googleApiAvailability,

                             @NotNull Main main,
                             @NotNull Config config,
                             @NotNull UtilsTime utilsTime,

                             @NotNull MainStorage mainStorage,
                             @NotNull ReqsStorage reqsStorage,
                             @NotNull LocStorage locStorage,
                             @NotNull SendStorage sendStorage,
                             @NotNull MessagesStorage messagesStorage,
                             @NotNull OrdersStorage ordersStorage,
                             @NotNull GeofStorage geofStorage,

                             @NotNull Permissions permissions,
                             @NotNull VisibilityChecker visibilityChecker,
                             @NotNull DebugSettings debugSettings) {

        return new AppState(
                telephonyManager, locationManager, wifiManager, connectivityManager, googleApiAvailability,
                main, config, utilsTime,
                mainStorage, reqsStorage, locStorage, sendStorage, messagesStorage, ordersStorage, geofStorage,
                permissions, visibilityChecker, debugSettings);
    }

    @Singleton
    @Provides
    protected ProblemFixer provideProblemFixer(Main main, AppState appState) {
        return new ProblemFixer(main, appState);
    }
}
