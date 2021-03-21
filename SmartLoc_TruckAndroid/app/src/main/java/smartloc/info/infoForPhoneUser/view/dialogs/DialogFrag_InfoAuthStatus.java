package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Callable;

import androidx.annotation.Nullable;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_InfoAuthStatus extends DialogFrag_AskProblemMultiFix {

    @Nullable  private ProblemArr problems;

    public DialogFrag_InfoAuthStatus(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull ProblemFixer problemFixer,
            @org.jetbrains.annotations.Nullable ProblemArr problems,
            @NotNull Callable<ProblemArr> checkProblemArrCall) {

        super(main, appState, dialogs, problemFixer, problems, 0, checkProblemArrCall);
    }

    // TODO finish this -

    @Override
    @NotNull
    DialogParams makeDialogParams() {
            return DialogParams.builder(
                    R.layout.dialog_auth_status,
                    getString(R.string.dialog_auth_connected_succesfully))
                    .buttonYes(addButton(
                            getString(R.string.button_exit),
                            v -> main.exitNoLocationSave()))
                    .buttonCancel(addButton(
                            getString(R.string.button_ok),
                            null))
                    .build();
//            return DialogParams.builder(
//                    R.layout.dialog_auth_status,
//                    getString(R.string.dialog_info_auth_in_progres))
//                    .buttonYes(addButton(
//                            getString(R.string.button_exit),
//                            v -> main.exitNoLocationSave()))
//                    .build();
    }

    @Override
    protected void prepViewCustom(@NotNull View view) {
//        if (appState.hasFirebase())
//            //     … show FirebaseView: hasFireb ?  GREEN : RED;
//
//            if (appState.hasPassword())
        //     … show PasswordView: hasPass ?  GREEN : RED;


        //     if hasFireb & hasPass
        //         say "Smartloc has successfully connected to the server.";
        //     … show FirebaseView GREEN;
        //     … show PasswordView GREEN;
        //     button: Ok;
        //     else
        //         say "Wait.\n\nSmartloc is establishing connection with the server.";
        //     … show FirebaseView: hasFireb ?  GREEN : RED;
        //     … show PasswordView: hasPass ?  GREEN : RED;
        //     … show "waiting" gif with moving circle etc;
        //     button: Exit app;
        // BUT_Ok_dlgInfoAuthStatus () {
        //     THIS.dismissDialog;
        // BUT_Exit_app_dlgInfoAuthStatus () {
        //     MAIN.exitNoAsk;
        //     THIS.dismissDialog;
    }
}