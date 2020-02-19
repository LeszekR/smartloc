package smartloc.truckPhone.dagger;

import javax.inject.Singleton;

import dagger.Component;
import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.features.messages.controller.MessagesTaskRunner;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.features.tracking.LocUtil;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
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
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.MainStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.ReceiverTaskRunner;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandler_SpecificRequest;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.ActvDebug;


@Singleton
@Component (modules = {AppModules.class, MainModule.class})
public interface AppGraph {

    Main main();
    MainTaskRunner mainTaskRunner();
    MainStorage mainStorage();

    Permissions permissions();
    AppState appState();
    Info info();
    Util util();

    SchedulerMailbox schedulerInbox();
    SchedulerOutbox schedulerOutbox();
    SchedulerPositioned schedulerPositioned();
    SchedulerPositionedWaitingRoom schedulerPositionWaitingRoom();

    PacketFromServerHandler_SpecificRequest packetFromServerHandler_SpecificRequest();

    EventReport eventReport();
    EventTaskRunner eventTaskRunner();

    LocTracker locTracker();
    LocTaskRunner locTaskRunner();
    LocProviderGps locProviderGps();
    LocProviderNet locProviderNet();
    LocUtil locUtil();
    LocStorage locStorage();
    LocReadSave locReadSave();

    MessagesTaskRunner messagesTaskRunner();
    MessagesStorage messagesStorage();

    ReceiverTaskRunner receiverTaskRunner();

    void inject(Main main);
    void inject(BaseActivity baseActivity);
    void inject(ActvDebug actvDebug);
    void inject(DlgLocTrackerStartFrag dlgLocTrackerStartFrag);
}
