package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_Info extends DialogFrag {

    private final String message;

    public DialogFrag_Info(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull String message) {

        super(main, appState, dialogs);
        this.message = message;
    }

    // TODO use below overrides to set custom layout
//    @NotNull
//    @Override
//    public View onCreateView (@NotNull LayoutInflater inflater,
//                              ViewGroup container,
//                              Bundle savedInstanceState){
//        return inflater.inflate(R.layout...[layout id].., container);
//    }

//    @NotNull
//    @Override
//    public Dialog onCreateDialog(Bundle savedInstanceState) {
//        return new Dialog(appState.getCurrActivity());
//    }

    @NotNull
    DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_info,
                message)
                .buttonYes(addButton("Ok", null))
                .build();
//        return DialogParams.builder(
//                R.layout.dialog_info,
//                message,
//                buttonYes("Ok", null))
//                .build();
    }

    @Override
    protected void prepViewCustom(@NotNull View view) {
        // does not need any special setting
    }
}