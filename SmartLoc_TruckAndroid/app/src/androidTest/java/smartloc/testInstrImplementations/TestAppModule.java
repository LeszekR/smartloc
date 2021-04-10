package smartloc.testInstrImplementations;

import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.GoogleApiAvailability;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import dagger.Provides;
import smartloc.features.geofencing.model.GeofStorage;
import smartloc.features.messages.model.MessagesStorage;
import smartloc.features.orders.model.OrdersStorage;
import smartloc.features.tracking.controller.LocActivator;
import smartloc.features.tracking.controller.LocTracker;
import smartloc.features.tracking.model.LocStorage;
import smartloc.globals.configuration.Config;
import smartloc.globals.dagger.AppModule;
import smartloc.globals.utils.Util;
import smartloc.globals.utils.UtilsTime;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.controller.main.VisibilityChecker;
import smartloc.main.controller.requirements.Permissions;
import smartloc.main.model.MainStorage;
import smartloc.main.model.ReqsStorage;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.netGsmComm.model.SendStorage;
import smartloc.utils.debugTools.DebugSettings;

import static org.mockito.Mockito.spy;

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

//        return Mockito.mock(SpyAppState.class);
        return spy(new SpyAppState(
                telephonyManager, locationManager, wifiManager, connectivityManager, googleApiAvailability,
                main, config, utilsTime,
                mainStorage, reqsStorage, locStorage, sendStorage, messagesStorage, ordersStorage, geofStorage,
                permissions, visibilityChecker, debugSettings));
    }

    @Override @Singleton @Provides
    protected ProblemFixer provideProblemFixer(Main main, AppState appState) {
        return spy(new SpyProblemFixer(main, appState));
    }

    @Override @Singleton @Provides
    protected LocActivator provideLocActivator(
            @NonNull Main main,
            @NonNull AppState appState,
            @NonNull LocTracker locTracker,
            @NonNull EventReport eventReport,
            @NonNull LocStorage locStorage,
            @NonNull Util util) {
        return spy(new LocActivator(main, appState, locTracker, eventReport, locStorage, util));
    }

    @Override @Singleton @Provides
    protected EventReport provideEventReport(
            @NonNull SchedulerPositioned schedulerPositioned,
            @NonNull LocTracker locTracker) {
        return spy(new EventReport(schedulerPositioned, locTracker));
    }

    @Override @Singleton @Provides
    protected Dialogs provideDialogs(
            @NonNull Main main,
            @NonNull AppState appState,
            @NonNull UtilsTime utilsTime,
            @NotNull ReqsStorage reqsStorage,
            @NonNull ProblemFixer problemFixer,
            @NonNull EventReport eventReport,
            @NonNull LocActivator locActivator) {
        return spy(new Dialogs(main, appState, utilsTime, reqsStorage, problemFixer, eventReport,locActivator));
    }
}
