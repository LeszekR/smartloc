package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.truckphone.R;
import smartloc.truckphone.globals.utils.ExitDoor;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_AskDoNotExit extends DialogFragBase {

    private final ExitDoor exitDoor;

    public DialogFrag_AskDoNotExit() {
        super();
        exitDoor = main.appGraph.exitDoor();
    }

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
                        getString(R.string.dialog_button_quit_smartloc),
                        (a) -> exitDoor.exitWithLocationSave()))
                .buttonNo(addButton(
                        getString(R.string.dialog_button_dont_quit),
                        null))
                .build();
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // does not need any special setting
    }
}