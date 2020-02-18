package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive;

import javax.inject.Inject;

import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.main.model.StorageMain;

public class ReceiverTaskRunner extends TaskRunner {

    private final String Tag = getClass().getSimpleName();

    @Inject
    public ReceiverTaskRunner(StorageMain storage) {
        super(storage);
    }

    @Override
    protected void createTasks() {

    }
}
