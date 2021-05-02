//package smartloc.info.infoForPhoneUser.view.dialogs;
//
//import android.os.Bundle;
//import android.view.View;
//import android.widget.Button;
//
//import org.jetbrains.annotations.NotNull;
//
//import androidx.annotation.Nullable;
//import smartloc.globals.components.problemList.ProblemArr;
//import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
//import smartloc.main.controller.main.AppState;
//import smartloc.main.controller.main.Main;
//import smartloc.truckPhone.R;
//
//import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;
//
//public class DialogFrag_Problems_EnableTracking extends DialogFrag_Problems {
//
////    private final boolean withButtonStopTracking;
//
//    public DialogFrag_Problems_EnableTracking(@NotNull Main main,
//                                              @NotNull AppState appState,
//                                              @NotNull Dialogs dialogs,
//                                              @NotNull ProblemFixer problemFixer,
//                                              int messageFixProblemsId,
//                                              @Nullable Integer messageAllFixedId,
//                                              @Nullable ProblemArr problems) {
////    public DialogFrag_Problems_EnableTracking(@NotNull Main main,
////                                              @NotNull AppState appState,
////                                              @NotNull Dialogs dialogs,
////                                              @NotNull ProblemFixer problemFixer,
////                                              int messageFixProblemsId,
////                                              @Nullable Integer messageAllFixedId,
////                                              boolean withButtonStopTracking,
////                                              @Nullable ProblemArr problems) {
//        super(main,
//                appState,
//                dialogs,
//                problemFixer,
//                dialogs::repeatAskEnableTracking,
//                appState::checkForTracking,
//                messageFixProblemsId,
//                messageAllFixedId,
//                problems);
//
////        this.withButtonStopTracking = withButtonStopTracking;
//    }
//
//    @NotNull
//    protected DialogParams makeDialogParams() {
//        DialogParams.DialogParamsBuilder builder = getDialogParamsBuilder();
////        DialogParams.DialogParamsBuilder builder = DialogParams.builder(
////                R.layout.dialog_problem_multi_fix,
////                getString(messageFixProblemsId))
////                .buttonYes(addButton(
////                        getString(R.string.dialog_button_cancel),
////                        null));
//
//        if (appState.isTrackingOn())
////        if (withButtonStopTracking)
//            builder.buttonCancel(addButton(
//                    getString(R.string.dialog_enable_tracking_button_stop_tracking),
//                    v -> dialogs.locTrackerStop()));
//
//        return builder.build();
//    }
//
//
//    @Override
//    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
//        super.prepViewCustom(view, savedInstanceState);
//
//        if (problems == null)
//            ((Button) view.findViewById(R.id.dialog_button_yes))
//                    .setText(appState.isTrackingOn() ?
//                            R.string.dialog_enable_tracking_button_start_tracking :
//                            R.string.dialog_button_ok);
////                    .setText(withButtonStopTracking ?
////                            R.string.dialog_enable_tracking_button_start_tracking :
////                            R.string.dialog_button_ok);
//    }
//}