package smartloc.testInstrImplementations;

import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.GoogleApiAvailability;

import org.jetbrains.annotations.NotNull;
import org.mockito.Mockito;

import javax.inject.Singleton;

import dagger.Provides;
import smartloc.features.geofencing.model.GeofStorage;
import smartloc.features.messages.model.MessagesStorage;
import smartloc.features.orders.model.OrdersStorage;
import smartloc.features.tracking.model.LocStorage;
import smartloc.globals.configuration.Config;
import smartloc.globals.dagger.AppModule;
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

public class TestAppModule extends AppModule {

    @Override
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

//        return Mockito.mock(MockAppState.class);
        return Mockito.spy(new MockAppState(
                telephonyManager, locationManager, wifiManager, connectivityManager, googleApiAvailability,
                main, config, utilsTime,
                mainStorage, reqsStorage, locStorage, sendStorage, messagesStorage, ordersStorage, geofStorage,
                permissions, visibilityChecker, debugSettings));
    }

    @Override
    @Singleton
    @Provides
    protected ProblemFixer provideProblemFixer(Main main, AppState appState) {
        return Mockito.spy(new MockProblemFixer(main, appState));
    }
}
