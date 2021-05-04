package smartloc.info.infoForPhoneUser.controller.reminders;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Getter;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.components.taskRunner.IELoopTask;
import smartloc.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.main.controller.main.AppState;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems.makeProblemsBrothersName;


@Singleton
public class Reminders implements ILoopTaskSuccessChecker {

    // TODO test: when all reminders inactive, and activate some,
    //  - reminders are shown immediately
    //  - with set of newProblems passed here
    //  - EMainTask.REMINDER interval is initially short
    //  - EMainTask.REMINDER interval becames long (1 hr) after first show of DialogFrag_Problems
    //  - if other problemArr Reminder dialog is in Dialogs.dialogQueue then it is dropped and never shows, instead new problems show

    private final AppState appState;
    private final Dialogs dialogs;

    @Getter private ProblemArr problems = null;
    private boolean success = false;


    @Inject
    public Reminders(
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {
        this.appState = appState;
        this.dialogs = dialogs;
    }

    @Override
    public boolean hasSuccess(IELoopTask id) {
        return success;
    }


    public boolean shouldRunOnStart(@NotNull ProblemArr newProblems){
        return problems == null || problems.hasNewElement(newProblems);
    }

    // TODO test:
    //  - when app visible - should show + return success + slow down reminders LoopTask in MainLoop
    //  - when app not visible - should not show + return no success + speed up LoopTask in MainLoop
    public void showReminders(@Nullable ProblemArr newProblems) {

        // We assume that between check appState.isAppVisible() and showing the dialog
        // the app remains visible. For simplicity we ignore the rare case of app being pushed
        // to back during the time. If it happens the the user will just not see the reminder once.
        //
        // "success" will be returned from ILoopTaskSuccessChecker.hasSuccess()
        if (!appState.isAppVisible()) {
            success = false;
            return;
        }

        // We only save new set of problems if the reminders-dialog will actually show. We keep
        // last-shown problems in memory only to save the user from repeating reminders too often
        // when the problems last seen have not changed actually.
        problems = newProblems;
        if (problems == null) {
            success = true;
            return;
        }

        // Remove previously scheduled askReminders dialogs from Dialogs.dialogQueue to
        // - stop them showing old set of problems
        // - guarantee only one reminders dialog will show in short sequence (dialogQueue shows all
        //   dialogs scheduled there in quick succession).
        dialogs.dropDialog(makeProblemsBrothersName(R.string.dialog_reminders));
        dialogs.askReminders(problems);
    }
}
