package smartloc.info.infoForPhoneUser.view.dialogs;

import android.content.DialogInterface;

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

    @NotNull
    DialogParams makeDialogParams() {
        return DialogParams.builder(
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
    private DialogInterface.OnClickListener makeAcceptClickListener() {
        return (dialog, which) -> {
            reqsStorage.setRodoAccepted(true);
        };
    }

    @NotNull
    private DialogInterface.OnClickListener makeRejectClickListener() {
        return (dialog, which) -> {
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