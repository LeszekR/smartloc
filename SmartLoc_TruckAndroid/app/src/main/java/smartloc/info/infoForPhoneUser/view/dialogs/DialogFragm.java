package smartloc.info.infoForPhoneUser.view.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import org.jetbrains.annotations.NotNull;

import androidx.fragment.app.DialogFragment;
import lombok.Setter;
import smartloc.truckPhone.R;


public class DialogFragm extends DialogFragment {

    private static final String LOG_TAG = "NOTIFICATION_DIALOG";

    @Setter private View.OnClickListener negativeButtonListener;
    @Setter private View.OnClickListener positiveButtonListener;


    // CONSTRUCTOR
    //==============================================================================================
//    public static final DialogFragm newInstance(
//            String title, String message, String negativeButtonText, String positiveButtonText) {
//
//        DialogFragm fragment = new DialogFragm();
//
//        Bundle bundle = new Bundle(4);
//
//        bundle.putString("title", title);
//        bundle.putString("message", message);
//        bundle.putString("negative_button_text", negativeButtonText);
//        bundle.putString("positive_button_text", positiveButtonText);
//
//        fragment.setArguments(bundle);
//
//        return fragment;
//    }
//
//    public DialogFragm(){}

    public DialogFragm(String title, String message, String negativeButtonText, String positiveButtonText) {

        Bundle bundle = new Bundle(4);

        bundle.putString("title", title);
        bundle.putString("message", message);
        bundle.putString("negative_button_text", negativeButtonText);
        bundle.putString("positive_button_text", positiveButtonText);

        setArguments(bundle);
    }


    @NotNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Log.d(LOG_TAG, "ON_CREATE_DIALOG()");

        assert getArguments() != null;
        String title = getArguments().getString("title");
        String message = getArguments().getString("message");
        String negativeButtonText = getArguments().getString("negative_button_text");
        String positiveButtonText = getArguments().getString("positive_button_text");

        Activity activity = getActivity();
        assert activity != null;

        LayoutInflater inflater = activity.getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_notification, null);

        TextView textView = view.findViewById(R.id.dialog_text_view);
        textView.setText(message);

        Button negativeButton = view.findViewById(R.id.dialog_negative_button);
        if (negativeButtonText == null)
            negativeButton.setVisibility(View.INVISIBLE);
        else {
            negativeButton.setText(negativeButtonText);
            negativeButton.setOnClickListener(negativeButtonListener);
        }

        Button positiveButton = view.findViewById(R.id.dialog_positive_button);
        positiveButton.setText(positiveButtonText);
        positiveButton.setOnClickListener(positiveButtonListener);

        return new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(view)
                .create();
    }

    @Override
    public void onDestroyView() {
        Log.d(LOG_TAG, "ON_DESTROY_VIEW()");

        Dialog dialog = getDialog();

        if (dialog != null && getRetainInstance()) {
            dialog.setDismissMessage(null);
        }

        super.onDestroyView();
    }
}
