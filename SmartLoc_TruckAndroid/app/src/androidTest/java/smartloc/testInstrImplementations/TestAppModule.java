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
import smartloc.features.tracking.controller.locProvider.LocProvider;
import smartloc.features.tracking.model.LocStorage;
import smartloc.features.tracking.model.PositionFactory;
import smartloc.globals.configuration.Config;
import smartloc.globals.dagger.AppModule;
import smartloc.globals.utils.UtilsTime;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.info.infoForPhoneUser.controller.reminders.Reminders;
import smartloc.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.info.infoForPhoneUser.view.dialogs.DialogsInjector;
import smartloc.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.controller.main.VisibilityChecker;
import smartloc.main.controller.main.mainLoop.MainLoop;
import smartloc.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.main.controller.requirements.Permissions;
import smartloc.main.model.MainStorage;
import smartloc.main.model.ReqsStorage;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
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

        return spy(new SpyAppState(
                telephonyManager, locationManager, wifiManager, connectivityManager, googleApiAvailability,
                main, config, utilsTime,
                mainStorage, reqsStorage, locStorage, sendStorage, messagesStorage, ordersStorage, geofStorage,
                permissions, visibilityChecker, debugSettings));
    }

    @Override
    @Singleton
    @Provides
    protected ProblemFixer provideProblemFixer(Main main, AppState appState) {
        return spy(new SpyProblemFixer(main, appState));
    }

    @Override
    @Singleton
    @Provides
    protected LocActivator provideLocActivator(@NonNull Main main,
                                               @NonNull AppState appState,
                                               @NonNull LocTracker locTracker,
                                               @NonNull EventReport eventReport,
                                               @NonNull LocStorage locStorage) {
        return spy(new LocActivator(main, appState, locTracker, eventReport, locStorage));
    }

    @Override
    @Singleton
    @Provides
    protected EventReport provideEventReport(@NonNull SchedulerPositioned schedulerPositioned,
                                             @NonNull LocTracker locTracker) {
        return spy(new EventReport(schedulerPositioned, locTracker));
    }

    @Override
    @Singleton
    @Provides
    protected Dialogs provideDialogs(@NonNull Main main,
                                     @NotNull DialogsInjector dialogsInjector,
                                     @NonNull AppState appState,
                                     @NonNull UtilsTime utilsTime,
                                     @NotNull ReqsStorage reqsStorage,
                                     @NonNull ProblemFixer problemFixer,
                                     @NonNull EventReport eventReport,
                                     @NonNull LocActivator locActivator) {
        return spy(new Dialogs(main, dialogsInjector, appState, utilsTime, reqsStorage, problemFixer, eventReport, locActivator));
    }

    @Override
    @Singleton
    @Provides
    protected Notifications provideNotifications(@NonNull Main main) {
        return spy(new Notifications(main));
    }

    @Override
    @Singleton
    @Provides
    protected LocTracker provideLocTracker(@NonNull Main main,
                                           @NonNull Config config,
                                           @NotNull UtilsTime utilsTime,
                                           @NonNull AppState appState,
                                           @NonNull LocStorage locStorage,
                                           @NonNull LocProvider locProvider,
                                           @NonNull PositionFactory positionFactory,
                                           @NonNull SchedulerMailbox schedulerMailbox,
                                           @NonNull SchedulerPositionedWaitingRoom waitingRoom) {
        return spy(new LocTracker(
                main, config, utilsTime, appState, locStorage, locProvider,
                positionFactory, schedulerMailbox, waitingRoom));
    }

    @Override
    @Singleton
    @Provides
    protected MainLoop provideMainLoop(@NonNull Config config,
                                       @NotNull UtilsTime utilsTime,
                                       @NonNull AppState appState,
                                       @NonNull MainStorage mainStorage,
                                       @NonNull MainLoopEngine mainLoopEngine,
                                       @NonNull LocTracker locTracker,
                                       @NonNull LocActivator locActivator,
                                       @NonNull Reminders reminders,
                                       @NonNull SchedulerPositionedWaitingRoom waitingRoom,
                                       @NonNull Sender sender) {
        return spy(new MainLoop(
                config, utilsTime, appState, mainStorage, mainLoopEngine, locTracker, locActivator,
                reminders, waitingRoom, sender));
    }

    @Override
    @Singleton
    @Provides
    public Reminders provideReminders(@NotNull AppState appState,
                                      @NotNull Dialogs dialogs) {
        return spy(new Reminders(appState, dialogs));
    }
}
