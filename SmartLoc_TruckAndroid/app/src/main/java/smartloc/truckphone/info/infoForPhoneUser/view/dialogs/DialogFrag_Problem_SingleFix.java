package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import lombok.Setter;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckphone.R;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_Problem_SingleFix extends DialogFragBase {

    @NotNull protected final ProblemFixer problemFixer;
    @Setter @NotNull protected EProblem problem;

    public DialogFrag_Problem_SingleFix(){
        super();
        problemFixer = main.appGraph.problemFixer();
        dialogs.inject(this);
    }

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
        boolean shouldShow = !isProblemFixed();

        if (!shouldShow)
            // The problem no longer persists - do not show the dialog
            // and instead immediately call next dialog from Dialogs.dialogQueue
            dialogs.showNextDialog();

        else
            // the problem persists - show the dialog, then
            // dialogs.showNextDialog() will be called in onDestroy()
            super.showDialog();
    }

    private boolean isProblemFixed() {
        return !appState.hasProblem(problem);
    }
}