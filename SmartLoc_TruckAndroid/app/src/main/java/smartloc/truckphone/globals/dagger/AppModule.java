package smartloc.truckphone.globals.dagger;


import android.content.Context;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.GoogleApiAvailability;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import dagger.Module;
import dagger.Provides;
import smartloc.truckphone.features.geofencing.model.GeofStorage;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.controller.LocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.ExitDoor;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.controller.ProblemFixer;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForPhoneUser.view.sounds.Sound;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.VisibilityChecker;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.truckphone.main.controller.requirements.AuthenticationChecker;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerUtil;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandlerBox;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlerBox;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.truckphone.testTools.DebugSettings;

@Module
public class AppModule {

    @Singleton
    @Provides
    protected ILocationManagerWrapper provideLocationManager(@NonNull Main main) {
        return new LocationManagerWrapper(main);
//        return (LocationManager) main.getSystemService(Context.LOCATION_SERVICE);
    }

    @Singleton
    @Provides
    protected TelephonyManager provideTelephonyManager(@NonNull Main main) {
        return (TelephonyManager) main.getSystemService(Context.TELEPHONY_SERVICE);
    }

    @Singleton
    @Provides
    protected WifiManager provideWifiManager(@NonNull Main main) {
        return (WifiManager) main.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    }

    @Singleton
    @Provides
    protected ConnectivityManager provideConnectivityManager(@NonNull Main main) {
        return (ConnectivityManager) main.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    @Singleton
    @Provides
    protected GoogleApiAvailability provideGoogleApiAvailability(@NonNull Main main) {
        return GoogleApiAvailability.getInstance();
    }

    @Singleton
    @Provides
    protected Config provideConfig() {
        return new Config();
    }

    @Singleton
    @Provides
    protected UtilsTime provideUtilsTime() {
        return new UtilsTime();
    }

    @Singleton
    @Provides
    protected ExitDoor provideExitDoor(
            @NotNull Config config,
            @NotNull AppState appState,
            @NotNull EventReport eventReport,
            @NotNull LocStorage locStorage,
            @NotNull ReqsStorage reqsStorage,
            @NotNull LocActivator locActivator) {

        return new ExitDoor(config, appState, eventReport, locStorage, reqsStorage,locActivator);
    }

    @Singleton
    @Provides
    protected MainLoopEngine provideMainLoopEngine(@NotNull Config config) {
        return new MainLoopEngine(config);
    }

    @Singleton
    @Provides
    protected MainLoop provideMainLoop(
            @NonNull Config config,
            @NotNull UtilsTime utilsTime,
            @NonNull AppState appState,
            @NonNull MainStorage mainStorage,
            @NonNull MainLoopEngine mainLoopEngine,
            @NonNull LocTracker locTracker,
            @NonNull LocActivator locActivator,
            @NonNull Info info,
            @NonNull Reminders reminders,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull Sender sender,
            @NonNull Util util,
            @NonNull AuthenticationChecker authenticationChecker) {

        return new MainLoop(
                config, utilsTime, appState, mainStorage, mainLoopEngine, locTracker, locActivator,
                info, reminders, waitingRoom, sender, util, authenticationChecker);
    }

    @Singleton
    @Provides
    protected AppState provideAppState(
            @NotNull TelephonyManager telephonyManager,
            @NotNull ILocationManagerWrapper locationManager,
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
                main, config,
                utilsTime, mainStorage, reqsStorage, locStorage, sendStorage, messagesStorage, ordersStorage,
                geofStorage, permissions, visibilityChecker, debugSettings);
    }

    @Singleton
    @Provides
    protected ProblemFixer provideProblemFixer(Main main, AppState appState, Info info, LocActivator locActivator, Util util) {
        return new ProblemFixer(main, appState, info, locActivator);
    }

    @Singleton
    @Provides
    protected LocActivator provideLocActivator(
            @NonNull Config config,
            @NonNull AppState appState,
            @NonNull UtilsTime utilsTime,
            @NonNull LocTracker locTracker,
            @NonNull EventReport eventReport,
            @NonNull LocStorage locStorage,
            @NonNull GoogleGpsOnDialog googleGpsOnDialog) {
        return new LocActivator(config, appState, utilsTime, locTracker, eventReport, locStorage, googleGpsOnDialog);
    }

    @Singleton
    @Provides
    protected LocReceiver provideLocReceiver(
            @NonNull Config config,
            @NonNull AppState appState,
            @NonNull LocReceiverGps locReceiverGps,
            @NonNull LocReceiverNet locReceiverNet,
            @NonNull UtilsTime utilsTime) {

        return new LocReceiver(config, appState, locReceiverGps, locReceiverNet, utilsTime);
    }

