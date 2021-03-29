package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;

import androidx.core.util.Consumer;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;
import smartloc.utils.debugTools.DebugSettings;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class a_DialogFrag_AskProblemMultiFix extends DialogFrag {

    @NotNull protected final ProblemFixer problemFixer;
    private final Consumer<ProblemArr> parentDialogCall;
    @NotNull private final Callable<ProblemArr> checkProblemArrCall;
    private final int messageFixProblemsId;
    private final int messageAllFixedId;
    @Nullable protected ProblemArr problems;

    /**
     * @param checkProblemArrCall should be {@link AppState}'s method that returns <tt>@Nullable ProblemArr</tt>
     *                            with {@link EProblem}s that this dialog is supposed to ask the user
     *                            to get fixed.
     *                            <br>By the time this dialog comes to front of {@link Dialogs#dialogQueue}
     *                            and its {@link DialogFrag#showDialog()} is called it will call
     *                            <tt>checkProblemArrCall.call()</tt> and:
     *                            <ul>
     *                              <li>will only show if any of the problems persist (and {@link Dialogs#showNextDialog()}
     *                              will be called in {@link DialogFrag#onDestroy()} ),</li>
     *                              <li>will not show if all the problems have been fixed - instead
     *                              it will call <tt>Dialogs.showNextDialog()</tt> immediately.</li>
     *                            </ul>
     */
    public a_DialogFrag_AskProblemMultiFix(@NotNull Main main,
                                           @NotNull AppState appState,
                                           @NotNull Dialogs dialogs,
                                           @NotNull ProblemFixer problemFixer,
                                           @NotNull Consumer<ProblemArr> parentDialogCall,
                                           @NotNull Callable<ProblemArr> checkProblemArrCall,
                                           int messageFixProblemsId,
                                           int messageAllFixedId,
                                           @Nullable ProblemArr problems) {

        super(main, appState, dialogs);
        this.problemFixer = problemFixer;
        this.parentDialogCall = parentDialogCall;
        this.checkProblemArrCall = checkProblemArrCall;
        this.messageFixProblemsId = messageFixProblemsId;
        this.messageAllFixedId = messageAllFixedId;
        this.problems = problems;
    }

    @NotNull
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_problem_multi_fix,
                getString(messageFixProblemsId))
                .buttonYes(addButton(
                        getString(R.string.button_cancel),
                        null))
                .build();
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // problems == null when this dialog has had to wait in Dialogs.dialogQueue.
        // I such a case before it shows it must check the problems again, since the problem list
        // may have changed or even no problems may be left unfixed.
        if (problems == null)
            refreshProblems();

        if (problems == null || DebugSettings.NO_PROBLEMS) {
            setMessage(view, getString(messageAllFixedId));
            view.findViewById(R.id.dialog_multi_fix_scrollview).getLayoutParams().height = 0;
            buttonYes.setText(getString(R.string.button_ok));
            setMyOnClickListener(buttonYes, null);

        } else {
            setMessage(view, getString(messageFixProblemsId));
            LinearLayout problemList = view.findViewById(R.id.dialog_multi_fix_problem_list);
            for (EProblem problem : problems)
                problemList.addView(new DialogButtonProblem(
                        requireContext(), dialogs, problemFixer,
                        parentDialogCall, problem));
        }
    }

    @Override
    public void showDialog() {
        super.show(
                appState.getCurrActivity().getSupportFragmentManager(),
                this.getClass().getSimpleName());
    }

    private void refreshProblems() {
        try {
            problems = checkProblemArrCall.call();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}