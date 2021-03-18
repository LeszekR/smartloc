package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

public class DialogFrag_GetGoogle extends DialogFrag {

    public DialogFrag_GetGoogle(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {

        super(main, appState, dialogs);
    }

    @NotNull
    DialogParams makeDialogParams() {
        //     say : problem.dialogTxt;
        //     switch problem
        //     case: GOOGLE_MISSING
        //         … set positive button text: "Install";
        //     case: GOOGLE_OFF
        //         … set positive button text: "Turn it on";
        // BUT_Install_|_Turn_it_on () {
        //     problem.fix;
        //     THIS.dismissDialog;
        // BUT_Exit_app_dlgAskGetGoogle () {
        //     MAIN.exitNoAsk;
        //     THIS.dismissDialog;

//        return DialogParams.builder(
//                stringRes(R.string....))
//                .buttonYes(addButtonParams(
//                        stringRes(R.string....),
//                        ...)
//                .build();
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
    }

    @Override
    protected void prepViewCustom(@NotNull View view) {
        // does not need any special setting
    }


    private void dlgAskGetGoogle(EProblem problem) {
        //     say : problem.dialogTxts;
        //     switch problem
        //     case: GOOGLE_MISSING
        //         … set positive button text: "Install";
        //     case: GOOGLE_OFF
        //         … set positive button text: "Turn it on";
        // BUT_Install_|_Turn_it_on () {
        //     problem.fix;
        //     THIS.dismissDialog;
        // BUT_Exit_app_dlgAskGetGoogle () {
        //     MAIN.exitNoAsk;
        //     THIS.dismissDialog;
    }

}