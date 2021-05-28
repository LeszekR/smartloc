package smartloc.truckphone.info.infoForPhoneUser.controller;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Getter;
import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.problemList.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.utils.debugTools.MyLog;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems.brothersId_Problems;


@Singleton
public class Reminders implements ILoopTaskSuccessChecker {


    private final String TAG = getClass().getSimpleName();

    private final AppState appState;
    private final Dialogs dialogs;
    private final ReqsStorage reqsStorage;

    @Setter private MainLoop mainLoop;

    // Getter only for testing problems read from storage
    @Getter private final ProblemArr problems = new ProblemArr();
    private boolean success = false;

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
        MyLog.v(TAG, "::::>> shouldRunOnStart() = " + problems.missesElementFrom(newProblems));
        return problems.missesElementFrom(newProblems);
    }

    // TODO 0: INFO test MainLoop REMINDER task
    //  - MainLoop: first call to show reminders => shows immediately
    //  - MainLoop: next call to show reminders + no new problems => shows only after reminders-interval
    //  - MainLoop: next call to show reminders + some problems fixed => shows only after reminders-interval
    //  - MainLoop: next call to show reminders + has new problems => shows immediately
    //  - MainLoop: subsequent calls have reduced number of problems until zero => at next reminders-interval does not show at all

    // TODO 0: NOTIFICATION test reminders shown from notification
    //  - when app running visible / running in back / (not running - manually)
    //  - with problems / no problems
    //  - reminders show problems / show ok-message
    //  - MainLoop task[REMINDERS] timeNextRun is set as now + successInterval / or disabled
    //  - previously scheduled Dialogs.askReminders() dialog is dropped after showing reminders from notification

    public void checkShowReminders() {
        final ProblemArr problems = appState.checkRequirementsBase();

        // Set MainLoop.task[REMINDERS].timeNextRun - since this is called outside MainLoop
        mainLoop.reminderToggleEnabled(problems, false);

        showReminders(problems);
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

        // We only setProblemsAndSave new set of problems if the reminders-dialog will actually show. We keep
        // last-shown problems in memory only to setProblemsAndSave the user from repeating reminders too often
        // when the problems last seen have not changed actually.
        setProblemsAndSave(newProblems);

        // This will tell MainLoop to slow down task REMINDERS interval to its successInterval (long one)
        // and set its timeNextRun - time for next show of Reminders dialog - after the long interval
        // passes. MainLoop will read the value from hasSuccess() here.
        success = true;

        // Remove previously scheduled askReminders dialogs from Dialogs.dialogQueue to
        // - stop them showing old set of problems
        // - guarantee only one reminders dialog will show in short sequence (dialogQueue shows all
        //   dialogs scheduled there in quick succession).
        dialogs.dropDialog(makeBrotherRemindersName());
        dialogs.askReminders();
    }

    @NotNull
    public static String makeBrotherRemindersName() {
        return brothersId_Problems(R.string.dialog_reminders, null);
    }

    private void setProblemsAndSave(@Nullable ProblemArr newProblems) {

        if (newProblems == null) {
            problems.clear();
            reqsStorage.setReminders(null);

        } else {
            problems.clear();
            problems.addAll(newProblems);
            reqsStorage.setReminders(problems.convertToString());
        }
    }
}
