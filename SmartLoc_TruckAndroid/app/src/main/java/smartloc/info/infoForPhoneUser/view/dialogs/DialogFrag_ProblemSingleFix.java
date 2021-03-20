package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Callable;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

public class DialogFrag_ProblemSingleFix extends DialogFrag {

    @NotNull protected final ProblemFixer problemFixer;

    @NotNull protected EProblem problem;

    // shouldShow = true when this dialog has had to wait in Dialogs.dialogQueue.
    private final boolean checkBeforeShow;

    @NotNull private final String message;
    @NotNull private final Callable<Boolean> isProblemFixedCall;

    /**
     * @param checkBeforeShow
     * <ul>
     *     <li><tt>true</tt> - this dialog will have to wait in {@link Dialogs#dialogQueue} for showing.
     *     By the timie its <tt>showDialog()</tt> is called the <tt>problem</tt> passed here may have
     *     been solved, hence we need to tell the object to check it first. If the <tt>problem</tt>
     *     is fixed then <tt>show()</tt> will NOT show this dialog but will call {@link Dialogs#showNextDialog()}
     *     immediately.</li>
     *     <li><tt>false</tt> - this dialog is showing immediately on call from some other object. In
     *     this case we do NOT check again that the problem exists - we show the dialog right away for the
     *     user to fix it.</li>
     * </ul>
     */
    public DialogFrag_ProblemSingleFix(@NotNull Main main,
                                       @NotNull AppState appState,
                                       @NotNull Dialogs dialogs,
                                       @NotNull ProblemFixer problemFixer,
                                       @NotNull EProblem problem,
                                       @NotNull Callable<Boolean> isProblemFixedCall,
                                       boolean checkBeforeShow) {

        super(main, appState, dialogs);
        this.problemFixer = problemFixer;
        this.problem = problem;
        this.message = problem.dialogTxt;
        this.isProblemFixedCall = isProblemFixedCall;
        this.checkBeforeShow = checkBeforeShow;
    }

    @Override
    protected void prepViewCustom(@NotNull View view) {
        // does not need any special setting
        // this view is provided by ProblemList
    }

    @NotNull
    DialogParams makeDialogParams() {
        // TODO finish this, use ProblemList or else
        String txt = getString(R.string.dialog_problems_files);
//        return DialogParams.builder(
//                getString(R.string.dialog_problems_files))
//                .buttonYes(addButton(
//                        getString(R.string....),
//                        ...)
//                .build();


        // // Fix () {
        //     // (… each PROBLEM_LIST_FRAG has Fix button);
        //     THIS.dismissDialog;
        // BUT_Cancel_askFixProblems () {
        //     THIS.dismissDialog;

        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
    }

    @Override
    public void showDialog() {

        // checkBeforeShow = true when this dialog has had to wait in Dialogs.dialogQueue.
        // I such a case before it shows it must check the problems again, since the problem list
        // may have changed or even no problems may be left unfixed.
        boolean shouldShow = true;

        if (checkBeforeShow) {
            try {
                shouldShow = !isProblemFixedCall.call();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // If the problem no longer persist - do not show the dialog and call next dialog from
        // Dialogs.dialogQueue instead
        if (!shouldShow)
            dialogs.showNextDialog();

        // the problem persists - show the dialog
        // dialogs.showNextDialog() will be called in onDestroy()
        else
            super.show(
                    appState.getCurrActivity().getSupportFragmentManager(),
                    this.getClass().getSimpleName());
    }
}