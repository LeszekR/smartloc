package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

public class DialogFrag_InfoServerStatus extends DialogFrag {

    public DialogFrag_InfoServerStatus(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {

        super(main, appState, dialogs);
    }

    @NotNull
    DialogParams makeDialogParams() {
        // TODO just before show check fresh server problems
        //  - show SERVER OK or SERVER PROBLEMS depending on current status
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



    // TODO just before show check fresh server problems
    //  - show SERVER OK or SERVER PROBLEMS depending on current status
    @Override
    public void showDialog() {
//        @Nullable EProblem[] problems,
//        boolean isLong
//        private void dlgInfoServerStatus(@Nullable EProblem[] problems, boolean isLong) {
//            if (problems == null)
//                dialogFragFactory.info("Server connection is ok");
//            else if (!isLong)
//                //         THIS.askFixProblems( "Server is unreachable. Please fix the following problems:",problems[]);
//                //     else
//                //         serverOutTime = now() - STORAGE.getTimeServerLost;
//                //         THIS.askFixProblems("Server has been unrechable for [serverOutTime] hrs now. There may be undelivered msgs. To make sure you do not miss anything please fix the following problems:",problems[]);
//
//                throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        }
    }
}