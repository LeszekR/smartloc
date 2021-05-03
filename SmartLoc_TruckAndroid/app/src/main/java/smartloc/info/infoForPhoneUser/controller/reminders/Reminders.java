package smartloc.info.infoForPhoneUser.controller.reminders;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Getter;
import lombok.Setter;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.components.taskRunner.IELoopTask;
import smartloc.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.main.controller.main.VisibilityChecker;
import smartloc.main.controller.main.mainLoop.EMainTask;
import smartloc.main.controller.main.mainLoop.MainLoop;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems.makeProblemsBrothersName;


@Singleton
public class Reminders implements ILoopTaskSuccessChecker {

    private final VisibilityChecker visibilityChecker;

    @Setter MainLoop mainLoop;
    @Setter Dialogs dialogs;

    @Getter private ProblemArr problems = null;
    private boolean success = false;

    @Inject
    public Reminders(@NotNull VisibilityChecker visibilityChecker) {
        this.visibilityChecker = visibilityChecker;
    }

    @Override
    public boolean hasSuccess(IELoopTask id) {
        return success;
    }

    // TODO test: when all reminders inactive, and activate some,
    //  - reminders are shown immediately
    //  - with set of newProblems passed here
    //  - EMainTask.REMINDER interval is initially short
    //  - EMainTask.REMINDER interval becames long (1 hr) after first show of DialogFrag_Problems
    //  - if other problemArr Reminder dialog is in Dialogs.dialogQueue then it is dropped and never shows, instead new problems show
    public void enableReminders(@NotNull ProblemArr newProblems) {
        boolean runOnStart = newProblems.equal(problems);
        problems = newProblems;

        if (runOnStart)
            dialogs.dropDialog(makeProblemsBrothersName(R.string.dialog_reminders));

        // "runOnStart=true" achieves this: each new reminder makes reminder window appear
        // immediately even if has been shown less than interval before;
        //
        // MainLoop (TaskRunner impl.) setSuccessDependantTask() will keep EMainTask.REMINDER
        // interval short until Reminders dialog is shown successfully - when MainLoop will
        // restore EMainTask.REMINDER to its LoopTask.successInterval
        mainLoop.enableTaskRepsUnlimited(EMainTask.REMINDER, runOnStart, true);
    }

    /**
     * Should only be called in {@link MainLoop#checkRequirements()} when found no problems
     * in the app state.
     */
    // TODO test: after disable LoopTask REMINDER in MainLoop should be deactivated
    public void disableReminders() {
        problems = null;
        mainLoop.disableTask(EMainTask.REMINDER);
    }

    // TODO test:
    //  - when app visible - should show + return success + slow down reminders LoopTask in MainLoop
    //  - when app not visible - should not show + return no success + speed up LoopTask in MainLoop
    public void showReminders() {
        success = visibilityChecker.isAppVisible();

        if (!success)
            return;

        dialogs.askReminders();
    }
}
