package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

class DialogFrag_ProblemMultiFix extends DialogFrag {

    @NotNull protected final ProblemFixer problemFixer;

    @Nullable protected ProblemArr problems;

    private final int messageId;
    @NotNull private final Callable<ProblemArr> checkProblemArrCall;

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
    public DialogFrag_ProblemMultiFix(@NotNull Main main,
                                      @NotNull AppState appState,
                                      @NotNull Dialogs dialogs,
                                      @NotNull ProblemFixer problemFixer,
                                      @Nullable ProblemArr problems,
                                      int messageId,
                                      @NotNull Callable<ProblemArr> checkProblemArrCall) {

        super(main, appState, dialogs);
        this.problemFixer = problemFixer;
        this.problems = problems;
        this.messageId = messageId;
        this.checkProblemArrCall = checkProblemArrCall;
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
        // problems == null when this dialog has had to wait in Dialogs.dialogQueue.
        // I such a case before it shows it must check the problems again, since the problem list
        // may have changed or even no problems may be left unfixed.
        if (problems == null) {
            try {
                problems = checkProblemArrCall.call();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // If no problems are found now - do not show the dialog and call next dialog from
        // Dialogs.dialogQueue instead
        if (problems == null)
            dialogs.showNextDialog();

            // Some problems persist - show the dialog.
            // dialogs.showNextDialog() will be called in onDestroy()
        else
            super.show(
                    appState.getCurrActivity().getSupportFragmentManager(),
                    this.getClass().getSimpleName());
    }
}