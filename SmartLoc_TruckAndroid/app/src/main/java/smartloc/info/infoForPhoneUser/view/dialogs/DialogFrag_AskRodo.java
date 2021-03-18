package smartloc.info.infoForPhoneUser.view.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import org.jetbrains.annotations.NotNull;

import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;

public class DialogFrag_AskRodo extends DialogFrag {

    private final ReqsStorage reqsStorage;


    public DialogFrag_AskRodo(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull ReqsStorage reqsStorage) {

        super(main, appState, dialogs);
        this.reqsStorage = reqsStorage;
    }

    @Override
    protected void prepViewCustom(@NotNull View view) {
        // does not need any special setting
    }

    @NotNull
    @Override
    public View onCreateView (@NotNull LayoutInflater inflater,
                              ViewGroup container,
                              Bundle savedInstanceState){
        return inflater.inflate(R.layout.dialog_rodo, container);
    }

    @NotNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        return new Dialog(requireActivity());
    }

    // TODO comment-out onCreateView() and onCreateDialog() to use AlertDialog as base of this dialog
    //  until then makeDialogParams() is never called
    @NotNull
    DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_rodo,
                stringRes(R.string.rodo_dialog_message))
                .buttonYes(DialogParams.addButtonParams(
                        stringRes(R.string.rodo_accept_button_text),
                        makeAcceptClickListener()))
                .buttonNo(DialogParams.addButtonParams(
                        stringRes(R.string.rodo_reject_button_text),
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

    private void dlgAskRodo(boolean hasPhone) {
        //     (already implemented);
        // BUT_Rodo_accept () {
        //     MAIN_SERVICE.rodoAccepted;
        //     THIS.dismissDialog;
        // BUT_Exit_app_dlgRodo () {
        //     MAIN_SERVICE.rodoDenied;
        //     THIS.dismissDialog;

        //        DialogFragFactory fragment = dialogFragm.newInstance(
        //                getResources().getString(R.string.rodo_notification_message),
        //                getResources().getString(R.string.buton_back_to_rodo),
        //                getResources().getString(R.string.button_quit_smartloc)
        //        );
        //
        ////        fragment.setCancelable(false);
        ////        fragment.setNegativeButtonListener((v) -> {
        ////            Log.d(LOG_TAG, "RODO notification Back clicked");
        ////            fragment.dismiss();
        ////        });
        //
        //        fragment.setPositiveButtonListener((v) -> {
        //            Log.d(LOG_TAG, "RODO notification Quit SmartLoc clicked");
        //            fragment.dismiss();
        //            sendResponse(false);
        //            DlgAskRodoActv.this.finish();
        ////            Util.exitWithLocationSave();
        //        });
    }
}