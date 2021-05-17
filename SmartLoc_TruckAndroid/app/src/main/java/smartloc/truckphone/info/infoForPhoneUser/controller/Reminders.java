package smartloc.truckphone.info.infoForPhoneUser.controller;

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
import smartloc.truckphone.main.model.ReqsStorage;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems.brothersId_Problems;


@Singleton
public class Reminders implements ILoopTaskSuccessChecker {

    private final AppState appState;
    private final Dialogs dialogs;
    private final ReqsStorage reqsStorage;

    @Getter private final ProblemArr problems = new ProblemArr();
    private boolean success = false;

    // TODO INFO: test read reminders from storage
    //  - create Reminders: problems are read from storage
    //  - kill-restore: read problems are equal to those before kill
    @Inject
    public Reminders(
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull ReqsStorage reqsStorage) {

        this.appState = appState;
        this.dialogs = dialogs;
        this.reqsStorage = reqsStorage;

        problems.restoreFromString(reqsStorage.getReminders());
    }


    @Override
    public boolean hasSuccess(IELoopTask id) {
        return success;
    }

    public boolean shouldRunOnStart(@NotNull ProblemArr newProblems) {
        return problems.missesElementFrom(newProblems);
    }

    // TODO INFO: test MainLoop REMINDER task
    //  - MainLoop: first call to show reminders => shows immediately
    //  - MainLoop: next call to show reminders + no new problems => shows after reminders-interval
    //  - MainLoop: next call to show reminders + has new problems => shows immediately
    //  - MainLoop: subsequent calls reduce number of problems until zero => at next reminders-interval does not show at all

    // TODO INFO: test showReminders
    //  - with app visible shows + hasSuccess() returns true / not visible doesn't + hasSuccess() returns false
    //  - with app visible saves new problems / not visible doesn't
    //  - with app visible: saves new set of problems: null or array
    //  - with more reminders scheduled in dialogs: removes brothers + shows only once + with new set of problems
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

        // We only setProblemsAndSave new set of problems if the reminders-dialog will actually show. We keep
        // last-shown problems in memory only to setProblemsAndSave the user from repeating reminders too often
        // when the problems last seen have not changed actually.
        setProblemsAndSave(newProblems);

        if (problems.isEmpty()) {
            success = true;
            return;
        }

        // Remove previously scheduled askReminders dialogs from Dialogs.dialogQueue to
        // - stop them showing old set of problems
        // - guarantee only one reminders dialog will show in short sequence (dialogQueue shows all
        //   dialogs scheduled there in quick succession).
        dialogs.dropDialog(brothersId_Problems(R.string.dialog_reminders, null));
        dialogs.askReminders();
    }

    private void setProblemsAndSave(@Nullable ProblemArr newProblems) {
        problems.clear();

        if (newProblems == null)
            reqsStorage.setReminders(null);

        else {
            problems.addAllElementsUnique(newProblems);
            reqsStorage.setReminders(problems.convertToString());
        }
    }
}
