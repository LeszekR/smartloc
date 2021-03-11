package smartloc.info.infoForPhoneUser.view.dialogs;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Resources;
import android.provider.Settings;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import java.net.HttpURLConnection;
import java.util.concurrent.ConcurrentLinkedQueue;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import lombok.Getter;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;


@Singleton
public class Dialogs {

    private final String TAG = getClass().getSimpleName();

    private final Main main;
    private final AppState appState;
    private final DialogFragFactory dialogFragFactory;
    private final ProblemFixer problemFixer;

    private FragmentActivity fragmentActivity;
    private final ConcurrentLinkedQueue<DlgDetails> dialogQueue = new ConcurrentLinkedQueue<>();
    @Getter private EDialog dlgShowingNow;


    @Inject
    public Dialogs(
            @NonNull Main main,
            @NonNull AppState appState,
            @NonNull DialogFragFactory dialogFragFactory,
            @NonNull ProblemFixer problemFixer) {

        this.main = main;
        this.appState = appState;
        this.dialogFragFactory = dialogFragFactory;
        this.problemFixer = problemFixer;
    }

    /**
     * Middle-stop between the call <tt>showFragment()</tt> and actual showing the dialog. This method
     * guards multithreaded access to <tt>Dialogs</tt> queueing dialog requests and showing
     * them one-after-another in FIFO.
     *
     * @param eDialog enum identifying the requested dialog
     * @param args    optional args required to show given dialog, Nullable, the args types and quantity
     *                must exactly match requirements of give dialog
     */
    // TODO test when queue empty - getDialogDeque() returns empty
    // TODO test when queue empty - dialog is shown immediately
    // TODO test when queue NOT empty - getDialogDeque() returns its size
    // TODO test when queue NOT empty
    //  - dialog is NOT shown immediately
    //  - is shown when all previous dialogs have been shown and dismissed
    public synchronized void showDialog(@NonNull EDialog eDialog, @Nullable Object... args) {
        DlgDetails dlgDetails = new DlgDetails(eDialog, args);

        if (dialogQueue.size() == 0)
            makeAndShowNextDialog(dlgDetails);
        else
            dialogQueue.add(dlgDetails);
    }

    /**
     * Should be called by every dialog in its onClose.
     * <br>If <tt>dialogQueue</tt> is not empty then it immediately shows next dialog waiting in the queue.
     */
    public synchronized void showNextDialog() {
        if (dialogQueue.isEmpty())
            dlgShowingNow = null;
        else {
            DlgDetails dlgDetails = dialogQueue.poll();
            dlgShowingNow = dlgDetails.eDialog;
            makeAndShowNextDialog(dlgDetails);
        }
    }

    private void makeAndShowNextDialog(DlgDetails dlgData) {
        fragmentActivity = appState.getCurrActivity();

        switch (dlgData.eDialog) {
            case DLG_CantCopyFromUnreadOrd:
                dlgCantCopyFromUnreadOrd();
                break;
            case DLG_AskRodo:
                dlgAskRodo(dlgData.popBool());
                break;
            case DLG_AskPhoneNo:
                dlgAskPhoneNo(dlgData.popBool());
                break;
            case DLG_InfoZeroCurrOrders:
                dlgInfoZeroCurrOrders();
                break;
            case DLG_AskGetGoogle:
                dlgAskGetGoogle(dlgData.popProblem());
                break;
            case DLG_InfoAuthStatus:
                dlgInfoAuthStatus(dlgData.popBool(), dlgData.popBool());
                break;
            case DLG_InfoServerStatus:
                dlgInfoServerStatus(dlgData.popProblemArr(), dlgData.popBool());
                break;
            case DLG_LocTrackerStart:
                dlgLocTrackerStart();
                break;
            case DLG_LocTrackerStop:
                dlgLocTrackerStop();
                break;
            case DLG_AskEnableTracking:
                dlgAskEnableTracking(dlgData.popString(), dlgData.popProblemArr(), dlgData.popBool());
                break;
            case DLG_AskEnableNetwork:
                dlgAskEnableNetwork(dlgData.popProblemArr());
                break;
            case DLG_AskEnableCamera:
                dlgAskEnableCamera(dlgData.popProblemArr());
                break;
            case DLG_AskEnableFiles:
                dlgAskEnableFiles(dlgData.popProblemArr());
                break;
            case DLG_AskEnableAuth:
                dlgAskEnableAuth(dlgData.popProblemArr(), dlgData.popBool());
                break;
            case DLG_AskPermission:
                dlgAskPermission(dlgData.popProblem());
                break;
            case DLG_AskDoNotExit:
                dlgAskDoNotExit();
                break;
            case DLG_AskExit:
                dlgAskExit();
                break;
        }
    }

