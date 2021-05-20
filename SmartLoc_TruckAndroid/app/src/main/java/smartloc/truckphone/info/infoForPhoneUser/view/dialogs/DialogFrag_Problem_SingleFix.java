package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.content.Context;
import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckphone.utils.debugTools.DebugSettings;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_Problem_SingleFix extends DialogFragBase {

    @NotNull protected final ProblemFixer problemFixer;
    @Setter
    @NotNull
    protected EProblem problem;
    private boolean isCancel;

    public DialogFrag_Problem_SingleFix() {
        super();
        problemFixer = main.appGraph.problemFixer();
        dialogs.inject(this);
    }

    @Override
    public boolean dropWaitingBrothers() {
        return isProblemFixed() || isCancel;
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
                Objects.requireNonNull(stringRes(problem.dialogTxt)))
                .buttonYes(addButton(
                        getString(R.string.dialog_button_fix_problem),
                        v -> problemFixer.fix(problem)))
                .buttonCancel(addButton(
                        getString(R.string.dialog_button_cancel),
                        (v) -> butCancelOnClick()))
                .build();
    }

//    @Override
//    public void showDialog() {
////        boolean shouldShow = !isProblemFixed();
////
////        if (!shouldShow && !DebugSettings.DEBUG_SESSION)
////            // The problem no longer persists - do not show the dialog
////            // and instead immediately call next dialog from Dialogs.dialogQueue
////            dialogs.showNextDialog();
////
////        else
//            // the problem persists - show the dialog, then
//            // dialogs.showNextDialog() will be called in onDestroy()
//            super.showDialog();
//    }

    @Override
    public void onAttach(@NotNull Context context) {
        super.onAttach(context);
        isCancel = false;
    }


//    @Override
//    public void onAttach(@NotNull Context context) {
//        super.onAttach(context);
//
//        boolean shouldShow = !isProblemFixed();
//
//        if (!shouldShow && !DebugSettings.DEBUG_SESSION)
//            // The problem no longer persists - do not show the dialog
//            // and instead immediately call next dialog from Dialogs.dialogQueue
//            // this will call onDetach() where Dialogs.showNextDialog() is called
//            dismiss();
//    }

    @Override
    public void onStart() {
        super.onStart();

        boolean shouldShow = !isProblemFixed();

        if (!shouldShow && !DebugSettings.DEBUG_SESSION)
            // The problem no longer persists - do not show the dialog
            // and instead immediately call next dialog from Dialogs.dialogQueue
            // this will call onDetach() where Dialogs.showNextDialog() is called
            dismiss();
    }

    private boolean isProblemFixed() {
        return !appState.hasProblem(problem) || DebugSettings.NO_PROBLEMS;
    }

    private void butCancelOnClick() {
        isCancel = true;
    }
}