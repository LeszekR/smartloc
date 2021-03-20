package smartloc.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;
import static android.Manifest.permission.ACCESS_NETWORK_STATE;
import static android.Manifest.permission.INTERNET;
import static android.Manifest.permission.READ_PHONE_STATE;
import static android.Manifest.permission.READ_SMS;
import static android.Manifest.permission.SEND_SMS;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;


@Singleton
public class Dialogs {

    private final String TAG = getClass().getSimpleName();

    private final Main main;
    private final AppState appState;
    private final ReqsStorage reqsStorage;
    private final ProblemFixer problemFixer;

    private final ConcurrentLinkedQueue<DialogFrag> dialogQueue = new ConcurrentLinkedQueue<>();
    @Getter private DialogFrag dlgShowingNow;


    @Inject
    public Dialogs(
            @NonNull Main main,
            @NonNull AppState appState,
            @NotNull ReqsStorage reqsStorage,
            @NonNull ProblemFixer problemFixer) {

        this.main = main;
        this.appState = appState;
        this.reqsStorage = reqsStorage;
        this.problemFixer = problemFixer;
    }


    /**
     * Middle-stop between the call <tt>showFragment()</tt> and actual showing the dialog. This method
     * guards multithreaded access to <tt>Dialogs</tt> queueing dialog requests and showing
     * them one-after-another in FIFO.
     *
     * @param dialogFrag DialogFrag implementation to be shown
     */
    // TODO test when queue empty - getDialogDeque() returns empty
    // TODO test when queue empty - dialog is shown immediately
    // TODO test when queue NOT empty - getDialogDeque() returns its size
    // TODO test when queue NOT empty
    //  - dialog is NOT shown immediately
    //  - is shown when all previous dialogs have been shown and dismissed
    private void scheduleDialog(@NonNull DialogFrag dialogFrag) {
        if (isDialogQueueEmpty())
            dialogFrag.showDialog();
        else
            dialogQueue.add(dialogFrag);
    }

    /**
     * Should be called by every dialog in its onClose.
     * <br>If <tt>dialogQueue</tt> is not empty then it immediately shows next dialog waiting in the queue.
     */
    public synchronized void showNextDialog() {
        if (dialogQueue.isEmpty())
            dlgShowingNow = null;
        else {
            DialogFrag dialogFrag = dialogQueue.poll();
            dlgShowingNow = dialogFrag;
            dialogFrag.showDialog();
        }
    }


    // DIALOG SHOWING METHODS
    // =============================================================================================
    public synchronized void cantCopyFromUnreadOrd() {
        scheduleDialog(new a_DialogFrag_InfoMessage(main, appState, this,
                R.string.dialog_info_cant_copy_unread_order));
    }

    public synchronized void askRodo() {
        scheduleDialog(new a_DialogFrag_AskRodo(main, appState, this, reqsStorage));
    }

    public synchronized void askPhoneNo() {
        scheduleDialog(new DialogFrag_AskPhoneNo(main, appState, this, reqsStorage));
    }

    public synchronized void infoZeroCurrOrders() {
        scheduleDialog(new a_DialogFrag_InfoMessage(main, appState, this,
                R.string.dialog_info_zero_curr_orders));
    }

    public synchronized void askInstallGoogle() {
        scheduleDialog(askProblemSingleFix(
                EProblem.GOOGLE_MISSING,
                appState::isGoogleInstalled));
    }

    public synchronized void askTurnOnGoogle() {
        scheduleDialog(askProblemSingleFix(
                EProblem.GOOGLE_OFF,
                appState::isGoogleOn));
    }

    public synchronized void infoAuthStatus(boolean hasFireb, boolean hasPass) {
        scheduleDialog(new DialogFrag_InfoAuthStatus(main, appState, this));
    }

    public synchronized void infoServerStatus() {
        scheduleDialog(new DialogFrag_InfoServerStatus(main, appState, this));
    }

    public synchronized void locTrackerStart() {
        scheduleDialog(new DialogFrag_LocTrackerStart(main, appState, this));
    }

    public synchronized void locTrackerStop() {
        scheduleDialog(new DialogFrag_LocTrackerStop(main, appState, this));
    }

    public synchronized void askEnableTracking(@NotNull String txt, @Nullable ProblemArr problems, boolean butStop) {
        scheduleDialog(new DialogFrag_AskEnableTracking(main, appState, this));
    }


