//package smartloc.info.infoForPhoneUser.view.dialogs;
//
//import android.app.AlertDialog;
//import android.app.Dialog;
//import android.os.Bundle;
//
//import org.jetbrains.annotations.NotNull;
//
//import androidx.fragment.app.DialogFragment;
//import androidx.fragment.app.FragmentActivity;
//
//public class DialogFragmentBase extends DialogFragment {
//
//
//    private final AlertDialog alertDialog;
//
//    public DialogFragmentBase(@NotNull AlertDialog alertDialog) {
//        this.alertDialog = alertDialog;
//    }
//
//    @NotNull
//    @Override
//    public Dialog onCreateDialog(Bundle savedInstanceState) {
//        super.onCreateDialog(savedInstanceState);
//        return alertDialog;
//    }
//
//    public void showFragment(@NotNull FragmentActivity fragmentActivity,  @NotNull String tagType) {
//        super.show(
//                fragmentActivity.getSupportFragmentManager(),
//                "DialogAlertTag_" + tagType);
//    }
//}