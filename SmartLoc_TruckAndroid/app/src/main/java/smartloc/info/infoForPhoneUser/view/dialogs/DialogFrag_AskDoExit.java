package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public final class DialogFrag_AskDoExit extends DialogFragBase {

    private final Main main;

    public DialogFrag_AskDoExit(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {

        super(main, appState, dialogs);
        this.main = main;
    }

    @Override
    @NotNull
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_info,
                getString(R.string.dialog_quit))
                .buttonYes(addButton(
                        getString(R.string.button_dont_quit),
                        null))
                .buttonNo(addButton(
                        getString(R.string.button_quit_smartloc),
                        (a) -> main.exitWithLocationSave()))
                .build();
    }

    @Override
    public boolean dismissWaitingBrothers() {
        return true;
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // does not need any special setting
    }
}