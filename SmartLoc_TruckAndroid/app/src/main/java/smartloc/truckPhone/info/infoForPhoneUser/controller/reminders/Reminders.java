package smartloc.truckPhone.info.infoForPhoneUser.controller.reminders;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.globals.components.taskRunner.ILoopTaskSuccessChecker;


// =================================================================================================
@Singleton
public class Reminders implements ILoopTaskSuccessChecker {


    private final String TAG = getClass().getSimpleName();


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public Reminders() {}


    // ILoopTaskSuccessChecker
    // =============================================================================================
    @Override
    public boolean shouldRun(Enum id) {
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
        // TODO remove temp stub!
        return false;
    }
}
