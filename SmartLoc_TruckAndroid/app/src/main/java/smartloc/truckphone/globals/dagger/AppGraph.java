package smartloc.truckphone.globals.dagger;

import javax.inject.Singleton;

import dagger.Component;
import smartloc.truckphone.features.geofencing.model.GeofStorage;
import smartloc.truckphone.features.messages.controller.MessageUIUtility;
import smartloc.truckphone.features.messages.controller.Messages;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.messages.view.ActvMessages;
import smartloc.truckphone.features.messages.view.ActvMessagesQuick;
import smartloc.truckphone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckphone.features.orders.controller.OrderUIUtility;
import smartloc.truckphone.features.orders.controller.Orders;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.orders.view.ActvOrderCurrent;
import smartloc.truckphone.features.orders.view.ActvOrdersAll;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverGps;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiverNet;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.GlobalJavascriptInterface;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.ProblemFixer;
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
import smartloc.truckphone.main.view.ActvMain;
import smartloc.truckphone.netGsmComm.controller.compression.CompressorTools;
import smartloc.truckphone.netGsmComm.controller.compression.PositionCompareByTime;
import smartloc.truckphone.netGsmComm.controller.compression.PositionsCompressor;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Receiver;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawSender;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.AsyncHttpRequest;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSenderSms;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.CompositePacketFactory;
import smartloc.truckphone.netGsmComm.model.packet.PacketFromServerFactory;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerUtil;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandlerBox;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_Activation;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_ConfirmedMessageReception;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_ConfirmedMessageView;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_Message;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_Order;
import smartloc.truckphone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_SpecificRequest;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlerBox;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmMessageReception;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmMessageView;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Message;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_MessageWithImage;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.truckphone.testTools.ActvDebug;
import smartloc.truckphone.testTools.DebugSettings;
import smartloc.truckphone.trySome.HttpsTester;


@Singleton
@Component (modules = {AppModule.class, MainModule.class})
public interface AppGraph {

    ILocationManagerWrapper locationManager();

    Main main();
    Config config();
    UtilsTime utilsTime();
    Util util();
    AppState appState();

    MainLoop mainLoop();
    MainStorage mainStorage();
    MainLoopEngine mainLoopEngine();

    ReqsStorage reqsStorage();
    Permissions permissions();
    AuthenticationChecker authenticationChecker();
    VisibilityChecker visibilityChecker();
    HttpsTester httpsTester();
    DebugSettings debugSettings();

    Info info();
    Dialogs dialogs();
    Reminders reminders();
    Notifications notifications();
    Sound sound();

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

    PacketToServerUtil packetUtil();
    PacketFromServerFactory packetFactory();
    CompositePacketFactory compositePacketFactory();

    PacketToServerHandlerBox packetToServerHandlers();
    PacketToServerHandler_PositionReport packetToServerHandler_PositionReport();
    PacketToServerHandler_Activate packetToServerHandler_Activate();
    PacketToServerHandler_Message packetToServerHandler_Message();
    PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage();
    PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception();
    PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView();

    PacketFromServerHandlerBox packetFromServerHandlers();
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
    LocReceiver locReceiver();
    LocReceiverGps locReceiverGps();
    LocReceiverNet locReceiverNet();
    LocActivator locActivator();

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
//    void inject(ActvProblemList actvProblemList);
}
