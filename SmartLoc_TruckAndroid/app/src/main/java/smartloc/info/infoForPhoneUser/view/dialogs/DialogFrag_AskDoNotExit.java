package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_AskDoNotExit extends DialogFragBase {

//    public DialogFrag_AskDoNotExit(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs) {
//
//        super(main, appState, dialogs);
//    }

    @Override
    public boolean dropWaitingBrothers() {
        return true;
    }

    @Override
    public String brothersId() {
        return brothersId_AskDoNotExit();
    }

    /**
     * Static for Dialogs to create dialogId while scheduling the dialog in dialogQueue
     */
    @NotNull
    public static String brothersId_AskDoNotExit() {
        return makeBrothersId(DialogFrag_AskDoNotExit.class);
    }

    @NotNull
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_info,
                getString(R.string.dialog_really_quit))
                .buttonYes(addButton(
                        getString(R.string.dialog_button_dont_quit),
                        null))
                .buttonNo(addButton(
                        getString(R.string.dialog_button_quit_smartloc),
                        (a) -> main.exitWithLocationSave()))
                .build();
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // does not need any special setting
    }
}