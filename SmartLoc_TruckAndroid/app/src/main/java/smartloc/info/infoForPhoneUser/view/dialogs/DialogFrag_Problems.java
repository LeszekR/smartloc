package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;

import lombok.Setter;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.truckPhone.R;
import smartloc.utils.debugTools.DebugSettings;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

/**
 * Class creating dialog showing a list of multiple {@link EProblem}s as clickable views for the
 * user to tap each of them and fix the problem
 * <br><br>After each such fix the <tt>DialogFrag_Problems</tt> must return to front from
 * {@link Dialogs#dialogQueue} LIFO style for the user to fix next problem. This is achieved in
 * <tt>onDetach()</tt> by calling {@link DialogFrag_Problems#parentDialogCall} what schedules the
 * same dialog {@link Dialogs#dialogQueue} FIFO, resulting in the dialog being
 * called back immediately after the fix. At this point fresh list of {@link EProblem}s in the
 * scope of this <tt>DialogFrag_Problems</tt> is checked immediately before showing the dialog and
 * it is shown accordingly.
 * <br><br>Once all the problems are fixed {@link DialogFrag_Problems} implementation
 * with non-null {@link DialogFrag_Problems#messageAllFixedId} will show once (to tell the user that
 * whatever was blocked by the problems is now ready to use), while implementation with <tt>null
 * messageAllFixedId</tt> will never show again.
 *
 * @see Dialogs
 */
public class DialogFrag_Problems extends DialogFragBase {

    @NotNull protected final ProblemFixer problemFixer;

    @Setter private Runnable parentDialogCall;
    @Setter private Callable<ProblemArr> checkProblemArrCall;
    @Setter protected int messageFixProblemsId;
    @Setter protected Integer messageAllFixedId;
//    @Setter protected Integer messageAllFixedId = null;

    //    private final Runnable parentDialogCall;
//    @NotNull private final Callable<ProblemArr> checkProblemArrCall;
//    protected final int messageFixProblemsId;
//    @Nullable private final Integer messageAllFixedId;

    @Setter
    @Nullable
    protected ProblemArr problems = null;

    private boolean isCancel;

    /**
     * @param parentDialogCall    Method of {@link Dialogs} which shows this dialog. It is then passed
     *                            to <tt>onClickListeners</tt> of the dialog {@link ProblemFixButton}s
     *                            and they call it in their  {@link ProblemFixButton#fixOnClick()}.
     *                            This way after fixing a problem this dialog comes back for the user
     *                            to fix next problem (unless all problems have been fixed and
     *                            <tt>messageAllFixedId==null</tt>, when the dialog will not show again)
     *                            <br><br>
     * @param checkProblemArrCall Method of {@link AppState} that returns <tt>@Nullable ProblemArr</tt>
     *                            with {@link EProblem}s that this dialog is supposed to ask the user
     *                            to get fixed.
     *                            <br>By the time this dialog comes to front of {@link Dialogs#dialogQueue}
     *                            and its {@link DialogFragBase#showDialog()} is called it will call
     *                            <tt>checkProblemArrCall.call()</tt> and:
     *                            <ul>
     *
     *                            <li>if any of the problems persist - it wĄill show with message for
     *                              <tt>messageFixProblemsId</tt>.<br>
     *                              In such a case {@link Dialogs#showNextDialog()} will be called
     *                              in {@link DialogFragBase#onDestroy()}, </li>
     *
     *                            <li>if all the problems have been fixed - it will show with message
     *                              for <tt>messageAllFixedId</tt>, unless <tt>messageAllFixedId==null</tt>
     *                              when it will not show at all.<br>
     *                              In such a case {@link Dialogs#showNextDialog()} will be called immediately.
     *                            <p>
     *                            </ul?
     * @param messageAllFixedId   If <tt>null</tt> then once all problems are fixed the dialog will
     *                            NOT show.
     *                            <p>If not <tt>null</tt> then onc all problems are fixed the dialog
     *                            will show success message, which should tell the user that they
     *                            can proceed with whatever they wanted to do, when this dialog appeared
     *                            presenting them with problems to fix.
     */
    public DialogFrag_Problems() {
        super();
        this.problemFixer = main.appGraph.problemFixer();
        dialogs.getDialogsInjector().inject(this);
    }

//    public DialogFrag_Problems(@NotNull Main main,
//                               @NotNull AppState appState,
//                               @NotNull Dialogs dialogs,
//                               @NotNull ProblemFixer problemFixer,
//                               @NotNull Runnable parentDialogCall,
//                               @NotNull Callable<ProblemArr> checkProblemArrCall,
//                               int messageFixProblemsId,
//                               @Nullable Integer messageAllFixedId,
//                               @Nullable ProblemArr problems) {
//
//        super(main, appState, dialogs);
//        this.problemFixer = problemFixer;
//        this.parentDialogCall = parentDialogCall;
//        this.checkProblemArrCall = checkProblemArrCall;
//        this.messageFixProblemsId = messageFixProblemsId;
//        this.messageAllFixedId = messageAllFixedId;
//        this.problems = problems;
//    }

