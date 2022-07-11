package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.NonNull;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.model.ReqsStorage;

public class UnitTestDialogs extends Dialogs {
    public UnitTestDialogs(
            @NonNull AppState appState,
            @NotNull ReqsStorage reqsStorage) {
        super(appState, reqsStorage);
    }

    @Override
    protected void showDialogById(@NotNull String dialogId) {
        // do nothing
    }
}
