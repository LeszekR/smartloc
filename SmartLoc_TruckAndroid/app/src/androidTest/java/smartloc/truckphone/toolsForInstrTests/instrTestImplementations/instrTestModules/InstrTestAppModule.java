package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestModules;

import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.GoogleApiAvailability;

import org.jetbrains.annotations.NotNull;
import org.mockito.Mockito;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import dagger.Provides;
import smartloc.truckphone.features.geofencing.model.GeofStorage;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.dagger.AppModule;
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
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.EPacketFromServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerUtil;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandlerBox;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_Message;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlerBox;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.truckphone.testTools.DebugSettings;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestAppState;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestConfig;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestDialogs;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocationManager;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoopEngine;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestProblemFixer;

import static org.mockito.Mockito.spy;

public class InstrTestAppModule extends AppModule {

    @Override
    @Singleton
    @Provides
    protected ILocationManagerWrapper provideLocationManager(@NonNull Main main) {
        // do NOT create spy here - it is created in getInstance() and only returned here.
        // There its runnable gets reference to the spy. Otherwise you would have to create the
        // reference in the runnable here.
        return InstrTestLocationManager.getSpyInstance();
    }

    @Override
    @Singleton
    @Provides
    protected Config provideConfig() {
        return new InstrTestConfig();
    }

    @Override
    @Singleton
    @Provides
    protected ExitDoor provideExitDoor(
            @NotNull Config config,
            @NotNull AppState appState,
            @NotNull EventReport eventReport,
            @NotNull LocStorage locStorage,
            @NotNull ReqsStorage reqsStorage,
            @NotNull LocActivator locActivator) {

        return spy(new ExitDoor(config, appState, eventReport, locStorage, reqsStorage, locActivator));
    }

    @Override
    @Singleton
    @Provides
    protected MainLoopEngine provideMainLoopEngine(@NotNull Config config) {
        return spy(new InstrTestMainLoopEngine(config));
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
                                       @NonNull Info info,
                                       @NonNull Reminders reminders,
                                       @NonNull SchedulerPositionedWaitingRoom waitingRoom,
                                       @NonNull Sender sender,
                                       @NonNull Util util) {

        InstrTestMainLoop mainLoopSpy = Mockito.spy(new InstrTestMainLoop(
                config, utilsTime, appState, mainStorage, mainLoopEngine, locTracker, locActivator,
                info, reminders, waitingRoom, sender, util));

        mainLoopSpy.reCreateSpyDependencies(mainLoopEngine, locTracker, locActivator, info, reminders);

        return mainLoopSpy;
    }

    @Override
    @Singleton
    @Provides
    protected AppState provideAppState(@NotNull TelephonyManager telephonyManager,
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

        return Mockito.spy(new InstrTestAppState(
                telephonyManager, locationManager, wifiManager, connectivityManager, googleApiAvailability,
                main, config, utilsTime,
                mainStorage, reqsStorage, locStorage, sendStorage, messagesStorage, ordersStorage, geofStorage,
                permissions, visibilityChecker, debugSettings));
    }

    @Override
    @Singleton
    @Provides
    protected ProblemFixer provideProblemFixer(@NonNull Main main,
                                               @NonNull AppState appState,
                                               @NonNull Info info,
                                               @NonNull LocActivator locActivator,
                                               @NonNull Util util) {
        return Mockito.spy(new InstrTestProblemFixer(main, appState, info, locActivator, util));
    }

    @Override
    @Singleton
    @Provides
    protected LocActivator provideLocActivator(@NonNull Config config,
                                               @NonNull AppState appState,
                                               @NonNull UtilsTime utilsTime,
                                               @NonNull LocTracker locTracker,
                                               @NonNull EventReport eventReport,
                                               @NonNull LocStorage locStorage,
                                               @NonNull GoogleGpsOnDialog googleGpsOnDialog) {

        final LocActivator locActivatorSpy = spy(new LocActivator(config, appState, utilsTime, locTracker, eventReport, locStorage, googleGpsOnDialog));
        googleGpsOnDialog.setLocActivator(locActivatorSpy);

        return locActivatorSpy;
    }

    @Override
    @Singleton
    @Provides
    protected EventReport provideEventReport(@NonNull SchedulerPositioned schedulerPositioned,
                                             @NonNull LocTracker locTracker) {
        return spy(new EventReport(schedulerPositioned));
    }

    @Override
    @Singleton
    @Provides
    protected GoogleGpsOnDialog provideGoogleGpsOnDialog(@NonNull AppState appState,
                                                         @NotNull VisibilityChecker visibilityChecker) {
        return Mockito.spy(new GoogleGpsOnDialog(appState));
    }