    // DIALOGS ASKING TO FIX PROBLEMS
    // =============================================================================================
    public synchronized void askEnableNetwork(@Nullable ProblemArr problems) {
        scheduleDialog(askProblemMultiFix(problems,
                R.string.dialog_problems_network,
                appState::checkForNetwork));
    }

    public synchronized void askEnableCamera(@Nullable ProblemArr problems) {
        scheduleDialog(askProblemMultiFix(problems,
                R.string.dialog_problems_camera,
                appState::checkForCamera));
    }

    public synchronized void askEnableFiles(@Nullable ProblemArr problems) {
        scheduleDialog(askProblemMultiFix(problems,
                R.string.dialog_problems_files,
                appState::checkForFiles));
    }

    public synchronized void askEnableAuth(@Nullable ProblemArr problems) {
        scheduleDialog(askProblemMultiFix(problems,
                R.string.dialog_problems_auth,
                appState::checkForAuth));
    }

    public synchronized void askPermission(@NotNull EProblem permissionProblem) {
//        scheduleDialog(askProblemSingleFix(permissionProblem,
//                appState::hasPermission (permissionProblem)));

        // TU PRZERWAŁEM - dokończyć dialog

        switch (permissionProblem) {
//    PERMISSION_CAMERA_OFF(
//    PERMISSION_FILES_OFF(
//    PERMISSION_NET_OFF(null, null, null),
//    PERMISSION_SMS_OFF(null, null, null),
//    PERMISSION_LOC_OFF(null, null, null),
            case EPro READ_PHONE_STATE:
                scheduleDialog(
                        askProblemSingleFix(permissionProblem, appState::hasPermission_READ_PHONE_STATE));
                break;
            case WRITE_EXTERNAL_STORAGE:
                scheduleDialog(
                        askProblemSingleFix(permissionProblem, appState::hasPermission_WRITE_EXTERNAL_STORAGE));
            case INTERNET:
                scheduleDialog(
                        askProblemSingleFix(permissionProblem, appState::hasPermission_INTERNET));
            case ACCESS_NETWORK_STATE:
                scheduleDialog(
                        askProblemSingleFix(permissionProblem, appState::hasPermission_ACCESS_NETWORK_STATE));
            case ACCESS_FINE_LOCATION:
                scheduleDialog(
                        askProblemSingleFix(permissionProblem, appState::hasPermission_ACCESS_FINE_LOCATION));
            case ACCESS_COARSE_LOCATION:
                scheduleDialog(
                        askProblemSingleFix(permissionProblem, appState::hasPermission_ACCESS_COARSE_LOCATION));
            case READ_SMS:
                scheduleDialog(
                        askProblemSingleFix(permissionProblem, appState::hasPermission_READ_SMS));
            case SEND_SMS:
                scheduleDialog(
                        askProblemSingleFix(permissionProblem, appState::hasPermission_SEND_SMS));
        }
    }

    // TODO dodać notę prawną oraz PrivacyPolicy do przeczytania w telefonie - uzupełnią RODO

    public synchronized void askPermissionsAll(ProblemArr permissionProblems) {
        scheduleDialog(new DialogFrag_AskPermissionsAll(main, appState, this));
    }

    public synchronized void askDoExit() {
        scheduleDialog(new a_DialogFrag_AskDoExit(main, appState, this));
    }

    public synchronized void askDoNotExit() {
        scheduleDialog(new a_DialogFrag_AskDoNotExit(main, appState, this));
    }


    // ============================================================================================

    /**
     * Can be called by <tt>Dialogs</tt> :
     * <ul>
     *     <li>immediately - when <tt>dialogQueue</tt> is empty; in such a case
     *     {@link DialogFrag_ProblemMultiFix}, will show not-null {@link EProblem} list
     *     passed here,</li>
     *     <li>with some delay - when the <tt>dialogQueue</tt> is not empty; in such a case
     *     <tt>null problems</tt> will be passed here and {@link DialogFrag_ProblemMultiFix} will check
     *     again before showing the list of problems, and will either show current list of problems
     *     or not show at all if the list is empty
     *     by then</li>.
     * </ul>
     *
     * @param problems {@link EProblem}s found by object calling <tt>Dialogs.askEnableAuth()</tt>;
     *                 <tt>null</tt> if this <tt>dialogQueue</tt> is not empty
     */
    private DialogFrag_ProblemMultiFix askProblemMultiFix(
            @Nullable ProblemArr problems,
            int messageId,
            @NotNull Callable<ProblemArr> checkProblemsCall) {

        // TODO replace this whole method everywhere with ProblemList call

        if (!isDialogQueueEmpty())
            problems = null;

        return new DialogFrag_ProblemMultiFix(
                main, appState, this, problemFixer,
                problems, messageId, checkProblemsCall);
    }

