package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

class DialogFrag_Problems extends DialogFrag {

    @Nullable protected ProblemArr problems;

    private final int messageId;
    @NotNull private final Callable<ProblemArr> problemArrCallable;

    public DialogFrag_Problems(@NotNull Main main,
                               @NotNull AppState appState,
                               @NotNull Dialogs dialogs,
                               @Nullable ProblemArr problems,
                               int messageId,
                               @NotNull Callable<ProblemArr> problemArrCallable) {

        super(main, appState, dialogs);
        this.problems = problems;
        this.messageId = messageId;
        this.problemArrCallable = problemArrCallable;
    }

    @Override
    protected void prepViewCustom(@NotNull View view) {
        // does not need any special setting
        // this view is provided by ProblemList
    }

    @NotNull
    DialogParams makeDialogParams() {
        // TODO finish this, use ProblemList or else
        String txt = getString(R.string.dialog_problems_files);
//        return DialogParams.builder(
//                getString(R.string.dialog_problems_files))
//                .buttonYes(addButton(
//                        getString(R.string....),
//                        ...)
//                .build();
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
    }

    public void showDialog() {
        // problems == null when this dialog has had to wait in Dialogs.dialogQueue.
        // I such a case before it shows it must check the problems again, since the problem list
        // may have changed or even no problems may be left unfixed.
        if (problems == null) {
            try {
                problems = problemArrCallable.call();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // If no problems are found now - do not show the dialog and call next dialog from
        // Dialogs.dialogQueue instead
        if (problems == null)
            dialogs.showNextDialog();

        else
            super.show(
                    appState.getCurrActivity().getSupportFragmentManager(),
                    this.getClass().getSimpleName());
    }
}