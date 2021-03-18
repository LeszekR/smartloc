package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButtonParams;

public final class DialogFrag_AskDoExit extends DialogFrag {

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
                stringRes(R.string.dialog_really_quit))
                .buttonYes(addButtonParams(
                        stringRes(R.string.button_quit_smartloc),
                        (a) -> main.exitWithLocationSave()))
                .buttonCancel(addButtonParams(
                        stringRes(R.string.button_back),
                        null))
                .build();
    }

    @Override
    protected void prepViewCustom(@NotNull View view) {
        // does not need any special setting
    }
}