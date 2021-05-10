package smartloc.truckphone.info.infoForPhoneUser.controller.reminders;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Getter;
import smartloc.truckphone.globals.components.problemList.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.R;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems.brothersId_Problems;


@Singleton
public class Reminders implements ILoopTaskSuccessChecker {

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
        dialogs.dropDialog(brothersId_Problems(R.string.dialog_reminders, null));
        dialogs.askReminders(problems);
    }
}
