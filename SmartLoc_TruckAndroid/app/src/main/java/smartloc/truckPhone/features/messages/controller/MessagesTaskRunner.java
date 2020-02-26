package smartloc.truckPhone.features.messages.controller;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.utils.Util;

//==================================================================================================
@Singleton
public class MessagesTaskRunner extends TaskRunner {

    private final String Tag = getClass().getSimpleName();


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public MessagesTaskRunner(
            @NonNull MessagesStorage storage,
            @NonNull Util util) {

        super(storage, util);
    }


    //==============================================================================================
    @Override
    protected void createTasks() {

    }
}
