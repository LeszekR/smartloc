package smartloc.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButtonParams;

public class DialogFrag_Info extends DialogFrag {

    private final String message;

    public DialogFrag_Info(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull String message) {

        super(main, appState, dialogs);
        this.message = message;
    }

    @NotNull
    DialogParams makeDialogParams() {
        return DialogParams.builder(message)
                .buttonYes(addButtonParams("Ok", null))
                .build();
    }
}