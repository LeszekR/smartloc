package smartloc.truckPhone.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.support.v4.app.DialogFragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import smartloc.truckPhone.R;


//==================================================================================================
public class NotificationDialogFragment extends DialogFragment {

    private static final String LOG_TAG = "NOTIFICATION_DIALOG";

    private TextView textView;
    private Button negativeButton;
    private Button positiveButton;

    private View.OnClickListener negativeButtonListener;
    private View.OnClickListener positiveButtonListener;

    private Activity activity;


    // CONSTRUCTOR
    //==============================================================================================
    public static final NotificationDialogFragment newInstance(String title, String message,
                                                               String negativeButtonText, String positiveButtonText) {

        NotificationDialogFragment fragment = new NotificationDialogFragment();

        Bundle bundle = new Bundle(4);

        bundle.putString("title", title);
        bundle.putString("message", message);
        bundle.putString("negative_button_text", negativeButtonText);
        bundle.putString("positive_button_text", positiveButtonText);

        fragment.setArguments(bundle);

        return fragment;
    }


    // CALLBACKS
    //==============================================================================================
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Log.d(LOG_TAG, "ON_CREATE_DIALOG()");

        String title = getArguments().getString("title");
        String message = getArguments().getString("message");
        String negativeButtonText = getArguments().getString("negative_button_text");
        String positiveButtonText = getArguments().getString("positive_button_text");

        activity = getActivity();

        LayoutInflater inflater = activity.getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_notification, null);

        textView = view.findViewById(R.id.dialog_text_view);
        textView.setText(message);

        negativeButton = view.findViewById(R.id.dialog_negative_button);
        if (negativeButtonText == null)
            negativeButton.setVisibility(View.INVISIBLE);
        else {
            negativeButton.setText(negativeButtonText);
            negativeButton.setOnClickListener(negativeButtonListener);
        }

        positiveButton = view.findViewById(R.id.dialog_positive_button);
        positiveButton.setText(positiveButtonText);
        positiveButton.setOnClickListener(positiveButtonListener);


        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        builder.setTitle(title);
        builder.setView(view);

        return builder.create();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onDestroyView() {
        Log.d(LOG_TAG, "ON_DESTROY_VIEW()");

        Dialog dialog = getDialog();

        if (dialog != null && getRetainInstance()) {
            dialog.setDismissMessage(null);
        }

        super.onDestroyView();
    }


    // GETTERS & SETTERS
    //==============================================================================================
    public void setPositiveButtonListener(View.OnClickListener clickListener) {
        positiveButtonListener = clickListener;
    }

    public void setNegativeButtonListener(View.OnClickListener clickListener) {
        negativeButtonListener = clickListener;
    }

    public Activity getDialogActivity() {
        return activity;
    }
}
