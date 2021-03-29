package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

public class DialogFrag_Problems_EnableTracking extends a_DialogFrag_Problems_AskFix {

    private boolean withCancelButton;

    public DialogFrag_Problems_EnableTracking(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull ProblemFixer problemFixer,
            int messageFixProblemsId,
            int messageAllFixedId,
            boolean withCancelButton,
            @Nullable ProblemArr problems) {

        super(main,
                appState,
                dialogs,
                problemFixer,
                dialogs::repeatAskEnableTracking,
                appState::checkForTracking,
                messageFixProblemsId,
                messageAllFixedId,
                problems);

        this.withCancelButton = withCancelButton;
    }

    @NotNull
    protected DialogParams makeDialogParams() {
//        return DialogParams.builder(
//                getString(R.string....))
//                .buttonYes(addButton(
//                        getString(R.string....),
//                        ...)
//                .build();
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
    }
    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // does not need any special setting
    }



    private void dlgAskEnableTracking(@NotNull String txt, @Nullable EProblem[] problems, boolean withButStop) {
        //     if butStop
        //         ... add button Stop tracking to existing implementation …;
        //     … initially set button text: "Cancel"\;
        //     MAIN.showProblemList (txt, problems);
        // // Fix () {
        //     // (… each PROBLEM_LIST_FRAG has Fix button);
        // if … all problems are solved … () {
        //     … say: "Tracking can be turned on now.";
        //     … change button text from Cancel to Ok;
        //     THIS.dismissDialog;
        // BUT_Stop_tracking () {
        //     MAIN.showLocStopDlg;
        //     THIS.dismissDialog;
        //     // … come back here if INFO.askLocTrackerStart.cancel;
        // BUT_Cancel_/_Ok_dlgAskEnableTracking () {
        //     THIS.dismissDialog;

//        DialogFragFactory dialogFragFactory = dialogFragFactory.newInstance(
//                getResources().getString(R.string.dialog_tracking_on_prompt),
//                getResources().getString(R.string.button_no),
//                getResources().getString(R.string.button_yes));
//        dialogFragFactory.setPositiveButtonListener(v -> {
//                    trackingAutoActivator.disable();
//                    locActivator.enableTracking(null);
//                    dialogFragFactory.dismiss();
//                }
//        );
//        dialogFragFactory.setCancelable(true);
////            dialogFragFactory.setNegativeButtonListener(v -> dialogFragFactory.dismiss());
//        dialogFragFactory.show(getSupportFragmentManager(), DIALOG_TURN_TRACKING_ON_TAG);

    }
}