    /**
     * Can be called by <tt>Dialogs</tt> :
     * <ul>
     *     <li>immediately - when <tt>dialogQueue</tt> is empty; in such a case
     *     {@link DialogFrag_ProblemSingleFix}, will ask for fixing {@link EProblem} passed here
     *     right away,</li>
     *     <li>with some delay - when the <tt>dialogQueue</tt> is not empty; in such a case
     *     <tt>{@link DialogFrag_ProblemSingleFix#checkBeforeShow}=true</tt> will be passed here ,
     *     <tt>DialogFrag_ProblemSingleFix</tt> will check again before asking for fixing the
     *     problem, and will not show if the problem has been fixed by then.</li>.
     * </ul>
     */
    private DialogFrag_ProblemSingleFix askProblemSingleFix(
            @Nullable EProblem problem,
            @NotNull Callable<Boolean> isProblemFixedCall) {

        return new DialogFrag_ProblemSingleFix(
                main, appState, this,
                problemFixer, problem,
                isProblemFixedCall,
                !isDialogQueueEmpty());
    }

    private boolean isDialogQueueEmpty() {
        return dialogQueue.size() == 0;
    }


    // OLD METHODS - REVIEW THEM
    // ==============================================================================================
//    public synchronized void showTurnOnGps() {
//        scheduleDialog(TurnOnGps);
//    }
//
//    private void askTurnOnGps() {
//        DialogInterface.OnClickListener onClickListener = (dialog, which) -> {
//            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            main.startActivity(intent);
//        };
//
//        dialogFragFactory.showDialog(fragmentActivity,
//                "ASK_TURN_ON_GPS",
//                getString(R.string.turn_on_gps),
//                DialogParams.builder()
//                        .txtCancel(getString(R.string.turn_on_gps_no))
//                        .txtYes(getString(R.string.turn_on_gps_yes))
//                        .listenerYes(onClickListener)
//                        .build()
//        );
//    }


//    /**
//     * Method that is responsible for creating various kinds of dialogs describing locProviderNet errors.
//     *
//     * @param statusCode HTTP status code
//     * @param response   Response from the server
//     * @return New instance of DialogFragFactory
//     * @author Dominik Kreński
//     * @since 2019-02-15
//     */
//
//    public void showNetworkErrorDialog(int statusCode, @Nullable String response) {
//
//        //        String title =  getString(R.string.error_title_network_default_err);
//
//        String message = getString(R.string.error_label_http_code) + ":   " + statusCode;
//        message += "\n\n" + getString(R.string.error_label_response_text) + ":   ";
//
//        switch (statusCode) {
//            case HttpURLConnection.HTTP_UNAUTHORIZED:
//                message += getString(R.string.error_title_authentication);
//                break;
//            case HttpURLConnection.HTTP_BAD_REQUEST:
//                message += getString(R.string.error_msg_authentication);
//                break;
//            case -1:
//                message += getString(R.string.error_msg_network_server_unreachable);
//                break;
//            default:
//                message += getString(R.string.error_msg_network_default);
//        }
//        if (response != null)
//            message += getString(R.string.error_label_msg_from_server) + ":   " + response;
//
////        networkErrorDialog.setPositiveButtonListener(v -> networkErrorDialog.dismiss());
////        networkErrorDialog.show(((BaseActivity) activity).getSupportFragmentManager(),
////                "NETWORK_ERROR_DIALOG");
////
////        return dialogFragFactory.newInstance(
////                message,
////                null,
////                getString(R.string.button_ok));
//
//        dialogFragFactory.scheduleDialog(
//                fragmentActivity,
//                "NETWORK_ERROR_DIALOG",
//                message,
//                DialogParams.builder()
//                        .txtYes(getString(R.string.button_ok))
//                        .build());
//    }


//    public void showGpsDialog() {
//        DialogFragFactory gpsDialog = dialogFragFactory.newInstance(
//                getString(R.string.gps_text_view_text),
//                null,
//                getString(R.string.gps_ok_button_text)
//        );
//
//        gpsDialog.setPositiveButtonListener(v -> {
//            gpsDialog.dismiss();
//            Intent gpsIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
//            gpsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            main.startActivity(gpsIntent);
//        });
//
//        gpsDialog.show(fragmentActivity.getSupportFragmentManager(), TAG);
//    }
}
