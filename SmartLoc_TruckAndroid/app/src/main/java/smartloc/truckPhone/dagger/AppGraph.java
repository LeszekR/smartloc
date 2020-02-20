package smartloc.truckPhone.dagger;

import javax.inject.Singleton;

import dagger.Component;
import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.features.messages.controller.MessagesTaskRunner;
import smartloc.truckPhone.features.messages.controller.TextMessageUIUtility;
import smartloc.truckPhone.features.messages.controller.TextMessageUtility;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.features.orders.controller.OrderUIUtility;
import smartloc.truckPhone.features.orders.controller.OrderUtility;
import smartloc.truckPhone.features.orders.model.OrdersStorage;
import smartloc.truckPhone.features.orders.view.ActvOrderCurrent;
import smartloc.truckPhone.features.orders.view.ActvOrdersAll;
import smartloc.truckPhone.features.tracking.LocUtil;
import smartloc.truckPhone.features.tracking.controller.LocActivator;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.features.tracking.controller.TrackingAutoActivator;
import smartloc.truckPhone.features.tracking.controller.locTaskRunner.LocTaskRunner;
import smartloc.truckPhone.features.tracking.controller.loc_provider.LocProviderGps;
import smartloc.truckPhone.features.tracking.controller.loc_provider.LocProviderNet;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.info.infoForPhoneUser.controller.Info;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgLocTrackerStartFrag;
import smartloc.truckPhone.info.infoForServer.EventReport;
import smartloc.truckPhone.info.infoForServer.EventTaskRunner;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.main.mainTaskRunner.MainTaskRunner;
import smartloc.truckPhone.main.controller.requirements.AuthenticationChecker;
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.MainStorage;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Receiver;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.ReceiverTaskRunner;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawReceiver;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.RawSender;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawReceiverSms;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawSms.RawSenderSms;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_SpecificRequest;
import smartloc.truckPhone.utils.GlobalJavascriptInterface;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.ActvDebug;


@Singleton
@Component (modules = {AppModules.class, MainModule.class})
public interface AppGraph {

    Main main();
    MainStorage mainStorage();
    MainTaskRunner mainTaskRunner();

    ReqsStorage reqsStorage();
    Permissions permissions();
    AuthenticationChecker authenticationChecker();
    AppState appState();
    Info info();
    Util util();

    GlobalJavascriptInterface javascriptInterface();

    SchedulerMailbox schedulerInbox();
    SchedulerOutbox schedulerOutbox();
    SchedulerPositioned schedulerPositioned();
    SchedulerPositionedWaitingRoom schedulerPositionWaitingRoom();

    Sender sender();
    SendStorage sendStorage();
    RawSender rawSender();
    RawSenderHttp rawSenderHttp();
    RawSenderSms rawSenderSms();

    PacketFromServerHandler_SpecificRequest packetFromServerHandler_SpecificRequest();

    EventReport eventReport();
    EventTaskRunner eventTaskRunner();

    LocTracker locTracker();
    LocStorage locStorage();
    LocTaskRunner locTaskRunner();
    LocProviderGps locProviderGps();
    LocProviderNet locProviderNet();
    LocReadSave locReadSave();
    LocUtil locUtil();
    TrackingAutoActivator trackingAutoActivator();
    LocActivator locActivator();

    MessagesTaskRunner messagesTaskRunner();
    MessagesStorage messagesStorage();
    TextMessageUtility textMessageUtility();
    TextMessageUIUtility textMessageUIUtility();

    OrderUtility orderUtility();
    OrderUIUtility orderUIUtility();
    OrdersStorage storageOrders();

    Receiver receiver();
    RawReceiver rawReceiver();
    RawReceiverSms rawReceiverSms();
    ReceiverTaskRunner receiverTaskRunner();

    void inject(Main main);
    void inject(BaseActivity baseActivity);
    void inject(ActvOrderCurrent actvOrderCurrent);
    void inject(ActvOrdersAll actvOrdersAll);
    void inject(ActvDebug actvDebug);
    void inject(DlgLocTrackerStartFrag dlgLocTrackerStartFrag);
}
