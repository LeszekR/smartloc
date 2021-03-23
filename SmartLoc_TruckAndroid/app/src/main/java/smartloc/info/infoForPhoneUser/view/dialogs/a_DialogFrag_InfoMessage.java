package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class a_DialogFrag_InfoMessage extends DialogFrag {

    private final int messageId;

    public a_DialogFrag_InfoMessage(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            int messageId) {

        super(main, appState, dialogs);
        this.messageId = messageId;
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
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_info,
                getString(messageId))
                .buttonYes(addButton("Ok", null))
                .build();
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // does not need any special setting
    }
}