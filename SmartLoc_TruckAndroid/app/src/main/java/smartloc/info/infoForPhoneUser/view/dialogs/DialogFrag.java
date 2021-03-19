package smartloc.info.infoForPhoneUser.view.dialogs;

//import android.app.AlertDialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewStub;
import android.widget.Button;
import android.widget.TextView;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import androidx.fragment.app.DialogFragment;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

abstract class DialogFrag extends DialogFragment {


    private final String TAG = getClass().getSimpleName();

    @NotNull
    abstract DialogParams makeDialogParams();

    /**
     * Allows for customising the view defined in {@link DialogParams#layoutId}: setting listeners,
     * button texts and all. By default <tt>DialogFrag</tt> only takes care of 3 standard buttons:
     * positive, negative and neutral (cancel). If any other widgets are definde in the layout
     * here is where you must set at least their listeners (unless they have already been set in xml).
     * <br><br>
     * If the <tt>layout</tt> needs no such tweaking - leave the method empty.
     * <br><br>
     *
     * @param view this {@link View} will be created, with buttons set according to <tt>DialogParams</tt>
     *             in <tt>makeDialogParams()</tt> and passed here automatically in <tt>onCreateView()</tt>.
     */
    abstract void prepViewCustom(@NotNull View view);

    private DialogParams dialogParams;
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

        dialogParams = makeDialogParams();

        View view = LayoutInflater.from(requireContext()).inflate(dialogParams.layoutId, null);
        prepViewButtons(view, dialogParams);
        prepViewCustom(view);
        setCancelable(dialogParams.cancelable);

        return new AlertDialog.Builder(requireContext())
                .setView(view)
                .create();
    }

//    @NotNull
//    @Override
//    public View onCreateView(@NotNull LayoutInflater inflater,
//                             ViewGroup container,
//                             Bundle savedInstanceState) {
//        View view = inflater.inflate(dialogParams.layoutId, container);
//        prepViewButtons(view, dialogParams);
//        prepViewCustom(view);
//        return view;
//    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        dialogs.showNextDialog();
    }


    private void prepViewButtons(@NotNull View view, @NotNull DialogParams dialogParams) {

        if (dialogParams.buttonYes == null)
            throw MException.get(EProdException.DIALOG_BUTTON_YES_NOT_DEFINED, TAG);

        ((TextView) view.findViewById(R.id.dialog_text_message))
                .setText(dialogParams.message);

        Button button;
        button = view.findViewById(R.id.dialog_button_yes);
        button.setText(dialogParams.buttonYes.caption);
        button.setOnClickListener(makeButtonListener(this, dialogParams.buttonYes.listener));

        if (dialogParams.buttonNo != null) {
            button = (Button) ((ViewStub) view.findViewById(R.id.dialog_button_no)).inflate();
            button.setText(dialogParams.buttonNo.caption);
            button.setOnClickListener(makeButtonListener(this, dialogParams.buttonNo.listener));
        }

        if (dialogParams.buttonCancel != null) {
            button = (Button) ((ViewStub) view.findViewById(R.id.dialog_button_cancel)).inflate();
            button.setText(dialogParams.buttonCancel.caption);
            button.setOnClickListener(makeButtonListener(this, dialogParams.buttonCancel.listener));
        }
    }

    private static View.OnClickListener makeButtonListener(
            @NotNull DialogFrag dialogFrag,
            @Nullable View.OnClickListener listener) {

        return v -> {
            if (listener != null)
                listener.onClick(v);

            dialogFrag.dismiss();
        };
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