    @Singleton
    @Provides
    protected LocReceiverGps provideLocReceiverGps(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull UtilsTime utilsTime,
            @NonNull Permissions permissions,
            @NotNull ILocationManagerWrapper locationManager,
            @NonNull DebugSettings debugSettings) {
        return new LocReceiverGps(main, config, utilsTime, permissions, locationManager, debugSettings);
    }

    @Singleton
    @Provides
    protected LocReceiverNet provideLocReceiverNet(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull UtilsTime utilsTime,
            @NonNull Permissions permissions,
            @NotNull ILocationManagerWrapper locationManager,
            @NonNull DebugSettings debugSettings) {
        return new LocReceiverNet(main, config, utilsTime, permissions, locationManager, debugSettings);
    }

    @Singleton
    @Provides
    protected LocTracker provideLocTracker(
            @NonNull Config config,
            @NotNull UtilsTime utilsTime,
            @NonNull AppState appState,
            @NonNull LocStorage locStorage,
            @NonNull LocReceiver locReceiver,
            @NonNull PositionFactory positionFactory,
            @NonNull SchedulerMailbox schedulerMailbox,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom) {

        return new LocTracker(
                config, utilsTime, appState, locStorage, locReceiver,
                positionFactory, schedulerMailbox, waitingRoom);
    }

    @Singleton
    @Provides
    protected EventReport provideEventReport(
            @NonNull SchedulerPositioned schedulerPositioned,
            @NonNull LocTracker locTracker) {
        return new EventReport(schedulerPositioned);
    }

    @Singleton
    @Provides
    protected GoogleGpsOnDialog provideGoogleGpsOnDialog(@NonNull AppState appState,
                                                         @NotNull VisibilityChecker visibilityChecker) {
        return new GoogleGpsOnDialog(appState);
    }

    @Singleton
    @Provides
    protected Dialogs provideDialogs(
            @NonNull AppState appState,
            @NotNull ReqsStorage reqsStorage) {
        return new Dialogs(appState, reqsStorage);
    }

    @Singleton
    @Provides
    protected Notifications provideNotifications(@NonNull Main main) {
        return new Notifications(main);
    }

    @Singleton
    @Provides
    public Reminders provideReminders(
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull ReqsStorage reqsStorage) {
        return new Reminders(appState, dialogs, reqsStorage);
    }

    @Singleton
    @Provides
    public Sound provideSound(Main main) {
        return new Sound(main);
    }

    @Singleton
    @Provides
    public Info provideInfo(
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull GoogleGpsOnDialog googleGpsOnDialog,
            @NotNull Notifications notifications,
            @NotNull Reminders reminders,
            @NotNull Sound sound,
            @NotNull Util util) {
        return new Info(appState, dialogs, googleGpsOnDialog, notifications, reminders, sound, util);
    }

    @Singleton
    @Provides
    public SchedulerMailbox provideSchedulerMailbox(
            @NonNull SchedulerOutbox schedulerOutbox,
            @NonNull PacketToServerHandler_Activate packetToServerHandler_Activate,
            @NonNull PacketToServerHandler_PositionReport packetToServerHandler_PositionReport) {
        return new SchedulerMailbox(schedulerOutbox, packetToServerHandler_Activate, packetToServerHandler_PositionReport);
    }

    @Singleton
    @Provides
    public SchedulerPositioned provideSchedulerPositioned(
            @NonNull AppState appState,
            @NonNull Info info,
            @NonNull LocTracker locTracker,
            @NonNull SchedulerPositionedWaitingRoom waitingRoom,
            @NonNull PacketToServerHandlerBox packetToServerHandlerBox,
            @NonNull PacketFromServerHandlerBox packetFromServerHandlerBox,
            @NonNull ServerCommandExecutor serverCommandExecutor) {
        return new SchedulerPositioned(appState, info, locTracker, waitingRoom, packetToServerHandlerBox, packetFromServerHandlerBox, serverCommandExecutor);
    }

    @Singleton
    @Provides
    public SchedulerPositionedWaitingRoom provideSchedulerPositionedWaitingRoom(
            @NonNull LocStorage locStorage,
            @NonNull SchedulerOutbox schedulerOutbox,
            @NonNull Sender sender,
            @NonNull PacketToServerUtil packetToServerUtil) {
        return new SchedulerPositionedWaitingRoom(locStorage, schedulerOutbox, sender, packetToServerUtil);
    }
}