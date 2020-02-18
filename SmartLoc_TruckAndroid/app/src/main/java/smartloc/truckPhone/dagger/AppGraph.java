package smartloc.truckPhone.dagger;

import javax.inject.Singleton;

import dagger.Component;
import smartloc.truckPhone.features.messages.controller.MessagesTaskRunner;
import smartloc.truckPhone.features.messages.model.StorageMessages;
import smartloc.truckPhone.features.tracking.LocUtil;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.features.tracking.controller.locTaskRunner.LocTaskRunner;
import smartloc.truckPhone.features.tracking.controller.loc_provider.LocProviderGps;
import smartloc.truckPhone.features.tracking.controller.loc_provider.LocProviderNet;
import smartloc.truckPhone.features.tracking.model.StorageTrack;
import smartloc.truckPhone.info.infoForPhoneUser.controller.Info;
import smartloc.truckPhone.info.infoForServer.EventReport;
import smartloc.truckPhone.info.infoForServer.EventTaskRunner;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.main.mainTaskRunner.MainTaskRunner;
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.StorageMain;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.ReceiverTaskRunner;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Scheduler;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.SchedulerPositioned;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.SchedulerPositionedWaitingRoom;


@Singleton
@Component (modules = {AppModules.class, MainModule.class})
public interface AppGraph {

    Main main();
    MainTaskRunner mainTaskRunner();
    StorageMain storageMain();

    Permissions permissions();
    AppState appState();
    Info info();

    Scheduler scheduler();
    SchedulerPositioned schedulerPositioned();
    SchedulerPositionedWaitingRoom schedulerPositionWaitingRoom();

    EventReport eventReport();
    EventTaskRunner eventTaskRunner();

    LocTracker locTracker();
    LocTaskRunner locTaskRunner();
    LocProviderGps locProviderGps();
    LocProviderNet locProviderNet();
    LocUtil locUtil();
    StorageTrack storageTrack();

    MessagesTaskRunner messagesTaskRunner();
    StorageMessages storageMessages();

    ReceiverTaskRunner receiverTaskRunner();

    void inject(Main main);
}
