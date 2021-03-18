package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

public class DialogFrag_AskEnableNetwork extends DialogFrag {

    public DialogFrag_AskEnableNetwork(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {

        super(main, appState, dialogs);
    }

    @NotNull
    DialogParams makeDialogParams() {
//        return DialogParams.builder(
//                stringRes(R.string....))
//                .buttonYes(addButtonParams(
//                        stringRes(R.string....),
//                        ...)
//                .build();
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
    }
    @Override
    protected void prepViewCustom(@NotNull View view) {
        // does not need any special setting
    }


    private void dlgAskEnableNetwork(EProblem[] problems) {
        //     THIS.askFixProblems( null,"SmarLoc needs network to communicate with server but it is off because of the following problems:",problems[]);
    }
}