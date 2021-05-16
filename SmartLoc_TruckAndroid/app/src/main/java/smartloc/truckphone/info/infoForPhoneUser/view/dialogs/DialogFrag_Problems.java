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
import smartloc.truckphone.globals.components.problemList.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.utils.debugTools.DebugSettings;
import smartloc.truckphone.utils.debugTools.MyLog;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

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
 * whatever was blocked by the problems is now ready to use)
 * <br>Implementation with <tt>null
 * messageAllFixedId</tt> will never show again.
 * <br><br>
 *
 * @see Dialogs
 */
public class DialogFrag_Problems extends DialogFragBase {

    @NotNull protected final ProblemFixer problemFixer;

    /**
     * Method of {@link Dialogs} which shows this dialog. It is then passed to
     * <tt>onClickListeners</tt> of the dialog {@link ProblemFixButton}s and they call it in their
     * {@link ProblemFixButton#fixOnClick()}. This way after fixing a problem this dialog comes back
     * for the user to fix next problem (unless all problems have been fixed and
     * <tt>messageAllFixedId==null</tt>, when the dialog will not show again)
     */
    @Setter private Runnable parentDialogCall;

    /**
     * Method of {@link AppState} that returns <tt>@Nullable ProblemArr</tt> with {@link EProblem}s
     * that this dialog is supposed to ask the user to get fixed. <br>By the time this dialog comes
     * to front of {@link Dialogs#dialogQueue} and its {@link DialogFragBase#showDialog()} is called
     * it will call <tt>checkProblemArrCall.call()</tt> and:
     * <ul>
     * <li>if any of the problems persist - it wĄill show with message for <tt>messageFixProblemsId</tt>.
     *   <br> In such a case {@link Dialogs#showNextDialog()} will be called in {@link DialogFragBase#onDestroy()},
     *   </li>
     * <li>if all the problems have been fixed - it will show with message for <tt>messageAllFixedId</tt>,
     *   unless <tt>messageAllFixedId==null</tt> when it will not show at all.<br> In such a case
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
        MyLog.d(TAG, "===> CONSTRUCTOR()");
        dialogs.inject(this);
        final String msg = main.getString(messageFixProblemsId);
//        MyLog.d(TAG, "===> CONSTRUCTOR() " + msg.substring(0, Math.min(msg.length() - 1, 80)));
    }

    @Override
    public boolean dropWaitingBrothers() {
        MyLog.d(TAG, "===> dropWaitingBrothers()");
        return noProblems();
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

        MyLog.d(TAG, "==> DIALOG_FRAG_PROBLEMS.prepViewCustom() => isDismiss=" + isDismiss);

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

//    @Override
//    public void showDialog() {
////        MyLog.d(TAG, "==> DIALOG_FRAG_PROBLEMS: showDialog()");
////        // 1. problems == null when this dialog has had to wait in Dialogs.dialogQueue. I such a
////        // case before it shows it must check the problems again, since the problem list may have
////        // changed or even no problems may be left unfixed.
////        //
////        // 2. This dialog also has to check problems when coming back to front after the user just
////        // fixed one of problems under this dialog buttons (see constructor's javadoc here)
////        //
//////        if (problems == null)
////        refreshProblems();
////
////        if (problems == null && messageAllFixedId == null)
////            dialogs.showNextDialog();
////
////        else {
////            isCancel = false;
//            super.showDialog();
////        }
//    }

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
        MyLog.d(TAG, "==> onAttach()");
        super.onAttach(context);

        // This is the first lifecycle hook called after the app was pushed to background, killed by OS,
        // and now is being restored from recent-apps. In such a case Android OS skips method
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
//        MyLog.d(TAG, "\t==> noProblems() => problems.size()=" + problems.size());
        MyLog.d(TAG, "\t==> noProblems() => DebugSettings.NO_PROBLEMS=" + DebugSettings.NO_PROBLEMS);
//        MyLog.d(TAG, "\t==> noProblems()=" + (problems == null || DebugSettings.NO_PROBLEMS));
        return problems == null || DebugSettings.NO_PROBLEMS;
    }

    @Override
    public void onDetach() {
        MyLog.d(TAG, "5 ==> DialogFrag_Problems.onDetach()");

        // this will trigger Dialogs.showNextDialog() - here fix-dialog will show
        super.onDetach();

        // By now the fix-dialog has just been shown in super.onDetach() and polled from
        // Dialogs.dialogQueue.
        // Therefore this line will schedule this DialogFrag_Problems as first in Dialogs.dialogQueue ->
        // making it show again right after the fix-dialog.
        // I will with show either new list of problems, or success message, or not show at all -
        // depending on DialogFrag_Problems implementation)
        if (!noProblems() && !isCancel)
            parentDialogCall.run();
    }

//    @Override
//    public void onCreate(Bundle savedInstanceState) {
//        MyLog.d(TAG, "3 ==> DialogFrag_Problems.onCreate()");
//        super.onCreate(savedInstanceState);
//    }
//
//    @NotNull
//    @Override
//    public Dialog onCreateDialog(Bundle savedInstanceState) {
//        MyLog.d(TAG, "==> onCreateDialog()");
//        return super.onCreateDialog(savedInstanceState);
//    }
//
//    @Override
//    public View onCreateView(@NotNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
//        MyLog.d(TAG, "==> onCreateView()");
//        return super.onCreateView(inflater, container, savedInstanceState);
//    }
//
//    @Override
//    public void onActivityCreated(Bundle savedInstanceState) {
//        MyLog.d(TAG, "==> onActivityCreated()");
//        super.onActivityCreated(savedInstanceState);
//    }
//
//    @Override
//    public void onViewCreated(View view, Bundle savedInstanceState){
//        MyLog.d(TAG, "==> onViewCreated()");  // never called
//        super.onViewCreated(view, savedInstanceState);
//    }
//
//    @Override
//    public void onViewStateRestored(Bundle savedInstanceState) {
//        final int n = problems == null ? 0 : problems.size();
//        MyLog.d(TAG, "==> onViewStateRestored(), problems size: " + n + ", messageAllFixedId: " + messageAllFixedId);
//
//        super.onViewStateRestored(savedInstanceState);
//    }

    @Override
    public void onStart() {
        MyLog.d(TAG, "4 ==> onStart()");
        final int n = noProblems() ? 0 : problems.size();
        MyLog.d(TAG, "4 ==> onStart() => problems size: " + n  + ", messageAllFixedId: " + messageAllFixedId);

        super.onStart();

        if (isDismiss) {
            MyLog.d(TAG, "4 ==> onStart() => DISMISS()");
            dismiss();
        }
    }

//    @Override
//    public void onResume() {
//        MyLog.d(TAG, "==> onResume()");
//        super.onResume();
//    }
//
//    // ...........................................................
//    @Override
//    public void onPause() {
//        MyLog.d(TAG, "==> onPause()");
//        super.onPause();
//    }
//
//    @Override
//    public void onStop() {
//        MyLog.d(TAG, "==> onStop()");
//        super.onStop();
//    }
//
//    @Override
//    public void onSaveInstanceState(@NonNull android.os.Bundle outState) {
//        MyLog.d(TAG, "==> onSaveInstanceState()");
//        super.onSaveInstanceState(outState);
//    }
//
//    @Override
//    public void onDestroyView() {
//        MyLog.d(TAG, "==> onDestroyView()");
//        super.onDestroyView();
//    }
//
//    @Override
//    public void onDestroy() {
//        MyLog.d(TAG, "==> onDestroy()");
//        super.onDestroy();
//    }
}