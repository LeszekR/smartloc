package smartloc.globals.dagger;

import javax.inject.Singleton;

import dagger.Component;
import smartloc.features.geofencing.model.GeofStorage;
import smartloc.features.messages.controller.MessageUIUtility;
import smartloc.features.messages.controller.Messages;
import smartloc.features.messages.model.MessagesStorage;
import smartloc.features.messages.view.ActvMessages;
import smartloc.features.messages.view.ActvMessagesQuick;
import smartloc.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.features.orders.controller.OrderUIUtility;
import smartloc.features.orders.controller.Orders;
import smartloc.features.orders.model.OrdersStorage;
import smartloc.features.orders.view.ActvOrderCurrent;
import smartloc.features.orders.view.ActvOrdersAll;
import smartloc.features.tracking.controller.LocActivator;
import smartloc.features.tracking.controller.LocTracker;
import smartloc.features.tracking.controller.TrackingAutoActivator;
import smartloc.features.tracking.controller.locProvider.LocProvider;
import smartloc.features.tracking.controller.locProvider.LocProviderGps;
import smartloc.features.tracking.controller.locProvider.LocProviderNet;
import smartloc.features.tracking.model.LocStorage;
import smartloc.features.tracking.model.PositionFactory;
import smartloc.globals.components.problemList.ActvProblemList;
import smartloc.globals.configuration.Config;
import smartloc.globals.utils.GlobalJavascriptInterface;
import smartloc.globals.utils.Util;
import smartloc.globals.utils.UtilsTime;
import smartloc.globals.utils.VisibilityChecker;
import smartloc.info.infoForPhoneUser.controller.Info;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.info.infoForPhoneUser.controller.reminders.Reminders;
import smartloc.info.infoForPhoneUser.view.dialogs.DlgAskPhoneFrag;
import smartloc.info.infoForPhoneUser.view.dialogs.DlgAskRodoActv;
import smartloc.info.infoForPhoneUser.view.dialogs.DlgLocTrackerStartFrag;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.controller.main.mainLoop.MainLoop;
import smartloc.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.main.controller.requirements.AuthenticationChecker;
import smartloc.main.controller.requirements.Permissions;
import smartloc.main.model.MainStorage;
import smartloc.main.model.ReqsStorage;
import smartloc.main.view.ActvMain;
import smartloc.netGsmComm.controller.compression.CompressorTools;
import smartloc.netGsmComm.controller.compression.PositionCompareByTime;
import smartloc.netGsmComm.controller.compression.PositionsCompressor;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.Receiver;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.netGsmComm.controller.sendReceive.sendReceiveRaw.RawSender;
import smartloc.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.AsyncHttpRequest;
import smartloc.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSenderSms;
import smartloc.netGsmComm.model.SendStorage;
import smartloc.netGsmComm.model.packet.CompositePacketFactory;
import smartloc.netGsmComm.model.packet.PacketUtil;
import smartloc.netGsmComm.model.packetFromServerHandlers.PacketFromServerBox;
import smartloc.netGsmComm.model.packetFromServerHandlers.PacketFromServerFactory;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Activation;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_ConfirmedMessageReception;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_ConfirmedMessageView;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Message;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Order;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_SpecificRequest;
import smartloc.netGsmComm.model.packetToServerHandlers.PacketToServerBox;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Activate;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_ConfirmMessageReception;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_ConfirmMessageView;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Message;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_MessageWithImage;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.trySome.HttpsTester;
import smartloc.utils.debugTools.ActvDebug;
import smartloc.utils.debugTools.DebugSettings;


@Singleton
@Component (modules = {AppModule.class, MainModule.class})
public interface AppGraph {

    Main main();
    Config config();
    UtilsTime utilsTime();
    Util util();
    AppState appState();

    MainLoop mainLoop();
    MainStorage mainStorage();
    MainLoopEngine mainLoopTimer();

    ReqsStorage reqsStorage();
    Permissions permissions();
    AuthenticationChecker authenticationChecker();
    VisibilityChecker visibilityChecker();
    HttpsTester httpsTester();
    DebugSettings debugSettings();

    Info info();
    Reminders reminders();

    GlobalJavascriptInterface javascriptInterface();

    ProblemFixer problemFixer();

    SchedulerMailbox schedulerMailbox();
    SchedulerOutbox schedulerOutbox();
    SchedulerPositioned schedulerPositioned();
    SchedulerPositionedWaitingRoom schedulerPositionWaitingRoom();

    Sender sender();
    SendStorage sendStorage();
    RawSender rawSender();
    RawSenderHttp rawSenderHttp();
    RawSenderSms rawSenderSms();

    PacketUtil packetUtil();
    PacketFromServerFactory packetFactory();
    CompositePacketFactory compositePacketFactory();

    PacketToServerBox packetToServerHandlers();
    PacketToServerHandler_PositionReport packetToServerHandler_PositionReport();
    PacketToServerHandler_Activate packetToServerHandler_Activate();
    PacketToServerHandler_Message packetToServerHandler_Message();
    PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage();
    PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception();
    PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView();

    PacketFromServerBox packetFromServerHandlers();
    PacketFromServerHandler_SpecificRequest packetFromServerHandler_SpecificRequest();
    PacketFromServerHandler_Activation packetFromServerHandler_Activation();
    PacketFromServerHandler_Message packetFromServerHandler_Message();
    PacketFromServerHandler_ConfirmedMessageReception packetFromServerHandler_ConfirmedMessageReception();
    PacketFromServerHandler_ConfirmedMessageView packetFromServerHandler_ConfirmedMessageView();
    PacketFromServerHandler_Order packetFromServerHandler_Order();

    EventReport eventReport();
//    EventTaskRunner eventTaskRunner();

    LocTracker locTracker();
    LocStorage locStorage();
    LocProvider locProvider();
    LocProviderGps locProviderGps();
    LocProviderNet locProviderNet();
    LocActivator locActivator();
    TrackingAutoActivator trackingAutoActivator();

    PositionFactory positionFactory();
    PositionsCompressor positionsCompressor();
    PositionCompareByTime positionCompareByTime();
    CompressorTools compressorTools();

    MessagesStorage messagesStorage();
    Messages messages();
    MessageUIUtility messageUIUtility();

    OrdersStorage storageOrders();
    Orders orders();
    OrderUIUtility orderUIUtility();

    GeofStorage geofStorage();

    AsyncHttpRequest asyncHttpRequest();

    Receiver receiver();
    RawReceiver rawReceiver();
//    RawReceiverSms rawReceiverSms();

    ServerCommandExecutor serverCommandExecutor();

    void inject(Main main);
    void inject(ActvMain actvMain);
    void inject(ActvMessages actvMessages);
    void inject(ActvMessagesQuick actvMessagesQuick);
    void inject(ActvOrderCurrent actvOrderCurrent);
    void inject(ActvOrdersAll actvOrdersAll);
    void inject(ActvDebug actvDebug);
    void inject(DlgLocTrackerStartFrag dlgLocTrackerStartFrag);
    void inject(DlgAskPhoneFrag dlgAskPhoneFrag);
    void inject(ActvProblemList actvProblemList);
    void inject(DlgAskRodoActv dlgAskRodoActv);
}
