//package smartloc.info.infoForPhoneUser.view.dialogs;
//
////import android.app.AlertDialog;
//
//import android.app.Dialog;
//import android.os.Bundle;
//import android.view.View;
//
//import org.jetbrains.annotations.NotNull;
//
//import androidx.appcompat.app.AlertDialog;
//import androidx.fragment.app.DialogFragment;
//import androidx.fragment.app.FragmentActivity;
//import smartloc.exceptions.EProdException;
//import smartloc.exceptions.MException;
//import smartloc.main.controller.main.AppState;
//import smartloc.main.controller.main.Main;
//import smartloc.truckPhone.R;
//
//abstract class DialogFrag1_OLD extends DialogFragment {
//
//
//    private final String TAG = getClass().getSimpleName();
//
//    @NotNull
//    abstract DialogParams makeDialogParams();
//
//    protected final Main main;
//    protected final AppState appState;
//    protected final Dialogs dialogs;
//
//
//    public DialogFrag1_OLD(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs) {
//
//        this.main = main;
//        this.dialogs = dialogs;
//        this.appState = appState;
//    }
//
//
//    @NotNull
//    @Override
//    public Dialog onCreateDialog(Bundle savedInstanceState) {
//        super.onCreateDialog(savedInstanceState);
//        return makeAlertDialog(
//                appState.getCurrActivity(),
//                makeDialogParams());
//    }
//
//    @Override
//    public void onDestroy() {
//        super.onDestroy();
//        dialogs.showNextDialog();
//    }
//
//    /**
//     * Utility for <tt>DialogFrag</tt> to find dialog View in resources. The <tt>View</tt> then
//     * will be passed in <tt>{@link DialogParams#builder(String)}.view()</tt> to <tt>makeAlertDialog()</tt>.
//     * <br><br>USE CASES:
//     * <ul>
//     *     <li>pass the <tt>View</tt> directly to <tt>DialogParams.builder().view(myView)</tt>
//     *     <li>or use <tt>findView()</tt> in method preparing the <tt>View</tt> for use implemented
//     *     in the DialogFrag
//     * </ul>The <tt>View</tt> can be then  - it can be used directly, or else
//     *
//     * @param id resource <tt>id</tt> of the view
//     * @return {@link View} either ready out of the box, or requiring additional enhancement
//     */
//    @NotNull
//    protected View findView(int id) {
////        View view = LayoutInflater.from(main).inflate(id, null);
//        View view = requireActivity().getLayoutInflater().inflate(id, null);
//        if (view == null)
//            throw MException.get(EProdException.VIEW_NOT_FOUND_IN_RES, Integer.toString(id), TAG);
//        return view;
//    }
//
//    @NotNull
//    private static AlertDialog makeAlertDialog(
//            @NotNull FragmentActivity fragmentActivity,
//            @NotNull DialogParams dialogParams) {
//
////        AlertDialog.Builder builder = new AlertDialog.Builder(fragmentActivity);
//        AlertDialog.Builder builder = new AlertDialog.Builder(fragmentActivity, R.style.AlertDialogTheme);
//
//        if (dialogParams.view == null)
//            builder.setMessage(dialogParams.message);
//        else {
//            builder.setTitle(dialogParams.message);
//            builder.setView(dialogParams.view);
//        }
//
//        builder.setPositiveButton(
//                dialogParams.buttonYes.caption,
//                dialogParams.buttonYes.listener);
//
//        if (dialogParams.buttonNo != null)
//            builder.setNegativeButton(
//                    dialogParams.buttonNo.caption,
//                    dialogParams.buttonNo.listener);
//
//        if (dialogParams.buttonCancel != null)
//            builder.setNeutralButton(
//                    dialogParams.buttonCancel.caption,
//                    dialogParams.buttonCancel.listener);
//
//        AlertDialog alertDialog = builder.create();
//        alertDialog.setCancelable(dialogParams.cancelable);
//
//        // TODO change AlertDialog colors, sizes
//        // https://stackoverflow.com/questions/14439538/how-can-i-change-the-color-of-alertdialog-title-and-the-color-of-the-line-under
//
//        // https://developer.android.com/reference/kotlin/android/app/AlertDialog
////        FrameLayout fl = alertDialog.findViewById(android.R.id.custom);
////        fl.addView(myView, new LayoutParams(MATCH_PARENT, WRAP_CONTENT));
//
//        return alertDialog;
//    }
//
//    public void showDialog() {
//        super.show(
//                appState.getCurrActivity().getSupportFragmentManager(),
//                this.getClass().getSimpleName());
//    }
//
//
//    @NotNull
//    protected String stringRes(int p) {
//        return main.getResources().getString(p);
//    }
//}