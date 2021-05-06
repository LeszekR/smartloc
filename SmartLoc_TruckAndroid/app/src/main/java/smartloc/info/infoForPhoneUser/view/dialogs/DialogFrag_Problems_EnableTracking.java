package smartloc.info.infoForPhoneUser.view.dialogs;

public class DialogFrag_Problems_EnableTracking extends DialogFrag_Problems {

    // DO NOT REMOVE THIS CLASS - even though it only differs from its base class by name.
    //
    // REASON:
    // This class is only abstracted for DialogsInjector.inject() to recognise it
    // In case of other DialogFrag_Problems dialogs they get single messageFixProblemsId.
    // askEnableTracking can get various messageFixProblemsIds so they cannot be used
    // to identify the dialog at its creation / recreation. Creating specialised class
    // allows for recognising it only by class name, leaving messages to inflate unbound
    // to the "if" case.

    @Override
    public String brothersId() {
        return brothersId_EnableTracking(messageFixProblemsId, messageAllFixedId);
    }

    public static String brothersId_EnableTracking(int messageFixProblemsId, int messageAllFixedId) {
        return makeBrothersId(
                DialogFrag_Problems_EnableTracking.class.getName(),
                messageFixProblemsId,
                messageAllFixedId);
    }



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
}