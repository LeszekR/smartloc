package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

public class DialogFrag_AskEnableAuth extends DialogFrag {

    public DialogFrag_AskEnableAuth(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {

        super(main, appState, dialogs);
    }

    @NotNull
    protected DialogParams makeDialogParams() {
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
    private void dlgAskEnableAuth(EProblem[] problems, boolean hasFirebase) {
        //     if hasFirebase
        //         THIS.askFixProblems( null,"Password needs to be received from server but to make it possible you must fix the following problems:",problems[]);
        //     else
        //         THIS.askFixProblems( null,"Firebase id (from Google) and password (from server) have to be obtained - to make it possible now ou must fix the following problems:",problems[]);
    }
}