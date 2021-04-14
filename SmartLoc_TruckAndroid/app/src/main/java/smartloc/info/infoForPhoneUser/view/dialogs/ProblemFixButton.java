package smartloc.info.infoForPhoneUser.view.dialogs;

import android.content.Context;
import android.view.ContextThemeWrapper;

import org.jetbrains.annotations.NotNull;

import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckPhone.R;

public class ProblemFixButton extends androidx.appcompat.widget.AppCompatButton {

//    private final ProblemFixer problemFixer;
    private final DialogFrag_Problems parentDialog;
//    private final Runnable parentDialogCall;
    private final EProblem problem;


    public ProblemFixButton(
            @NotNull Context context,
//            @NotNull ProblemFixer problemFixer,
            @NotNull DialogFrag_Problems parentDialog,
//            @NotNull Runnable parentDialogCall,
            @NotNull EProblem problem) {

        super(new ContextThemeWrapper(context, R.style.reminder_button_style), null, R.style.reminder_button_style);
        this.setBackgroundResource(R.drawable.button_problem_background);

//        this.problemFixer = problemFixer;
        this.parentDialog = parentDialog;
//        this.parentDialogCall = parentDialogCall;
        this.problem = problem;

        this.setText(problem.problemListTxt);
        this.setOnClickListener(v -> fixOnClick());
    }

    /**
     * Fixes the problem and brings back the parent-dialog to front:
     * <ul>
     *     <li>first: will call {@link ProblemFixer#fix(EProblem)} to fix whatever the problem
     *     associated with <tt>this.problem,</tt></li>
     *     <li>then, after fixing the problem: will show back its parent-{@link DialogFrag_Problems}
     *     where this <tt>ProblemFixButton</tt> was tapped - either to present the user with th
     *     e remaining problems or with message that all the problems have been fixed and the
     *     user may now close parent  {@link DialogFrag_Problems}</li>
     * </ul>
     */
    public void fixOnClick() {
        parentDialog.fixSingleProblem(problem);
//        problemFixer.fix(problem); // if its a dialog - it should be scheduled as first in Dialogs.dialogQueue
//        parentDialog.dismiss();    // this will trigger the parent.onDetach() -> Dialogs.showNextDialog() - fix-dialog will show
//        parentDialogCall.run();    // this will schedule parent as first in Dialogs.dialogQueue -> it will show right after fix-dialog
    }
}
