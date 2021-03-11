package smartloc.info.infoForPhoneUser.view.dialogs;

import android.app.AlertDialog;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;
import lombok.Setter;

import smartloc.info.infoForPhoneUser.view.dialog.DialogFrag;


public class DialogFragFactory extends DialogFragment {

    private final String TAG = getClass().getSimpleName();

    private final DialogAlertFactory dialogAlertFactory;

    @Setter private View.OnClickListener negativeButtonListener;
    @Setter private View.OnClickListener positiveButtonListener;


    @Inject
    public DialogFragFactory(@NotNull DialogAlertFactory dialogAlertFactory) {
        this.dialogAlertFactory = dialogAlertFactory;
    }


    public void info(@NotNull FragmentActivity fragmentActivity, @NotNull String message) {
        AlertDialog alertDialog = dialogAlertFactory.get(
                fragmentActivity,
                message,
                DialogParams.builder()
                        .txtYes("Ok")
                        .build());

        new DialogFrag(alertDialog)
                .showFragment(fragmentActivity, "INFO", message);
    }

    public void showDialog(@NotNull FragmentActivity fragmentActivity,
                           @NotNull String tagType,
                           @NotNull String message,
                           @NotNull DialogParams dialogParams) {
        AlertDialog alertDialog = dialogAlertFactory.get(
                fragmentActivity,
                message,
                dialogParams);

        new DialogFrag(alertDialog)
                .showFragment(fragmentActivity, tagType, message);
    }

//    public boolean okCancel(@NotNull FragmentActivity fragmentActivity,@NotNull String message) {
//        AlertDialog alertDialog = dialogAlertFactory.get(fragmentActivity, message, DialogParams.builder()
//                .txtYes("Ok")
//                .txtCancel("Cancel")
//                .build());
//        ) == DialogAlertFactory.EResult.YES;
//    }
//
//    public boolean yesNo(@NotNull FragmentActivity fragmentActivity,@NotNull String message) {
//        return show(fragmentActivity, message, DialogParams.builder()
//                .txtYes("Yes")
//                .txtCancel("No")
//                .build()
//        ) == DialogAlertFactory.EResult.YES;
//    }
//
//    @NotNull
//    public DialogAlertFactory.EResult yesNoCancel(@NotNull FragmentActivity fragmentActivity, @NotNull String message) {
//        return show(fragmentActivity, message, DialogParams.builder()
//                .txtYes("Yes")
//                .txtNo("No")
//                .txtCancel("Cancel")
//                .build()
//        );
//    }


//    public DialogFragFactory newInstance(
//            @NotNull String message,
//            @Nullable String negativeButtonText,
//            @NotNull String positiveButtonText) {
//
//        DialogFragFactory fragment = new DialogFragFactory(message, negativeButtonText, positiveButtonText);
//
//        Bundle bundle = new Bundle(3);
////        bundle.putString("title", title);
//        bundle.putString("message", message);
//        bundle.putString("negative_button_text", negativeButtonText);
//        bundle.putString("positive_button_text", positiveButtonText);
//
//        fragment.setArguments(bundle);
//
//        return fragment;
//    }
//
//
//    private DialogFragFactory(String message, String negativeButtonText, String positiveButtonText) {
//        Bundle bundle = new Bundle(4);
//
////        bundle.putString("title", title);
//        bundle.putString("message", message);
//        bundle.putString("negative_button_text", negativeButtonText);
//        bundle.putString("positive_button_text", positiveButtonText);
//
//        setArguments(bundle);
//        setNegativeButtonListener(v -> this.dismiss());
//    }
//
//
//    @NotNull
//    @Override
//    public Dialog onCreateDialog(Bundle savedInstanceState) {
//        Log.d(LOG_TAG, "ON_CREATE_DIALOG()");
//
//        assert getArguments() != null;
////        String title = getArguments().getString("title");
//        String message = getArguments().getString("message");
//        String negativeButtonText = getArguments().getString("negative_button_text");
//        String positiveButtonText = getArguments().getString("positive_button_text");
//
//        Activity activity = getActivity();
//        assert activity != null;
//
//        View view = activity
//                .getLayoutInflater()
//                .inflate(R.layout.dialog_notification, null);
//
//        TextView textView = view.findViewById(R.id.dialog_text_view);
//        textView.setText(message);
//
//        Button negativeButton = view.findViewById(R.id.dialog_negative_button);
//        if (negativeButtonText == null)
//            negativeButton.setVisibility(View.INVISIBLE);
//        else {
//            negativeButton.setText(negativeButtonText);
//            negativeButton.setOnClickListener(negativeButtonListener);
//        }
//
//        Button positiveButton = view.findViewById(R.id.dialog_positive_button);
//        positiveButton.setText(positiveButtonText);
//        positiveButton.setOnClickListener(positiveButtonListener);
//
//        Dialog dialogAlertFactory =  new AlertDialog.Builder(activity)
////                .setTitle(title)
//                .setView(view)
//                .create();
//        dialogAlertFactory.setCancelable(false);
//        return  dialogAlertFactory;
//    }
}
