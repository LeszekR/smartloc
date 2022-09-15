package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.truckphone.R;
import smartloc.truckphone.globals.utils.ExitDoor;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public final class DialogFrag_AskDoExit extends DialogFragBase {

    private final ExitDoor exitDoor;

    public DialogFrag_AskDoExit() {
        super();
        exitDoor = main.appGraph.exitDoor();
    }

    @Override
    @NotNull
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_info,
                getString(R.string.dialog_quit))
                .buttonYes(addButton(
                        getString(R.string.dialog_button_quit_smartloc),
                        (a) -> exitDoor.exitWithLocationSave()))
                .buttonNo(addButton(
                        getString(R.string.dialog_button_dont_quit),
                        null))
                .build();
    }

    @Override
    public boolean dropWaitingBrothers() {
        return true;
    }

    @Override
    public String brothersId() {
        return brothersId_AskDoExit();
    }

    /**
     * Static for Dialogs to create dialogId while scheduling the dialog in dialogQueue.
     */
    @NotNull
    public static String brothersId_AskDoExit() {
        return makeBrothersId(DialogFrag_AskDoExit.class);
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // does not need any special setting
    }
}