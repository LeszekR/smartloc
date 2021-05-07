package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import lombok.Setter;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_Problem_SingleFix extends DialogFragBase {

    @NotNull protected final ProblemFixer problemFixer;
    @Setter @NotNull protected EProblem problem;
//    private final boolean checkBeforeShow;

    /**
     * @param checkBeforeShow options:
     *                        <ul>
     *                            <li><tt>true</tt> - this dialog will have to wait in {@link Dialogs#dialogQueue} for showing.
     *                            By the time its <tt>showDialog()</tt> is called the <tt>problem</tt> passed here may have
     *                            been solved, hence we need to tell the object to check it first. If the <tt>problem</tt>
     *                            is fixed then <tt>show()</tt> will NOT show this dialog but will call {@link Dialogs#showNextDialog()}
     *                            immediately.</li>
     *
     *                            <li><tt>false</tt> - this dialog is showing immediately on call from some other object. In
     *                            this case we do NOT check again that the problem exists - we show the dialog right away for the
     *                            user to fix the problem.</li>
     *                        </ul>
     */
    public DialogFrag_Problem_SingleFix(){
        super();
        problemFixer = main.appGraph.problemFixer();
        dialogs.getDialogsInjector().inject(this);
    }

//    public DialogFrag_Problem_SingleFix(@NotNull Main main,
//                                        @NotNull AppState appState,
//                                        @NotNull Dialogs dialogs,
//                                        @NotNull ProblemFixer problemFixer,
//                                        @NotNull EProblem problem,
//                                        boolean checkBeforeShow) {
//
//        super(main, appState, dialogs);
//        this.problemFixer = problemFixer;
//        this.problem = problem;
//        this.checkBeforeShow = checkBeforeShow;
//    }

    @Override
    public boolean dropWaitingBrothers() {
        return isProblemFixed();
    }

    @Override
    public String brothersId() {
        return brothersId_SingleFix(problem);
    }

    @NotNull
    public static String brothersId_SingleFix(@NotNull EProblem problem) {
        return makeBrothersId(DialogFrag_Problem_SingleFix.class, problem);
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // does not need any special setting - basic view creation in DialogFragBase with
        // DialogParams provided here in makeDialogParams() suffices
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
                        getString(R.string.dialog_button_cancel),
                        null))
                .build();
    }

    @Override
    public void showDialog() {

        // checkBeforeShow=true when this dialog has had to wait in Dialogs.dialogQueue.
        // I such a case before it shows it must check the problems again, since the problem list
        // may have changed or even no problems may be left unfixed.
        boolean shouldShow = true;

//        if (checkBeforeShow)
            shouldShow = !isProblemFixed();

        if (!shouldShow)
            // The problem no longer persists - do not show the dialog
            // and instead immediately call next dialog from Dialogs.dialogQueue
            dialogs.showNextDialog();

        else
            // the problem persists - show the dialog, then
            // dialogs.showNextDialog() will be called in onDestroy()
            super.showDialog();
//            super.show(
//                    appState.getCurrActivity().getSupportFragmentManager(),
//                    this.getClass().getSimpleName());
    }

    private boolean isProblemFixed() {
        return !appState.hasProblem(problem);
    }
}