package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;

public class DialogFrag_AskRodo extends DialogFragBase {

    private final ReqsStorage reqsStorage;


    public DialogFrag_AskRodo() {
        this.reqsStorage = main.appGraph.reqsStorage();
    }

//    public DialogFrag_AskRodo(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs,
//            @NotNull ReqsStorage reqsStorage) {
//
//        super(main, appState, dialogs);
//        this.reqsStorage = reqsStorage;
//    }

    @Override
    public boolean dropWaitingBrothers() {
        return appState.isRodoAccepted();
    }

    @Override
    public String brothersId() {
        return brothersId_AskRodo();
    }

    /**
     * Static for Dialogs to create dialogId while scheduling the dialog in dialogQueue
     */
    @NotNull
    public static String brothersId_AskRodo() {
        return makeBrothersId(DialogFrag_AskRodo.class);
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // does not need any special setting
    }

    @NotNull
    @Override
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_info,
                getString(R.string.rodo_dialog_message))
                .buttonYes(DialogParams.addButton(
                        getString(R.string.rodo_accept_button_text),
                        makeAcceptClickListener()))
                .buttonNo(DialogParams.addButton(
                        getString(R.string.rodo_reject_button_text),
                        makeRejectClickListener()))
                .build();
    }

    @NotNull
    private View.OnClickListener makeAcceptClickListener() {
        return (v) -> {
            reqsStorage.setRodoAccepted(true);
        };
    }

    @NotNull
    private View.OnClickListener makeRejectClickListener() {
        return (v) -> {
            reqsStorage.setRodoAccepted(false);
            main.exitWithLocationSave();
        };
    }
}