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
//import smartloc.truckPhone.R;
//
//import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;
//
//public class z_DialogFrag_InfoZeroCurrOrders extends DialogFrag {
//
//    public b_DialogFrag_InfoZeroCurrOrders(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs) {
//
//        super(main, appState, dialogs);
//    }
//
//    @NotNull
//    DialogParams makeDialogParams() {
//        return DialogParams.builder(
//                getString(R.string.dialog_info_zero_curr_orders))
//                .buttonYes(addButton(
//                getString(R.string.button_ok),
//                        null)
//                .build();
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
//    }
//
//    @Override
//    protected void prepViewCustom(@NotNull View view) {
//        // does not need any special setting
//    }
//}