package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.Nullable;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_Problems_EnableTracking extends a_DialogFrag_Problems {

    private final boolean withButtonStopTracking;

    public DialogFrag_Problems_EnableTracking(@NotNull Main main,
                                              @NotNull AppState appState,
                                              @NotNull Dialogs dialogs,
                                              @NotNull ProblemFixer problemFixer,
                                              int messageFixProblemsId,
                                              @Nullable Integer messageAllFixedId,
                                              boolean withButtonStopTracking,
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

        this.withButtonStopTracking = withButtonStopTracking;
    }

    @NotNull
    protected DialogParams makeDialogParams() {
        DialogParams.DialogParamsBuilder builder = DialogParams.builder(
                R.layout.dialog_problem_multi_fix,
                getString(messageFixProblemsId))
                .buttonYes(addButton(
                        getString(R.string.button_cancel),
                        null));

        if (withButtonStopTracking)
            builder.buttonCancel(addButton(
                    getString(R.string.dialog_tracking_button_stop),
                    v -> dialogs.locTrackerStop()));

        return builder.build();
    }


    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        if (problems != null)
            return;

        super.prepViewCustom(view, savedInstanceState);

        ((Button) view.findViewById(R.id.dialog_button_yes))
                .setText(withButtonStopTracking ?
                        R.string.dialog_enable_tracking_button_start_tracking :
                        R.string.button_ok);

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