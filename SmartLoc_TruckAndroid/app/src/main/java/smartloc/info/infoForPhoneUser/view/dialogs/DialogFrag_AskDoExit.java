package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.truckPhone.R;
import smartloc.utils.debugTools.MyLog;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public final class DialogFrag_AskDoExit extends DialogFragBase {


    public DialogFrag_AskDoExit(){
        super();
        MyLog.d(TAG, "DialogFrag_AskDoExit - NO ARGS CONSTRUCTOR");
    }

//    public DialogFrag_AskDoExit(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs) {
//
//        super(main, appState, dialogs);
//    }

    @Override
    @NotNull
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_info,
                getString(R.string.dialog_quit))
                .buttonYes(addButton(
                        getString(R.string.dialog_button_dont_quit),
                        null))
                .buttonNo(addButton(
                        getString(R.string.dialog_button_quit_smartloc),
                        (a) -> main.exitWithLocationSave()))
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