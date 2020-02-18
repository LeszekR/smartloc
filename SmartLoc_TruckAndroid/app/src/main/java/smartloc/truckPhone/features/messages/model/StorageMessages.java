package smartloc.truckPhone.features.messages.model;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.main.controller.main.Main;

@Singleton
public class StorageMessages extends StorageBase {

    @Inject
    public StorageMessages(Main main) {
        super(main, "STORAGE_MESSAGES");
    }
}
