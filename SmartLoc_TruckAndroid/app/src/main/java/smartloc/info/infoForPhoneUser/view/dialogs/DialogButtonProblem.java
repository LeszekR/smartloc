package smartloc.info.infoForPhoneUser.view.dialogs;

import android.content.Context;
import android.view.ContextThemeWrapper;

import org.jetbrains.annotations.NotNull;

import androidx.core.util.Consumer;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckPhone.R;

public class DialogButtonProblem extends androidx.appcompat.widget.AppCompatButton {

    private final Dialogs dialogs;
    private final ProblemFixer problemFixer;
    private final Consumer<ProblemArr> parentDialogCall;
    private final EProblem problem;


    public DialogButtonProblem(
            @NotNull Context context,
            @NotNull Dialogs dialogs,
            @NotNull ProblemFixer problemFixer,
            @NotNull Consumer<ProblemArr> parentDialogCall,
            @NotNull EProblem problem) {

        super(new ContextThemeWrapper(context, R.style.reminder_button_style), null, R.style.reminder_button_style);
        this.setBackgroundResource(R.drawable.reminder_button_drawable);

        this.dialogs = dialogs;
        this.problemFixer = problemFixer;
        this.parentDialogCall = parentDialogCall;
        this.problem = problem;

        this.setText(problem.problemListTxt);
        this.setOnClickListener(v -> fixOnClick());
    }

    /**
     * Fixes the problem and brings back the parent-dialog to front:
     * <ul>
     *     <li>first: will call {@link ProblemFixer#fix(EProblem)} to fix whatever the problem
     *     associated with <tt>this.problem,</tt></li>
     *     <li>then, after fixing the problem: will show back its parent-{@link a_DialogFrag_AskProblemMultiFix}
     *     where this <tt>DialogButtonProblem</tt> was tapped - either to present the user with th
     *     e remaining problems or with message that all the problems have been fixed and the
     *     user may now close parent  {@link a_DialogFrag_AskProblemMultiFix}</li>
     * </ul>
     */
    public void fixOnClick() {
        problemFixer.fix(problem);
        parentDialogCall.accept(null);
    }
}