    @Override
    public boolean dropWaitingBrothers() {
        return problems == null;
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

    /**
     * Separate method for getting <tt>DialogParamsBuilder</tt> to make it possible for inheriting
     * classes to add buttons.
     *
     * @see DialogFrag_Problems_EnableTracking
     */
    @NotNull
    protected DialogParams.DialogParamsBuilder getDialogParamsBuilder() {
        return DialogParams.builder(
                R.layout.dialog_problem_multi_fix,
                getString(messageFixProblemsId))
                .buttonYes(addButton(
                        getString(R.string.dialog_button_cancel),
                        (v) -> butCancelOnClick()));
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {

        // here problems have just been refreshed in showDialog()
        if (problems == null || DebugSettings.NO_PROBLEMS) {

            // This must be taken care of in showDialog() here:
            // if problems==null and messageAllFixedId==null the dialog should NOT show at all
            assert messageAllFixedId != null;

            setMessage(view, getString(messageAllFixedId));
            view.findViewById(R.id.dialog_multi_fix_scrollview).getLayoutParams().height = 0;
            buttonYes.setText(getString(R.string.dialog_button_ok));
//            buttonYes.setOnClickListener(null);
            setMyOnClickListener(buttonYes, null);

        } else {
            setMessage(view, getString(messageFixProblemsId));

            ProblemArr problemsToShow = problems.prepForProblemList();
            LinearLayout problemList = view.findViewById(R.id.dialog_multi_fix_problem_list);

            for (EProblem problem : problemsToShow)
                problemList.addView(new ProblemFixButton(requireContext(), this, problem));
        }
    }

    @Override
    public void showDialog() {
        // 1. problems == null when this dialog has had to wait in Dialogs.dialogQueue. I such a
        // case before it shows it must check the problems again, since the problem list may have
        // changed or even no problems may be left unfixed.
        //
        // 2. This dialog also has to check problems when coming back to front after the user just
        // fixed one of problems under this dialog buttons (see constructor's javadoc here)
        //
        if (problems == null)
            refreshProblems();

        if (problems == null && messageAllFixedId == null)
            dialogs.showNextDialog();

        else {
            isCancel = false;
            super.showDialog();
//            super.show(
//                    appState.getCurrActivity().getSupportFragmentManager(),
//                    this.getClass().getSimpleName());
        }
    }

    public void fixSingleProblem(@NotNull EProblem problem) {
        // if fix opens a fix-dialog - it will be scheduled as first in Dialogs.dialogQueue
        problemFixer.fix(problem);

        // this will trigger onDetach() - where Dialogs.showNextDialog() will:
        // 1. show the fix-dialog first (if such has been scheduled in the previoius line here)
        //
        // 2. call again this dialog (with unchanged set of problems yet - they will be checked
        //    again in showDialog() and once problems=null this dialog will either show its
        //    final "All OK" version or not if messageAllFixedId is null
        dismiss();
    }

    @Override
    public void onDetach() {
        // this will trigger Dialogs.showNextDialog() - here fix-dialog will show
        super.onDetach();

        // By now the fix-dialog has just been shown in super.onDetach() and polled from
        // Dialogs.dialogQueue.
        // Therefore this line will schedule this DialogFrag_Problems as first in Dialogs.dialogQueue ->
        // making it show again right after the fix-dialog (with new list of problems, or success
        // message, or not show at all - depending on DialogFrag_Problems implementation)
        if (problems != null && !isCancel)
            parentDialogCall.run();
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
}