package smartloc.info.infoForPhoneUser.view.dialogs;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.configuration.Config;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;

class DialogFrag_AskRodo extends DialogFrag {

    private static final String DIALOG_TAG = "RODO_NOTIFICATION_TAG";
    private static final String LOG_TAG = "RODO_ACTIVITY";

    private final ReqsStorage reqsStorage;

    private CheckBox checkBox;
    private Button buttonOk;


    public DialogFrag_AskRodo(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull ReqsStorage reqsStorage) {

        super(main, appState, dialogs);
        this.reqsStorage = reqsStorage;
    }

    @NotNull
    DialogParams getDialogParams() {
//        return DialogParams.builder(
//                stringRes(R.string....))
//                .buttonYes(addButtonParams(
//                        stringRes(R.string....),
//                        ...)
//                .build();
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
    }

    private View makeAskRodoView() {
        setContentView(R.layout.activity_rodo);

        checkBox = findViewById(R.id.rodo_check_box);
        buttonOk = findViewById(R.id.rodo_ok_button);

        // This flag ensures that activity cannot be cancelled
        setFinishOnTouchOutside(false);

        // Adding click listener to buttonOk
        buttonOk.setOnClickListener((v) -> {
            final boolean isRodoAccepted = checkBox.isChecked();
            reqsStorage.setRodoAccepted(isRodoAccepted);

            if (isRodoAccepted)
                Log.d(LOG_TAG, "Rodo zaakceptowane");
            else {
                Log.d(LOG_TAG, "Rodo niezaakceptowane");
//                    this.finish();
//                    util.exitWithLocationSave(this);
            }

            if (!isRodoAccepted)
                main.exitWithLocationSave();

//            if (isRodoAccepted) {
//                Log.d(LOG_TAG,"RODO checkbox is checked");
//                sendResponse(true);
//                DlgAskRodoActv.this.finish();
////                Main.getInstance().setWaitForInput(false);
//            }
//            else {
//                Log.d(LOG_TAG, "RODO checkbox is not checked");
////                DialogFragFactory dialogFragment = createNotificationDialog();
////                dialogFragment.show(getSupportFragmentManager(), DIALOG_TAG);
//                dialogs.askRodo(appState.hasPhoneNo());
//            }
        });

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