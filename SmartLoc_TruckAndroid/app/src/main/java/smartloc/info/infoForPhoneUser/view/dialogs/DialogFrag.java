package smartloc.info.infoForPhoneUser.view.dialogs;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;

import org.jetbrains.annotations.NotNull;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

abstract class DialogFrag extends DialogFragment {

    @NotNull
    abstract DialogParams getDialogParams();

    protected final Main main;
    protected final AppState appState;
    protected final Dialogs dialogs;


    public DialogFrag(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {

        this.main = main;
        this.dialogs = dialogs;
        this.appState = appState;
    }

    @NotNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        return makeAlertDialog(
                appState.getCurrActivity(),
                getDialogParams());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        dialogs.showNextDialog();
    }

    @NotNull
    private static AlertDialog makeAlertDialog(
            @NotNull FragmentActivity fragmentActivity,
            @NotNull DialogParams dialogParams) {

        AlertDialog.Builder builder = new AlertDialog.Builder(fragmentActivity);

        if (dialogParams.view == null)
            builder.setMessage(dialogParams.message);
        else {
            builder.setTitle(dialogParams.message);
            builder.setView(dialogParams.view);
        }

        builder.setPositiveButton(
                dialogParams.buttonYes.caption,
                dialogParams.buttonYes.listener);

        if (dialogParams.buttonNo != null)
            builder.setNeutralButton(
                    dialogParams.buttonNo.caption,
                    dialogParams.buttonNo.listener);

        if (dialogParams.buttonCancel != null)
            builder.setNegativeButton(
                    dialogParams.buttonCancel.caption,
                    dialogParams.buttonCancel.listener);

        AlertDialog alertDialog = builder.create();
        alertDialog.setCancelable(dialogParams.cancelable);

        return alertDialog;
    }

    public void showDialog() {
        super.show(
                appState.getCurrActivity().getSupportFragmentManager(),
                this.getClass().getSimpleName());
    }


    @NotNull
    protected String stringRes(int p) {
        return main.getResources().getString(p);
    }
}