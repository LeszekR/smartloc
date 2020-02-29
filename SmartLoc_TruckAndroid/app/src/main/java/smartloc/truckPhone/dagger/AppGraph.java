package smartloc.truckPhone.dagger;

import javax.inject.Singleton;

import dagger.Component;
import smartloc.truckPhone.components.problemList.ActvProblemList;
import smartloc.truckPhone.features.messages.controller.MessageUIUtility;
import smartloc.truckPhone.features.messages.controller.MessageUtility;
import smartloc.truckPhone.features.messages.controller.MessagesTaskRunner;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.features.messages.view.ActvMessagesQuick;
import smartloc.truckPhone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckPhone.features.orders.controller.OrderUIUtility;
import smartloc.truckPhone.features.orders.controller.OrderUtility;
import smartloc.truckPhone.features.orders.model.OrdersStorage;
import smartloc.truckPhone.features.orders.view.ActvOrderCurrent;
import smartloc.truckPhone.features.orders.view.ActvOrdersAll;
import smartloc.truckPhone.features.tracking.controller.LocActivator;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.features.tracking.controller.TrackingAutoActivator;
import smartloc.truckPhone.features.tracking.controller.locProvider.LocProvider;
import smartloc.truckPhone.features.tracking.controller.locProvider.LocProviderGps;
import smartloc.truckPhone.features.tracking.controller.locProvider.LocProviderNet;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.features.tracking.model.PositionFactory;
import smartloc.truckPhone.info.infoForPhoneUser.controller.Info;
import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgAskPhoneFrag;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgLocTrackerStartFrag;
import smartloc.truckPhone.info.infoForServer.EventReport;
import smartloc.truckPhone.info.infoForServer.EventTaskRunner;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckPhone.main.controller.main.mainLoop.MainLoopTimer;
import smartloc.truckPhone.main.controller.requirements.AuthenticationChecker;
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.MainStorage;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.main.view.ActvMain;
import smartloc.truckPhone.netGsmComm.controller.compression.CompressorTools;
import smartloc.truckPhone.netGsmComm.controller.compression.PositionCompareByTime;
import smartloc.truckPhone.netGsmComm.controller.compression.PositionsCompressor;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Receiver;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.ReceiverTaskRunner;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawSender;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.AsyncHttpRequest;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSenderSms;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacketFactory;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.PacketFromServerBox;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.PacketFromServerFactory;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Activation;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_ConfirmedMessageReception;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_ConfirmedMessageView;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Message;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Order;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_SpecificRequest;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerBox;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_ConfirmMessageReception;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_ConfirmMessageView;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Message;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_MessageWithImage;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.truckPhone.trySome.HttpsTester;
import smartloc.truckPhone.utils.GlobalJavascriptInterface;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.VisibilityChecker;
import smartloc.truckPhone.utils.debugTools.ActvDebug;
import smartloc.truckPhone.utils.debugTools.DebugSettings;


@Singleton
@Component (modules = {AppModule.class, MainModule.class})
public interface AppGraph {

    Main main();
    MainStorage mainStorage();
    MainLoop mainLoop();
    MainLoopTimer mainLoopTimer();

    ReqsStorage reqsStorage();
    Permissions permissions();
    AuthenticationChecker authenticationChecker();
    AppState appState();
    VisibilityChecker visibilityChecker();
    Info info();
    Util util();
    HttpsTester httpsTester();
    DebugSettings debugSettings();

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
    EventTaskRunner eventTaskRunner();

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

    MessagesTaskRunner messagesTaskRunner();
    MessagesStorage messagesStorage();
    MessageUtility messageUtility();
    MessageUIUtility messageUIUtility();

    OrdersStorage storageOrders();
    OrderUtility orderUtility();
    OrderUIUtility orderUIUtility();

    AsyncHttpRequest asyncHttpRequest();

    Receiver receiver();
    RawReceiver rawReceiver();
//    RawReceiverSms rawReceiverSms();
    ReceiverTaskRunner receiverTaskRunner();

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
}
