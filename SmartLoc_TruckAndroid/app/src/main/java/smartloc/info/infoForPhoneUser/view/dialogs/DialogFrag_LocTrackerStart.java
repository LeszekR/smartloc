package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

public class DialogFrag_LocTrackerStart extends DialogFrag {

    public DialogFrag_LocTrackerStart(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs) {

        super(main, appState, dialogs);
    }

    @NotNull
    DialogParams makeDialogParams() {
//        return DialogParams.builder(
//                stringRes(R.string....))
//                .buttonYes(addButtonParams(
//                        stringRes(R.string....),
//                        ...)
//                .build();
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
    }

    @Override
    protected void prepViewCustom(@NotNull View view) {
        // does not need any special setting
    }

    private void dlgLocTrackerStart() {
        // ::PICK_spinner_LOCSTSART_dlgLocTrackerStart () {
        //     … set time of restart;
        // BUT_Start_now_dlgLocTrackerStart () {
        //     MAIN_SERVICE.mainEnableTracking;
        //     THIS.dismissDialog;
        // BUT_Start_later_dlgLocTrackerStart () {
        //     MAIN_SERVICE.mainSetTrackingDelay (THIS.spinner.value);
        //     THIS.dismissDialog;
        // BUT_Cancel_dlgLocTrackerStart () {
        //     THIS.dismissDialog;
    }

}