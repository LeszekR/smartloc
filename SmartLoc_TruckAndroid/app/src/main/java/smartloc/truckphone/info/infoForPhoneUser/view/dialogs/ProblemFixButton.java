package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.content.Context;
import android.view.ContextThemeWrapper;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.R;

public class ProblemFixButton extends androidx.appcompat.widget.AppCompatButton {

    private final DialogFrag_Problems parentDialog;
    private final EProblem problem;


    public ProblemFixButton(
            @NotNull Context context,
            @NotNull DialogFrag_Problems parentDialog,
            @NotNull EProblem problem) {

        super(new ContextThemeWrapper(context, R.style.reminder_button_style), null, R.style.reminder_button_style);
        this.setBackgroundResource(R.drawable.button_problem_background);

        this.parentDialog = parentDialog;
        this.problem = problem;

        this.setText(Objects.requireNonNull(problem.problemListTxt));
        this.setOnClickListener(v -> fixOnClick());
    }

    /**
     * Fixes the problem and brings back the parent-dialog to front:
     * @see DialogFrag_Problems#fixSingleProblem(EProblem) 
     */
    public void fixOnClick() {
        parentDialog.fixSingleProblem(problem);
    }
}
