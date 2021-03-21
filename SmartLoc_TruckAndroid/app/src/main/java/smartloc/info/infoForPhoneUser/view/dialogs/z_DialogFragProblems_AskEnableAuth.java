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
//public class DialogFragProblems_AskEnableAuth extends DialogFrag_AskProblemMultiFix {
//
//
//    public DialogFragProblems_AskEnableAuth(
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
////        return DialogParams.builder(
////                getString(R.string....))
////                .buttonYes(addButton(
////                        getString(R.string....),
////                        ...)
////                .build();
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
//    }
//
//    @Override
//    protected ProblemArr checkProblems() {
//        String txt = getString(R.string.dialog_problems_auth);
//        return appState.checkForAuth();
//    }
//}