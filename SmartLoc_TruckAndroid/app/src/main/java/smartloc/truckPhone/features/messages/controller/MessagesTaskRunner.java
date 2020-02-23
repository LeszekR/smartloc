package smartloc.truckPhone.features.messages.controller;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.components.taskRunner.TaskRunner;
import smartloc.truckPhone.features.messages.model.MessagesStorage;

//==================================================================================================
@Singleton
public class MessagesTaskRunner extends TaskRunner {

    private final String Tag = getClass().getSimpleName();


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public MessagesTaskRunner(MessagesStorage storage) {
        super(storage);
    }


    //==============================================================================================
    @Override
    protected void createTasks() {

    }
}
