package smartloc.info.infoForPhoneUser.controller.reminders;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.globals.components.taskRunner.IELoopTask;
import smartloc.globals.components.taskRunner.ILoopTaskSuccessChecker;


@Singleton
public class Reminders implements ILoopTaskSuccessChecker {

    private final String TAG = getClass().getSimpleName();


    @Inject
    public Reminders() {}


    @Override
    public boolean hasSuccess(IELoopTask id) {
        // TODO: restore => throw MException.getCompositeTo(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
        // TODO remove temp stub!
        return false;
    }
}