    // <= extends OBSERVER () {
    //     Dequeue dlgQueue  // will keep incoming requests for showing dialog, dialog can be removed if no longer needed before was shown, next waits until the previous has been dismissed;
    //     string? dlgShowingNow  // will keep id of presently shown dialog, null if none;
    // }


    // CHOSEN DIALOG SHOWING METHODS
    // =============================================================================================
    private void dlgCantCopyFromUnreadOrd() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     "To be able to copy coords read the whole order first.";
        // BUT_Ok_dlgCantCopy () {
        //     THIS.dismissDialog;
        // }
    }

    private void dlgAskRodo(boolean hasPhone) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     (already implemented);
        // BUT_Rodo_accept () {
        //     MAIN_SERVICE.rodoAccepted;
        //     THIS.dismissDialog;
        // BUT_Exit_app_dlgRodo () {
        //     MAIN_SERVICE.rodoDenied;
        //     THIS.dismissDialog;
    }

    private void dlgAskPhoneNo(boolean hasPhone) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     (already implemented);
        //     if not hasPhone
        //         say: "The phone No is necessary for communication with SmartLoc server.";
        //     buttons: Ok, Exit app;
        //     else
        //         say "If you change the phone number you will have to call the office and ask them to enable registering your phone as new SmartLoc account."
        //     buttons: Ok, Cancel;
        // ::PICK_country_code () {
        // ::WRITE_number () {
        // BUT_Ok_dlgAskPhone () {
        //     MAIN_SERVICE.phoneSet (phoneTextView.value);
        //     THIS.dismissDialog;
        // BUT_Cancel_dlgAskPhone () {
        //     THIS.dismissDialog;
        // BUT_Exit_app_dlgAskPhone () {
        //     MAIN.exitAsk;
        //     THIS.dismissDialog;
    }

    private void dlgInfoZeroCurrOrders() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     say: "You have no current order.";
    }

    private void dlgAskGetGoogle(EProblem problem) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     say : problem.dialogTxt;
        //     switch problem
        //     case: GOOGLE_MISSING
        //         … set positive button text: "Install";
        //     case: GOOGLE_OFF
        //         … set positive button text: "Turn it on";
        // BUT_Install_|_Turn_it_on () {
        //     problem.fix;
        //     THIS.dismissDialog;
        // BUT_Exit_app_dlgAskGetGoogle () {
        //     MAIN.exitNoAsk;
        //     THIS.dismissDialog;
    }

    private void dlgInfoAuthStatus(boolean hasFireb, boolean hasPass) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     if hasFireb & hasPass
        //         say "Smartloc has successfully connected to the server.";
        //     … show FirebaseView GREEN;
        //     … show PasswordView GREEN;
        //     button: Ok;
        //     else
        //         say "Wait. Smartloc is establishing connection with the server.";
        //     … show FirebaseView: hasFireb ?  GREEN : RED;
        //     … show PasswordView: hasPass ?  GREEN : RED;
        //     … show "waiting" gif with moving circle etc;
        //     button: Exit app;
        // BUT_Ok_dlgInfoAuthStatus () {
        //     THIS.dismissDialog;
        // BUT_Exit_app_dlgInfoAuthStatus () {
        //     MAIN.exitNoAsk;
        //     THIS.dismissDialog;
    }

    private void dlgInfoServerStatus(@Nullable EProblem[] problems, boolean isLong) {
        if (problems == null)
            dialogFragFactory.info(fragmentActivity, "Server connection is ok");
        else if (!isLong)
            //         THIS.askFixProblems( "Server is unreachable. Please fix the following problems:",problems[]);
            //     else
            //         serverOutTime = now() - STORAGE.getTimeServerLost;
            //         THIS.askFixProblems("Server has been unrechable for [serverOutTime] hrs now. There may be undelivered msgs. To make sure you do not miss anything please fix the following problems:",problems[]);

            throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    private void dlgLocTrackerStart() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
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

    private void dlgLocTrackerStop() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        // ::PICK_spinner_LOCEND_dlgLocTrackerStop () {
        //     … set time of restart;
        // BUT_Stop_until_dlgLocTrackerStop () {
        //     MAIN_SERVICE.mainDisableTracking;
        //     MAIN_SERVICE.mainSetTrackingDelay (THIS.spinner.value);
        //     THIS.dismissDialog;
        // BUT_Cancel_dlgLocTrackerStop () {
        //     THIS.dismissDialog;
    }

    private void dlgAskEnableTracking(@NotNull String txt, @Nullable EProblem[] problems, boolean butStop) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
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
    }


    // =============================================================================================
    private void dlgAskEnableNetwork(EProblem[] problems) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     THIS.askFixProblems( null,"SmarLoc needs network to communicate with server but it is off because of the following problems:",problems[]);
    }

    private void dlgAskEnableCamera(EProblem[] problems) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     THIS.askFixProblems( null,"To add new photo now you must fix the following  problems:",problems[]);
    }

    private void dlgAskEnableFiles(EProblem[] problems) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     // THIS.askFixProblems( null,"To add photo from gallery now you must fix the following  problems:",problems[]);
    }

    private void dlgAskEnableAuth(EProblem[] problems, boolean hasFirebase) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     if hasFirebase
        //         THIS.askFixProblems( null,"Password needs to be received from server but to make it possible you must fix the following problems:",problems[]);
        //     else
        //         THIS.askFixProblems( null,"Firebase id (from Google) and password (from server) have to be obtained - to make it possible now ou must fix the following problems:",problems[]);
    }

    private void dlgAskPermission(EProblem permissionProblem) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     THIS.askFixProblems( null,permission.dialogTxt,problems[permission]);
    }


    // ============================================================================================
    private void askFixProblems(@Nullable String message,
                                @Nullable EProblem[] problems) {

        // TODO replace this whole method everywhere with ProblemList call

        //     if problems = null
        //     if txOk != null
        //         … show txOk;
        //     else
        //         MAIN.showProblemList (txProblem, problems);
        // }

        // // Fix () {
        //     // (… each PROBLEM_LIST_FRAG has Fix button);
        //     THIS.dismissDialog;
        // BUT_Cancel_askFixProblems () {
        //     THIS.dismissDialog;
    }


    // ----------------------------------------------------------------------------------------------
    private void dlgAskDoNotExit() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     … say: "You have order under way, you are obliged to keep SmartLoc runing. Do you oconfirm exit?";
        // BUT_Exit_dlgAskDoNotExit () {
        //     MAIN.exitNoAsk;
        //     THIS.dismissDialog;
        // BUT_Cancel_dlgAskDoNotExit () {
        //     THIS.dismissDialog;
    }

    private void dlgAskExit() {
//         throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//
//        DialogFragFactory exitDialog = dialogFragFactory.newInstance(
//                getStringRes(R.string.dialog_really_quit),
//                getStringRes(R.string.button_back),
//                getStringRes(R.string.button_quit_smartloc)
//        );
//
//        exitDialog.setPositiveButtonListener(v -> {
//            main.exitWithLocationSave(fragmentActivity);
//        });
//
//        exitDialog.show(fragmentActivity.getSupportFragmentManager(), "Smartloc_exit");

        dialogFragFactory.showDialog(fragmentActivity,
                "ASK_EXIT",
                getStringRes(R.string.dialog_really_quit),
                DialogParams.builder()
                        .txtCancel(getStringRes(R.string.button_back))
                        .txtYes(getStringRes(R.string.button_quit_smartloc))
                        .listenerYes((dialog, which) -> main.exitWithLocationSave(fragmentActivity))
                        .build()
        );
    }


    // OLD METHODS - REVIEW THEM
    // ==============================================================================================
    public void askTurnOnGps() {
//        DialogFragFactory fragment = dialogFragFactory.newInstance(
//                getStringRes(R.string.turn_on_gps),
//                getStringRes(R.string.turn_on_gps_no),
//                getStringRes(R.string.turn_on_gps_yes)
//        );
////        fragment.setCancelable(false);
////        fragment.setNegativeButtonListener(v -> fragment.dismiss());
//        fragment.setPositiveButtonListener(v -> {
//            fragment.dismiss();
//            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
//            fragmentActivity.startActivity(intent);
//        });
//        fragment.show(fragmentActivity.getSupportFragmentManager(), "GPS_FRAGMENT");

        DialogInterface.OnClickListener onClickListener = (dialog, which) -> {
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            fragmentActivity.startActivity(intent);
        };

        dialogFragFactory.showDialog(fragmentActivity,
                "ASK_TURN_ON_GPS",
                getStringRes(R.string.turn_on_gps),
                DialogParams.builder()
                        .txtCancel(getStringRes(R.string.turn_on_gps_no))
                        .txtYes(getStringRes(R.string.turn_on_gps_yes))
                        .listenerYes(onClickListener)
                        .build()
        );
    }


    /**
     * Method that is responsible for creating various kinds of dialogs describing locProviderNet errors.
     *
     * @param statusCode HTTP status code
     * @param response   Response from the server
     * @return New instance of DialogFragFactory
     * @author Dominik Kreński
     * @since 2019-02-15
     */
    public DialogFragFactory createNetworkErrorDialog(int statusCode, @Nullable String response) {

        Resources res = fragmentActivity.getResources();

//        String title =  getStringRes(R.string.error_title_network_default_err);

        String message = getStringRes(R.string.error_label_http_code) + ":   " + statusCode;
        message += "\n\n" + getStringRes(R.string.error_label_response_text) + ":   ";

        switch (statusCode) {
            case HttpURLConnection.HTTP_UNAUTHORIZED:
                message += getStringRes(R.string.error_title_authentication);
                break;
            case HttpURLConnection.HTTP_BAD_REQUEST:
                message += getStringRes(R.string.error_msg_authentication);
                break;
            case -1:
                message += getStringRes(R.string.error_msg_network_server_unreachable);
                break;
            default:
                message += getStringRes(R.string.error_msg_network_default);
        }
        if (response != null)
            message += getStringRes(R.string.error_label_msg_from_server) + ":   " + response;

        //        fragment.setCancelable(false);
        return dialogFragFactory.newInstance(
                message,
                null,
                getStringRes(R.string.button_ok));
    }


    public void showGpsDialog() {
        DialogFragFactory gpsDialog = dialogFragFactory.newInstance(
                getStringRes(R.string.gps_text_view_text),
                null,
                getStringRes(R.string.gps_ok_button_text)
        );

        gpsDialog.setPositiveButtonListener(v -> {
            gpsDialog.dismiss();

            Intent gpsIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            gpsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            main.startActivity(gpsIntent);
        });

        gpsDialog.show(fragmentActivity.getSupportFragmentManager(), TAG);
    }

    @NotNull
    private String getStringRes(int p) {
        return main.getResources().getString(p);
    }
}
