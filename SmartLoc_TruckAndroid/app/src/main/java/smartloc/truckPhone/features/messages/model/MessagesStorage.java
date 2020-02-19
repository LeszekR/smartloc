package smartloc.truckPhone.features.messages.model;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.main.controller.main.Main;

@Singleton
public class MessagesStorage extends StorageBase {

    @Inject
    public MessagesStorage(Main main) {
        super(main, "STORAGE_MESSAGES");
    }
}
