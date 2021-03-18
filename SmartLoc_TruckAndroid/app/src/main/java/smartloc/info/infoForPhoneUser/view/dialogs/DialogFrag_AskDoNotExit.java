package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

public class DialogFrag_AskDoNotExit extends DialogFrag {

    public DialogFrag_AskDoNotExit(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {

        super(main, appState, dialogs);
    }

    @NotNull
    protected DialogParams makeDialogParams() {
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
    private void dlgAskDoNotExit() {
        //     … say: "You have order under way, you are obliged to keep SmartLoc runing. Do you oconfirm exit?";
        // BUT_Exit_dlgAskDoNotExit () {
        //     MAIN.exitNoAsk;
        //     THIS.dismissDialog;
        // BUT_Cancel_dlgAskDoNotExit () {
        //     THIS.dismissDialog;
    }
}