package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.main.model.MainStorage;


//==================================================================================================
@Singleton
public class ReceiverTaskRunner extends TaskRunner {

    private final String Tag = getClass().getSimpleName();


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public ReceiverTaskRunner(@NonNull MainStorage storage) {
        super(storage);
    }


    // =============================================================================================
    @Override
    protected void createTasks() {

    }
}
