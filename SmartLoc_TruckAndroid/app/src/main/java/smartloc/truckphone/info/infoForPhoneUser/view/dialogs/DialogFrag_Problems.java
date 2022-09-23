package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;

import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.ProblemFixer;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.testTools.DebugSettings;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

/**
 * Class creating dialog showing a list of multiple {@link EProblem}s as clickable views for the
 * user to tap each of them and fix the problem
 * <br><br>After each such fix the <tt>DialogFrag_Problems</tt> must return to front from
 * {@link Dialogs#dialogQueue} LIFO style for the user to fix next problem. This is achieved in
 * <tt>onDetach()</tt> by calling {@link DialogFrag_Problems#repeatDialogRunnable} what schedules the
 * same dialog {@link Dialogs#dialogQueue} FIFO, resulting in the dialog being
 * called back immediately after the fix. At this point fresh list of {@link EProblem}s in the
 * scope of this <tt>DialogFrag_Problems</tt> is checked immediately before showing the dialog and
 * it is shown accordingly.
 * <br><br>Once all the problems are fixed {@link DialogFrag_Problems} implementation
 * with non-null {@link DialogFrag_Problems#messageAllFixedId} will show once (to tell the user that
 * whatever was blocked by the problems is now ready to use)
 * <br>Implementation with <tt>null
 * messageAllFixedId</tt> will never show again.
 * <br><br>
 *
 * @see Dialogs
 */
public class DialogFrag_Problems extends DialogFragBase {

    @NotNull protected final Info info;
    @NotNull protected final ProblemFixer problemFixer;

    /**
     * Method of {@link Dialogs} which shows this dialog. It is then passed to
     * <tt>onClickListeners</tt> of the dialog {@link ProblemFixButton}s and they call it in their
     * {@link ProblemFixButton#fixOnClick()}. This way after fixing a problem this dialog comes back
     * for the user to fix next problem (unless all problems have been fixed and
     * <tt>messageAllFixedId==null</tt>, when the dialog will not show again)
     */
    @Setter private Runnable repeatDialogRunnable;

    /**
     * Method of {@link AppState} that returns <tt>@Nullable ProblemArr</tt> with {@link EProblem}s
     * that this dialog is supposed to ask the user to get fixed. <br>By the time this dialog comes
     * to front of {@link Dialogs#dialogQueue} and its {@link DialogFragBase#showDialog()} is called
     * it will call <tt>checkProblemArrCall.call()</tt> and:
     * <ul>
     * <li>if any of the problems persist - it will show with message for <tt>messageFixProblemsId</tt>.
     *   <br> In such a case {@link Dialogs#showNextDialog()} will be called in {@link DialogFragBase#onDestroy()},
     *   </li>
     * <li>if all the problems have been fixed - it will show with message for <tt>messageAllFixedId</tt>,
     *   unless <tt>messageAllFixedId==null</tt> when this dialog will not show at all.<br> In such a case
     *   {@link Dialogs#showNextDialog()} will be called immediately.
     * <p>
     * </ul?
     */
    @Setter private Callable<ProblemArr> checkProblemArrCall;

    @Setter protected int messageFixProblemsId;

    /**
     * If <tt>null</tt> then once all problems are fixed the dialog will NOT show. <p>If not
     * <tt>null</tt> then onc all problems are fixed the dialog will show success message, which
     * should tell the user that they can proceed with whatever they wanted to do, when this dialog
     * appeared presenting them with problems to fix.
     */
    @Setter protected Integer messageAllFixedId;

    @Setter
    @Nullable
    protected ProblemArr problems = null;
    private boolean isCancel;
    private boolean isDismiss = false;

    public DialogFrag_Problems() {
        super();
        this.problemFixer = main.appGraph.problemFixer();
        this.info = main.appGraph.info();
        dialogs.inject(this);
    }

    @Override
    public boolean dropWaitingBrothers() {
        // TODO 9: verify - practice may show which is better for the user: drop waiting
        //  brothers (DialogFrag_Problems objects with the same message) when:
        //  - all problems of this dialog have been fixed; in such a case when problems are not
        //  solved this dialog will show many times in a row (if scheduled multiple times).
        //  - or always; in such a case no matter the outcome other such dialogs, if scheduled,
        //  will never show.
        return noProblems() || isCancel;
//        return true;
    }

    @Override
    public String brothersId() {
        return brothersId_Problems(messageFixProblemsId, messageAllFixedId);
    }

    public static String brothersId_Problems(int messageFixProblemsId, @Nullable Integer messageAllFixedId) {
        return makeBrothersId(DialogFrag_Problems.class.getName(), messageFixProblemsId, messageAllFixedId);
    }

    @NotNull
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_problem_multi_fix,
                getString(messageFixProblemsId))
                .buttonYes(addButton(
                        getString(R.string.dialog_button_cancel),
                        (v) -> butCancelOnClick()))
                .build();
    }

