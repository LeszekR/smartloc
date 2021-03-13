//package smartloc.info.infoForPhoneUser.view.dialogs;
//
//import org.jetbrains.annotations.NotNull;
//
//import java.util.ArrayDeque;
//import java.util.Arrays;
//
//import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
//
//class DlgDetails {
//
//    public final Dialogs.EDialog eDialog;
//    public final ArrayDeque<Object> args;
//
//
//    DlgDetails(@NotNull Dialogs.EDialog eDialog, @NotNull Object... args) {
//        this.eDialog = eDialog;
//        this.args = new ArrayDeque<>(Arrays.asList(args));
//    }
//
//    @NotNull
//    Object pop() {
//        assert args.peek() != null;
//        return args.poll();
//    }
//
//    boolean popBool() {
//        return (Boolean) pop();
//    }
//
//    @NotNull
//    String popString() {
//        return (String) pop();
//    }
//
//    @NotNull
//    EProblem popProblem() {
//        return (EProblem) pop();
//    }
//
//    @NotNull
//    EProblem[] popProblemArr() {
//        return (EProblem[]) pop();
//    }
//}
