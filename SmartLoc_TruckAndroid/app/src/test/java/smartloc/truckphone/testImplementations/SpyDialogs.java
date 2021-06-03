package smartloc.truckphone.testImplementations;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.NonNull;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.model.ReqsStorage;

public class SpyDialogs extends Dialogs {
    public SpyDialogs(@NonNull AppState appState, @NotNull ReqsStorage reqsStorage) {
        super(appState, reqsStorage);
    }

    @Override
    protected void showDialogById(@NotNull String dialogId) {
        // do nothing
    }
}
