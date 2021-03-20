//package smartloc.info.infoForPhoneUser.view.dialogs;
//
//import android.view.View;
//
//import org.jetbrains.annotations.NotNull;
//
//import smartloc.exceptions.EProdException;
//import smartloc.exceptions.MException;
//import smartloc.main.controller.main.AppState;
//import smartloc.main.controller.main.Main;
//
//public class z_DialogFrag_CantCopyFromUnreadOrd extends DialogFrag {
//
//    public z_DialogFrag_CantCopyFromUnreadOrd(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs) {
//
//        super(main, appState, dialogs);
//    }
//
//    @NotNull
//    DialogParams makeDialogParams() {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
////        return DialogParams.builder(...)
////                .build();
//    }
//
//    @Override
//    protected void prepViewCustom(@NotNull View view) {
//        // does not need any special setting
//    }
//
//    private void dlgCantCopyFromUnreadOrd() {
//        //     "To be able to copy coords read the whole order first.";
//        // BUT_Ok_dlgCantCopy () {
//        //     THIS.dismissDialog;
//        // }
//
////        DialogFragFactory fragment = dialogFragFactory.newInstance(
////                activity.getResources().getString(R.string.dialog_read_order_before_copying_coordinates),
////                null,
////                activity.getResources().getString(R.string.button_ok)
////        );
////
//////                fragment.setCancelable(false);
////
////        fragment.setPositiveButtonListener(v -> fragment.dismiss());
////
////        fragment.show(activity.getSupportFragmentManager(), "CURRENT_ORDER");
//    }
//
//}