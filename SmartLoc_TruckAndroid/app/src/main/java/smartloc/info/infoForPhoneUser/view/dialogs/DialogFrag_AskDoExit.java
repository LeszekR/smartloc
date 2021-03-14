package smartloc.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButtonParams;

public class DialogFrag_AskDoExit extends DialogFrag {

    private final Main main;

    public DialogFrag_AskDoExit(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {

        super(main, appState, dialogs);
        this.main = main;
    }

    @NotNull
    DialogParams makeDialogParams() {
        return DialogParams.builder(
                stringRes(R.string.dialog_really_quit))
                .buttonYes(addButtonParams(
                        stringRes(R.string.button_quit_smartloc),
                        (dialog, which) -> main.exitWithLocationSave()))
                .buttonCancel(addButtonParams(
                        stringRes(R.string.button_back),
                        null))
                .build();
    }
}