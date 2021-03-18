package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

public class DialogFrag_InfoAuthStatus extends DialogFrag {

    public DialogFrag_InfoAuthStatus(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {

        super(main, appState, dialogs);
    }

    @NotNull
    DialogParams makeDialogParams() {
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


    private void dlgInfoAuthStatus(boolean hasFireb, boolean hasPass) {
        //     if hasFireb & hasPass
        //         say "Smartloc has successfully connected to the server.";
        //     … show FirebaseView GREEN;
        //     … show PasswordView GREEN;
        //     button: Ok;
        //     else
        //         say "Wait. Smartloc is establishing connection with the server.";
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