package smartloc.truckPhone.features.messages.controller;

import javax.inject.Inject;

import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.messages.model.StorageMessages;

public class MessagesTaskRunner extends TaskRunner {

    private final String Tag = getClass().getSimpleName();

    @Inject
    public MessagesTaskRunner(StorageMessages storage) {
        super(storage);
    }

    @Override
    protected void createTasks() {

    }
}
