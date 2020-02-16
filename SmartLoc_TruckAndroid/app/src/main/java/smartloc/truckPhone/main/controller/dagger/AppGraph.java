package smartloc.truckPhone.main.controller.dagger;

import javax.inject.Singleton;

import dagger.Component;
import smartloc.truckPhone.features.tracking.LocUtil;
import smartloc.truckPhone.features.tracking.controller.loc_provider.LocProviderGps;
import smartloc.truckPhone.features.tracking.controller.loc_provider.LocProviderNet;
import smartloc.truckPhone.features.tracking.controller.LocTaskRunner;
import smartloc.truckPhone.features.tracking.model.StorageTrack;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.StorageMain;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Scheduler;


@Singleton
@Component (modules = {AppModules.class, MainModule.class})
public interface AppGraph {

    Main main();
    Permissions permissions();
    StorageMain storageMain();
    StorageTrack storageTrack();

    LocUtil locUtil();
    LocTaskRunner locTaskRunner();
    LocProviderGps locProviderGps();
    LocProviderNet locProviderNet();
    AppState appState();
    Scheduler scheduler();

    void inject(Main main);
}
