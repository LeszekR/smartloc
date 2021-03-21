//package smartloc.info.infoForPhoneUser.view.dialogs;
//
//import org.jetbrains.annotations.NotNull;
//import org.jetbrains.annotations.Nullable;
//
//import smartloc.exceptions.EProdException;
//import smartloc.exceptions.MException;
//import smartloc.globals.components.problemList.ProblemArr;
//import smartloc.main.controller.main.AppState;
//import smartloc.main.controller.main.Main;
//import smartloc.truckPhone.R;
//
//public class DialogFragProblems_AskEnableCamera extends DialogFrag_AskProblemMultiFix {
//
//    public DialogFragProblems_AskEnableCamera(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs,
//            @Nullable ProblemArr problems) {
//
//        super(main, appState, dialogs, problems);
//    }
//
//    @NotNull
//    protected DialogParams makeDialogParams() {
//        String txt = getString(R.string.dialog_problems_camera);
////        return DialogParams.builder(
////                getString(R.string....))
////                .buttonYes(addButton(
////                        getString(R.string....),
////                        ...)
////                .build();
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
//    }
//
//    @Nullable
//    @Override
//    protected ProblemArr checkProblems() {
//        return appState.checkForCamera();
//    }
//}