package smartloc.info.infoForPhoneUser.view.dialogs;

import android.app.AlertDialog;
import android.content.DialogInterface;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

import androidx.fragment.app.FragmentActivity;


class DialogAlertFactory implements DialogInterface.OnClickListener {


    public enum EResult {YES, NO, CANCEL}

    private EResult eResult;


    @Inject
    public DialogAlertFactory() {
    }

    @NotNull
    public AlertDialog get(
            @NotNull FragmentActivity fragmentActivity,
            @NotNull String message,
            @NotNull DialogParams dialogParams) {

        AlertDialog.Builder builder = new AlertDialog.Builder(fragmentActivity);

        if (dialogParams.view == null)
            builder.setMessage(message);
        else {
            builder.setTitle(message);
            builder.setView(dialogParams.view);
        }

        builder.setPositiveButton(
                dialogParams.txtYes,
                dialogParams.listenerYes == null ? this : dialogParams.listenerYes);

        if (dialogParams.txtNo != null)
            builder.setNeutralButton(
                    dialogParams.txtNo,
                    dialogParams.listenerNo == null ? this : dialogParams.listenerNo);

        if (dialogParams.txtCancel != null)
            builder.setNegativeButton(
                    dialogParams.txtCancel,
                    dialogParams.listenerCancel == null ? this : dialogParams.listenerCancel);

        AlertDialog alertDialog = builder.create();
        alertDialog.setCancelable(dialogParams.cancelable);

        return alertDialog;
    }


    /**
     * CLICK LISTENER
     */
    // =============================================================================================
    @Override
    public void onClick(DialogInterface dialog, int which) {

        // source for button roles:
        // https://developer.android.com/guide/topics/ui/dialogs#AddingButtons

        switch (which) {
            case DialogInterface.BUTTON_POSITIVE:
                eResult = EResult.YES;
                break;
            case DialogInterface.BUTTON_NEUTRAL:
                eResult = EResult.NO;
                break;
            case DialogInterface.BUTTON_NEGATIVE:
                eResult = EResult.CANCEL;
                break;
        }
    }
}
