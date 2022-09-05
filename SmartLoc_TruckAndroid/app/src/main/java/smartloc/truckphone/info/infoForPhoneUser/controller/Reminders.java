package smartloc.truckphone.info.infoForPhoneUser.controller;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Getter;
import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.components.taskRunner.IELoopTask;
import smartloc.truckphone.globals.components.taskRunner.ILoopTaskSuccessChecker;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.main.view.ActvMain;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems.brothersId_Problems;

/**
 * Class controlling showing reminders-dialog.
 * <br><br>
 * Its purposes:
 * <ul>
 *     <li>keep track of last shown {@link EProblem}s</li>
 *     <li>supply information for {@link MainLoop} whether the dialog should bo shown (new problems
 *     appeared)</li>
 *     <li>supply information for {@link MainLoop} whether the dialog has been shown at the last attempt
 *     (the app was visible, the dialog appeared)</li>
 *     <li>etc.</li>
 *     // TODO 3: finish javadoc here
 *     <li></li>
 * </ul>
 */
@Singleton
public class Reminders implements ILoopTaskSuccessChecker {


    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private final AppState appState;
    private final Util util;
    private final Dialogs dialogs;
    private final ReqsStorage reqsStorage;

    @Setter private MainLoop mainLoop;

    // Getter only for testing problems read from storage
    @Getter private final ProblemArr problems = new ProblemArr();
    private boolean success = false;

    @Inject
    public Reminders(
            @NotNull AppState appState,
            @NotNull Util util,
            @NotNull Dialogs dialogs,
            @NotNull ReqsStorage reqsStorage) {

        this.appState = appState;
        this.util = util;
        this.dialogs = dialogs;
        this.reqsStorage = reqsStorage;

        problems.restoreFromString(reqsStorage.getReminders());
    }


    @Override
    public boolean hasSuccess(IELoopTask id) {
        return success;
    }

    /** For {@link MainLoop} only - to decide whether to run <tt>MAINLOOP_REMINDERS</tt> task right now.
     * <br><br>
     * <tt>MainLoop</tt> should run the task it whenever:
     * <ul>
     *     <li>a problem appeared that is not yet on <tt>problems</tt> list here - to show
     *     <tt>Reminders</tt> dialog immediately (and not wait for next time <tt>Reminders</tt>
     *     have been scheduled for),</li>
     *     <li>all reminder problems have just been fixed - to cancel notification and remove
     *     reminders-dialog from <tt>Dialogs.dialogQueue</tt>.</li>
     * </ul>
     */
    public boolean shouldRunRemindersNow(@Nullable ProblemArr newProblems) {
        return  util.isArrayEmpty(problems) != util.isArrayEmpty(newProblems)
                || problems.missesElementFrom(newProblems);
    }


    /**
     * Only to be called from notification.
     */
    public void checkShowReminders() {
        final ProblemArr problems = appState.checkForReminders();

        // We set MainLoop.task[MAINLOOP_REMINDERS].interval to successInterval since we are showing
        // reminders right now and reminders' interval depends on showing success - once shown we
        // slow it down. Slowing-down MUST be done before remindersSetProblemsAndToggle since only
        // there mainLoop (as TaskRunner) enables the task (if we have problems) during which it
        // only reads its current interval, never changes it - hence we must set it to slow-interval
        // prior to enabling. And we do not want reminders-task to be run shortly after with
        // fast-interval.
        mainLoop.slowDownReminders();

        // Here
        // - if problems!=null reminders dialog and notification will be shown immediately
        // - else - dialog will not be shown and notification will be cancelled
        // Set MainLoop.task[MAINLOOP_REMINDERS].timeNextRun - since this is called outside MainLoop
        mainLoop.remindersSetProblemsAndToggle(problems);

        if (problems == null)
            showReminders(null, true);
    }

    /**
     * @param newProblems Problems passed here WILL NOT REPLACE but WILL BE ADDED to problems saved
     *                    before - this way any class can ask reminders only with problems
     *                    important to it, while not affecting other problems found in other parts
     *                    of the app. E.g. {@link Info#showServerStatus(ProblemArr)}
     *                    triggered by server-status button in {@link ActvMain} will add
     *                    server-problems if they arose after the last run of
     *                    {@link MainLoop#runAllTasks()} <br><br>
     * @param immediately <ul>
     *                    <li> <tt>true</tt>: will show reminders dialog immediately - not waiting
     *                    for other dialogs in {@link Dialogs#dialogQueue}, </li>
     *                    <li> <br><tt>false</tt>: will schedule the dialog at the end of {@link Dialogs#dialogQueue} </li>
     *                    </ul>
     */
    public void showReminders(@Nullable ProblemArr newProblems, boolean immediately) {

        // We assume that between check appState.isAppVisible() and showing the dialog
        // the app remains visible. For simplicity we ignore the rare case of app being pushed
        // to back during the time. If it happens the the user will just not see the reminders once.
        //
        // "success" will be returned from ILoopTaskSuccessChecker.hasSuccess()
        if (!appState.isAppVisible()) {
            success = false;
            return;
        }

        // Problems passed here WILL NOT REPLACE but WILL BE ADDED to memorized problems - this way
        // e.g. Info can ask reminders with server problems only, while not affecting other problems
        // found in other parts of the app.
        // We only setProblemsAndSave new set of problems if the reminders-dialog will actually show.
        // We keep last-shown problems in memory to prevent the user from being nagged by repeated
        // reminders too often when the problems last seen have not changed actually.
        setProblemsAndSave(newProblems);

        // This will tell MainLoop to slow down task MAINLOOP_REMINDERS interval to its successInterval (long
        // interval - e.g. 1 hour) and set its timeNextRun - time for next show of Reminders dialog
        // - after the long interval passes. MainLoop will read the value from hasSuccess() here.
        success = true;

        // Remove previously scheduled askReminders dialogs from Dialogs.dialogQueue to:
        // - stop them showing old set of problems
        // - guarantee only one reminders dialog will show in short sequence (dialogQueue shows all
        //   dialogs scheduled there in quick succession, hence here we remove other already
        //   scheduled reminders-dialogs from the queue).
        dialogs.dropDialog(makeBrotherRemindersName());

        if (immediately)
            // Notification should call Reminders immediately - at the front of dialogQueue
            dialogs.repeatReminders();

        else
            // MainLoop will schedule Reminders at the end of dialogQueue
            dialogs.askReminders();
    }

    @NotNull
    public static String makeBrotherRemindersName() {
        return brothersId_Problems(R.string.dialog_reminders_with_problems, R.string.dialog_reminders_ok);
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