//    /**
//     * Separate method for getting <tt>DialogParamsBuilder</tt> to make it possible for inheriting
//     * classes to add buttons.
//     *
//     * @see DialogFrag_Problems_FixLocating
//     */
//    @NotNull
//    protected DialogParams.DialogParamsBuilder getDialogParamsBuilder() {
//        return DialogParams.builder(
//                R.layout.dialog_problem_multi_fix,
//                getString(messageFixProblemsId))
//                .buttonYes(addButton(
//                        getString(R.string.dialog_button_cancel),
//                        (v) -> butCancelOnClick()));
//    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        if (isDismiss)
            return;

        // here problems have just been refreshed in showDialog()
        if (noProblems()) {

            // This case must never happen - if problems=null and messageAllFixedId=null
            // then in onAttach() the isDismis=true should be set - resulting in prepViewCustom()
            // return prior to this line and then the whole dialog being dismissed in onStart().
            assert messageAllFixedId != null;

            setMessage(view, getString(messageAllFixedId));
            view.findViewById(R.id.dialog_multi_fix_scrollview).getLayoutParams().height = 0;
            buttonYes.setText(getString(R.string.dialog_button_ok));
            setMyOnClickListener(buttonYes, null);

        } else {
            setMessage(view, getString(messageFixProblemsId));

            ProblemArr problemsToShow = problems.prepForProblemList();
            LinearLayout problemList = view.findViewById(R.id.dialog_multi_fix_problem_list);

            for (EProblem problem : problemsToShow)
                problemList.addView(new ProblemFixButton(requireContext(), this, problem));
        }
    }

    /**
     * Fixes the problem and brings back this dialog to front:
     * <ul>
     *     <li>first: will call {@link ProblemFixer#fix(EProblem)} to fix whatever
     *     <tt>problem</tt> is passed to this <tt>ProblemFixButton</tt></li>
     *     <li>then, after fixing the problem: will show back this {@link DialogFrag_Problems}
     *     where {@link ProblemFixButton} was tapped - either to present the user with the
     *      remaining problems or with message that all the problems have been fixed and the
     *     user may now close parent  {@link DialogFrag_Problems}, or will not show the
     *     <tt>DialogFrag_Problems</tt> at all if its <tt>messageAllFixedId==null</tt></li>
     * </ul>
     */
    public void fixSingleProblem(@NotNull EProblem problem) {
        MyLog.d(TAG, "=====> fixSingleProblem: " + problem.name());

        // if fix opens a fix-dialog - it will be scheduled as first in Dialogs.dialogQueue
        problemFixer.fix(problem);

        // this will trigger onDetach() - where Dialogs.showNextAppDialog() will:
        // 1. show the fix-dialog first (if such has been scheduled here in the preceding line)
        //
        // 2. call again this dialog (with unchanged set of problems yet - they will be checked
        //    again in showDialog() and once problems=null this dialog will either show its
        //    final "All OK" version or not if messageAllFixedId is null
        dismiss();
    }

    private void refreshProblems() {
        try {
            problems = checkProblemArrCall.call();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void butCancelOnClick() {
        isCancel = true;
    }


    // =============================================================================================
    @Override
    public void onAttach(@NotNull Context context) {
        MyLog.d(TAG, "=====> onAttach: " + main.getString(messageFixProblemsId));

        super.onAttach(context);

        // This is the first lifecycle hook called after the app was pushed to background, killed by
        // OS, and now is being restored from recent-apps. In such a case Android OS skips method
        // show() exposed for devs and goes straight to constructor => hence our logic preventing the
        // dialog from show if such is the need must be located in onAttach() or onCreate() - or
        // other lifecycle-hooks that come later if they are called by Android in such scenario.

        // 1. problems == null when this dialog has had to wait in Dialogs.dialogQueue. I such a
        // case before it shows it must check the problems again, since the problem list may have
        // changed or even no problems may be left unfixed.
        //
        // 2. This dialog also has to check problems when coming back to front after the user just
        // fixed one of problems under this dialog buttons (see constructor's javadoc here)
        //
        refreshProblems();

        if (noProblems() && messageAllFixedId == null)
            isDismiss = true;
        else
            isCancel = false;
    }

    private boolean noProblems() {
        return problems == null || DebugSettings.NO_PROBLEMS;
    }

    @Override
    public void onResume(){
        super.onResume();
        MyLog.d(TAG, "=====> onResume: " + main.getString(messageFixProblemsId));
    }

    @Override
    public void onDetach() {
        MyLog.d(TAG, "=====> onDetach: " + main.getString(messageFixProblemsId));
        MyLog.d(TAG, "=====> onDetach: isAppVisible()=" + appState.isAppVisible());

//        // this may halt Dialogs.showNextAppDialog() - when Info calls GoogleGpsDialog
//        if (!isCancel)
//            info.updateUiAllNoDialog(appState.checkAllRequirements());

        // this will trigger Dialogs.showNextAppDialog() - here fix-dialog will show
        super.onDetach();

        // By now the fix-dialog has just been shown in super.onDetach() and polled from
        // Dialogs.dialogQueue.
        // Therefore this line will schedule this DialogFrag_Problems as first in Dialogs.dialogQueue ->
        // making it show again right after the fix-dialog.
        // I will show with either new list of problems, or success message, or not show at all -
        // depending on DialogFrag_Problems implementation)
        if (!noProblems() && !isCancel)
            repeatDialogRunnable.run();
    }

    @Override
    public void onStart() {
        super.onStart();

        if (isDismiss)
            dismiss();
    }
}