    @Override
    @Singleton
    @Provides
    protected Dialogs provideDialogs(@NonNull AppState appState,
                                     @NotNull ReqsStorage reqsStorage) {
        return Mockito.spy(new InstrTestDialogs(appState, reqsStorage));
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
    protected LocReceiverGps provideLocReceiverGps(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull UtilsTime utilsTime,
            @NonNull Permissions permissions,
            @NotNull ILocationManagerWrapper locationManager,
            @NonNull DebugSettings debugSettings) {
//        return spy(new InstrTestLocReceiverGps(main, config, utilsTime, permissions, locationManager, debugSettings));
        return spy(new LocReceiverGps(main, config, utilsTime, permissions, locationManager, debugSettings));
    }

    @Override
    @Singleton
    @Provides
    protected LocReceiverNet provideLocReceiverNet(
            @NonNull Main main,
            @NonNull Config config,
            @NonNull UtilsTime utilsTime,
            @NonNull Permissions permissions,
            @NotNull ILocationManagerWrapper locationManager,
            @NonNull DebugSettings debugSettings) {
//        return spy(new InstrTestLocReceiverNet(main, config, utilsTime, permissions, locationManager, debugSettings));
        return spy(new LocReceiverNet(main, config, utilsTime, permissions, locationManager, debugSettings));
    }

    @Override
    @Singleton
    @Provides
    protected LocReceiver provideLocReceiver(
            @NonNull Config config,
            @NonNull AppState appState,
            @NonNull LocReceiverGps locReceiverGps,
            @NonNull LocReceiverNet locReceiverNet,
            @NonNull UtilsTime utilsTime) {

        LocReceiver locReceiverSpy = spy(new LocReceiver(config, appState, locReceiverGps, locReceiverNet, utilsTime));

        // we must set locReceiver to replace true object withSimple just created spy
        locReceiverGps.setLocReceiver(locReceiverSpy);
        locReceiverNet.setLocReceiver(locReceiverSpy);

        return locReceiverSpy;
    }

    @Override
    @Singleton
    @Provides
    protected LocTracker provideLocTracker(@NonNull Config config,
                                           @NotNull UtilsTime utilsTime,
                                           @NonNull AppState appState,
                                           @NonNull LocStorage locStorage,
                                           @NonNull LocReceiver locReceiver,
                                           @NonNull PositionFactory positionFactory,
                                           @NonNull SchedulerMailbox schedulerMailbox,
                                           @NonNull SchedulerPositionedWaitingRoom waitingRoom) {

        InstrTestLocTracker locTracker = spy(new InstrTestLocTracker(
                config, utilsTime, appState, locStorage, locReceiver,
                positionFactory, schedulerMailbox, waitingRoom));

        locTracker.reCreateSpyDependencies(locReceiver);

        return locTracker;
    }

    @Override
    @Singleton
    @Provides
    protected UtilsTime provideUtilsTime() {
        return spy(new UtilsTime());
    }


    @Override
    @Singleton
    @Provides
    public Reminders provideReminders(
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull ReqsStorage reqsStorage) {
        return spy(new Reminders(appState, dialogs, reqsStorage));
    }

    @Override
    @Singleton
    @Provides
    public Sound provideSound(Main main) {
        return spy(new Sound(main));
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

        Info info = spy(new Info(appState, dialogs, googleGpsOnDialog, notifications, reminders, sound, util));
        googleGpsOnDialog.setInfo(info);
//        googleGpsOnDialog.addObserver(info);
//        info.addObserver(dialogs);
        return info;
    }

    @Override
    @Singleton
    @Provides
    public SchedulerMailbox provideSchedulerMailbox(
            @NonNull SchedulerOutbox schedulerOutbox,
            @NonNull PacketToServerHandler_Activate packetToServerHandler_Activate,
            @NonNull PacketToServerHandler_PositionReport packetToServerHandler_PositionReport) {
        return spy(new SchedulerMailbox(schedulerOutbox, packetToServerHandler_Activate, packetToServerHandler_PositionReport));
    }

    @Override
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

        final SchedulerPositioned schedulerPositionedSpy = spy(new SchedulerPositioned(appState, info, locTracker, waitingRoom, packetToServerHandlerBox, packetFromServerHandlerBox, serverCommandExecutor));

        // circular dependencies
        ((PacketFromServerHandler_Message) packetFromServerHandlerBox
                .getHandlerFromServer(EPacketFromServer.MESSAGE)).setSchedulerPositioned(schedulerPositionedSpy);
        serverCommandExecutor.setSchedulerPositioned(schedulerPositionedSpy);

        return schedulerPositionedSpy;
    }

    @Override
    @Singleton
    @Provides
    public SchedulerPositionedWaitingRoom provideSchedulerPositionedWaitingRoom(
            @NonNull LocStorage locStorage,
            @NonNull SchedulerOutbox schedulerOutbox,
            @NonNull Sender sender,
            @NonNull PacketToServerUtil packetToServerUtil) {
        return spy(new SchedulerPositionedWaitingRoom(locStorage, schedulerOutbox, sender, packetToServerUtil));
    }
}
