package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.NonNull;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.VisibilityChecker;
import smartloc.truckphone.main.model.ReqsStorage;

public class InstrTestDialogs extends Dialogs {

    public InstrTestDialogs(
            @NonNull AppState appState,
            @NotNull ReqsStorage reqsStorage,
            @NotNull VisibilityChecker visibilityChecker) {
        super(appState, reqsStorage, visibilityChecker);
    }

//    public DialogQueue getDialogQueue() {
//        return dialogQueue;
//    }

    public int countBrothers(@NotNull String brothersId) {
        int n = 0;
        for (String brotherId : dialogQueue)
            if (brotherId.equals(brothersId))
                n++;
        return n;
    }
}
