package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Callable;

import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_Problem_SingleFix extends DialogFragBase {

    @NotNull protected final ProblemFixer problemFixer;

    @NotNull protected EProblem problem;

    // shouldShow = true when this dialog has had to wait in Dialogs.dialogQueue.
    private final boolean checkBeforeShow;

    @NotNull private final String message;
    @NotNull private final Callable<Boolean> isProblemFixedCall;

    /**
     * @param isProblemFixedCall the method passed here MUST return <tt>TRUE</tt> if the problem has been FIXED - never otherwise
     *                           (or by the time the dialog comes to front of {@link Dialogs#dialogQueue} it will not show
     *                           while the problem persists, and show when it is fixed - which is opposite to desired behaviour).
     *                           <br>By the time this dialog comes to front of {@link Dialogs#dialogQueue}
     *                           and its {@link DialogFragBase#showDialog()} is called it will call
     *                           <tt>isProblemFixedCall.call()</tt> and:
     *                               <ul>
     *                                  <li>Will only show if the problem persists. <br>In this case
     *                                  {@link Dialogs#showNextDialog()} will be called in
     *                                  {@link DialogFragBase#onDestroy()} ),</li>
     *
     *                                  <li>Will not show if the problem has been fixed.
     *                                  <br>In this case it will call <tt>Dialogs.showNextDialog()</tt>
     *                                  immediately.</li>
     *                                </ul>
     *                           <br>
     * @param checkBeforeShow    options:
     *                           <ul>
     *                               <li><tt>true</tt> - this dialog will have to wait in {@link Dialogs#dialogQueue} for showing.
     *                               By the time its <tt>showDialog()</tt> is called the <tt>problem</tt> passed here may have
     *                               been solved, hence we need to tell the object to check it first. If the <tt>problem</tt>
     *                               is fixed then <tt>show()</tt> will NOT show this dialog but will call {@link Dialogs#showNextDialog()}
     *                               immediately.</li>
     *
     *                               <li><tt>false</tt> - this dialog is showing immediately on call from some other object. In
     *                               this case we do NOT check again that the problem exists - we show the dialog right away for the
     *                               user to fix the problem.</li>
     *                           </ul>
     */
    public DialogFrag_Problem_SingleFix(@NotNull Main main,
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
    public boolean dismissWaitingBrothers() {
        return isProblemFixed();
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // does not need any special setting
        // this view is provided by ProblemList
    }

    @NotNull
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_info,
                problem.dialogTxt)
                .buttonYes(addButton(
                        getString(R.string.dialog_button_fix_problem),
                        v -> problemFixer.fix(problem)))
                .buttonCancel(addButton(
                        getString(R.string.button_cancel),
                        null))
                .build();
    }

    private void fixProblem(@NotNull EProblem problem) {
        problemFixer.fix(problem);
    }

    @Override
    public void showDialog() {

        // checkBeforeShow = true when this dialog has had to wait in Dialogs.dialogQueue.
        // I such a case before it shows it must check the problems again, since the problem list
        // may have changed or even no problems may be left unfixed.
        boolean shouldShow = true;

        if (checkBeforeShow)
            shouldShow = isProblemFixed();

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

    private boolean isProblemFixed() {
        try {
            return !isProblemFixedCall.call();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}