//package smartloc.info.infoForPhoneUser.view.dialogs;
//
//import android.app.AlertDialog;
//import android.content.DialogInterface;
//import android.view.View;
//
//import org.jetbrains.annotations.NotNull;
//
//import javax.inject.Inject;
//
//import androidx.fragment.app.FragmentActivity;
//import lombok.Setter;
//import smartloc.main.controller.main.AppState;
//
//
//public class DialogFragFactory implements DialogInterface.OnClickListener {
//
//    private final String TAG = getClass().getSimpleName();
//
//    private final AppState appState;
//
//    @Setter private View.OnClickListener negativeButtonListener;
//    @Setter private View.OnClickListener positiveButtonListener;
//
//    public enum EResult {YES, NO, CANCEL}
//
//    private EResult eResult;
//
//
//    @Inject
//    public DialogFragFactory(@NotNull AppState appState) {
//        this.appState = appState;
//    }
//
//
//    // SHOW VARIOUS DIALOGS
//    // ============================================================================================
//    public void info(@NotNull String message) {
//        showDialog(
//                "INFO",
//                message,
//                DialogParams.builder()
//                        .txtYes("Ok")
//                        .build());
//    }
//
//    public void showDialog(@NotNull String tagType,
//                           @NotNull String message,
//                           @NotNull DialogParams dialogParams) {
//
//        FragmentActivity fragmentActivity = appState.getCurrActivity();
//
//        AlertDialog alertDialog = makeAlertDialog(
//                fragmentActivity,
//                message,
//                dialogParams);
//
//        new DialogFragmentBase(alertDialog)
//                .showFragment(fragmentActivity, tagType);
//    }
//
//
//    // ALERT DIALOG
//    // =============================================================================================
//    @NotNull
//    private AlertDialog makeAlertDialog(
//            @NotNull FragmentActivity fragmentActivity,
//            @NotNull String message,
//            @NotNull DialogParams dialogParams) {
//
//        AlertDialog.Builder builder = new AlertDialog.Builder(fragmentActivity);
//
//        if (dialogParams.view == null)
//            builder.setMessage(message);
//        else {
//            builder.setTitle(message);
//            builder.setView(dialogParams.view);
//        }
//
//        builder.setPositiveButton(
//                dialogParams.txtYes,
//                dialogParams.listenerYes == null ? this : dialogParams.listenerYes);
//
//        if (dialogParams.txtNo != null)
//            builder.setNeutralButton(
//                    dialogParams.txtNo,
//                    dialogParams.listenerNo == null ? this : dialogParams.listenerNo);
//
//        if (dialogParams.txtCancel != null)
//            builder.setNegativeButton(
//                    dialogParams.txtCancel,
//                    dialogParams.listenerCancel == null ? this : dialogParams.listenerCancel);
//
//        AlertDialog alertDialog = builder.create();
//        alertDialog.setCancelable(dialogParams.cancelable);
//
//        return alertDialog;
//    }
//
//
//    // ON CLICK LISTNER
//    // =============================================================================================
//    @Override
//    public void onClick(DialogInterface dialog, int which) {
//
//        // source for button roles:
//        // https://developer.android.com/guide/topics/ui/dialogs#AddingButtons
//
//        switch (which) {
//            case DialogInterface.BUTTON_POSITIVE:
//                eResult = EResult.YES;
//                break;
//            case DialogInterface.BUTTON_NEUTRAL:
//                eResult = EResult.NO;
//                break;
//            case DialogInterface.BUTTON_NEGATIVE:
//                eResult = EResult.CANCEL;
//                break;
//        }
//    }
//
////    public boolean okCancel(@NotNull FragmentActivity fragmentActivity,@NotNull String message) {
////        AlertDialog alertDialog = dialogAlertFactory.makeAlertDialog(fragmentActivity, message, DialogParams.builder()
////                .txtYes("Ok")
////                .txtCancel("Cancel")
////                .build());
////        ) == EResult.YES;
////    }
////
////    public boolean yesNo(@NotNull FragmentActivity fragmentActivity,@NotNull String message) {
////        return show(fragmentActivity, message, DialogParams.builder()
////                .txtYes("Yes")
////                .txtCancel("No")
////                .build()
////        ) == EResult.YES;
////    }
////
////    @NotNull
////    public EResult yesNoCancel(@NotNull FragmentActivity fragmentActivity, @NotNull String message) {
////        return show(fragmentActivity, message, DialogParams.builder()
////                .txtYes("Yes")
////                .txtNo("No")
////                .txtCancel("Cancel")
////                .build()
////        );
////    }
//
//
////    public DialogFragFactory newInstance(
////            @NotNull String message,
////            @Nullable String negativeButtonText,
////            @NotNull String positiveButtonText) {
////
////        DialogFragFactory fragment = new DialogFragFactory(message, negativeButtonText, positiveButtonText);
////
////        Bundle bundle = new Bundle(3);
//////        bundle.putString("title", title);
////        bundle.putString("message", message);
////        bundle.putString("negative_button_text", negativeButtonText);
////        bundle.putString("positive_button_text", positiveButtonText);
////
////        fragment.setArguments(bundle);
////
////        return fragment;
////    }
////
////
////    private DialogFragFactory(String message, String negativeButtonText, String positiveButtonText) {
////        Bundle bundle = new Bundle(4);
////
//////        bundle.putString("title", title);
////        bundle.putString("message", message);
////        bundle.putString("negative_button_text", negativeButtonText);
////        bundle.putString("positive_button_text", positiveButtonText);
////
////        setArguments(bundle);
////        setNegativeButtonListener(v -> this.dismiss());
////    }
////
////
////    @NotNull
////    @Override
////    public Dialog onCreateDialog(Bundle savedInstanceState) {
////        Log.d(LOG_TAG, "ON_CREATE_DIALOG()");
////
////        assert getArguments() != null;
//////        String title = getArguments().getString("title");
////        String message = getArguments().getString("message");
////        String negativeButtonText = getArguments().getString("negative_button_text");
////        String positiveButtonText = getArguments().getString("positive_button_text");
////
////        Activity activity = getActivity();
////        assert activity != null;
////
////        View view = activity
////                .getLayoutInflater()
////                .inflate(R.layout.dialog_notification, null);
////
////        TextView textView = view.findViewById(R.id.dialog_text_view);
////        textView.setText(message);
////
////        Button negativeButton = view.findViewById(R.id.dialog_negative_button);
////        if (negativeButtonText == null)
////            negativeButton.setVisibility(View.INVISIBLE);
////        else {
////            negativeButton.setText(negativeButtonText);
////            negativeButton.setOnClickListener(negativeButtonListener);
////        }
////
////        Button positiveButton = view.findViewById(R.id.dialog_positive_button);
////        positiveButton.setText(positiveButtonText);
////        positiveButton.setOnClickListener(positiveButtonListener);
////
////        Dialog dialogAlertFactory =  new AlertDialog.Builder(activity)
//////                .setTitle(title)
////                .setView(view)
////                .create();
////        dialogAlertFactory.setCancelable(false);
////        return  dialogAlertFactory;
////    }
//}
