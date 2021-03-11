package smartloc.info.infoForPhoneUser.view.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;

import org.jetbrains.annotations.NotNull;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;

public class DialogFrag extends DialogFragment {

//    public final String message = "message";
//    public final String txtYes = "txtYes";
//    public final String txtNo = "txtNo";
//    public final String txtCancel = "txtCancel";
//    public final String listenerYes = "listenerYes";
//    public final String listenerNo = "listenerNo";
//    public final String listenerCancel = "listenerCancel";
//    public final String view = "view";


    //    private final FragmentActivity fragmentActivity;
    private final AlertDialog alertDialog;

    public DialogFrag(/*@NotNull FragmentActivity fragmentActivity,*/
            @NotNull AlertDialog alertDialog) {

//        this.fragmentActivity = fragmentActivity;
        this.alertDialog = alertDialog;
//        Bundle bundle = new Bundle(8);
//
//        bundle.putString(message, dialogParams.message);
//        bundle.putString(txtYes, dialogParams.txtYes);
//        bundle.putString(txtNo, dialogParams.txtNo);
//        bundle.putString(txtCancel, dialogParams.txtCancel);
//        bundle.put(listenerYes, dialogParams.listenerYes);
//        bundle.putString(message, dialogParams.message);
//        bundle.putString(message, dialogParams.message);
//        bundle.putString(message, dialogParams.message);
//
//        setArguments(bundle);
//        setNegativeButtonListener(v -> this.dismiss());
//
    }

    @NotNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        return alertDialog;
    }

//
//    @Override
//    public void onDestroyView() {
//        Log.d(LOG_TAG, "ON_DESTROY_VIEW()");
//
//        Dialog dialog = getDialog();
//
//        if (dialog != null && getRetainInstance())
//            dialog.setDismissMessage(null);
//
//        super.onDestroyView();
//    }

    public void showFragment(@NotNull FragmentActivity fragmentActivity,
                             @NotNull String tagType,
                             @NotNull String message) {
        super.show(
                fragmentActivity.getSupportFragmentManager(),
                "DialogAlertTag_" + tagType + " (" + message + ")");
    }
}