package smartloc.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Consumer;
import lombok.Getter;
import smartloc.features.tracking.controller.LocActivator;
import smartloc.features.tracking.controller.TrackingAutoActivator;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.utils.UtilsTime;
import smartloc.info.infoForPhoneUser.controller.Info;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;


@Singleton
public class Dialogs {

    private final String TAG = getClass().getSimpleName();

    private final Main main;
    private final AppState appState;
    private final UtilsTime utilsTime;
    private final ReqsStorage reqsStorage;
    private final ProblemFixer problemFixer;
    protected final EventReport eventReport;
    protected final LocActivator locActivator;
    protected final TrackingAutoActivator trackingAutoActivator;

    private final ConcurrentLinkedQueue<DialogFrag> dialogQueue = new ConcurrentLinkedQueue<>();

    @Getter private DialogFrag dialogShowingNow;

    // TODO dodać notę prawną? oraz PrivacyPolicy? do przeczytania w telefonie - uzupełnią RODO
    //  (notuję byle gdzie, żeby nie zapomnieć - to nie ma związku z Dialogs)


    @Inject
    public Dialogs(
            @NonNull Main main,
            @NonNull AppState appState,
            @NonNull UtilsTime utilsTime,
            @NotNull ReqsStorage reqsStorage,
            @NonNull ProblemFixer problemFixer,
            @NonNull EventReport eventReport,
            @NonNull LocActivator locActivator,
            @NonNull TrackingAutoActivator trackingAutoActivator) {

        this.main = main;
        this.appState = appState;
        this.utilsTime = utilsTime;
        this.reqsStorage = reqsStorage;
        this.problemFixer = problemFixer;
        this.eventReport = eventReport;
        this.locActivator = locActivator;
        this.trackingAutoActivator = trackingAutoActivator;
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
    private void scheduleDialog(@NonNull DialogFrag dialogFrag, boolean highPriority) {
         if (isScheduledAlready(dialogFrag))
            return;

        if (isDialogQueueEmpty()) {
            dialogShowingNow = dialogFrag;
            dialogFrag.showDialog();

        } else if (highPriority) {
            ArrayDeque<DialogFrag> deque = new ArrayDeque<>(dialogQueue);
            dialogQueue.clear();
            dialogQueue.add(dialogFrag);
            dialogQueue.addAll(deque);

        } else
            dialogQueue.add(dialogFrag);
    }

    private boolean isScheduledAlready(@NonNull DialogFrag dialogFrag) {
        for (DialogFrag dialog : dialogQueue)
            if (dialog.getClass() == dialogFrag.getClass())
                return true;
        return false;
    }

    private void scheduleDialogLast(@NonNull DialogFrag dialogFrag) {
        scheduleDialog(dialogFrag, false);
    }

    private void scheduleDialogFirst(@NonNull DialogFrag dialogFrag) {
        scheduleDialog(dialogFrag, true);
    }

    /**
     * When {@link Info} needs to stop previously scheduled dialog. If such dialog is not found
     * then it will not affect <tt>dialogQueue</tt>.
     * @param dialogClass class of dialog that no longer needs to be shown
     */
    public void dropDialog(Class<?> dialogClass) {
        for (DialogFrag dialog : dialogQueue)
            if (dialog.getClass() == dialogClass)
                dialogQueue.remove(dialog);
    }

    /**
     * If <tt>dialogQueue</tt> is not empty then it immediately shows next dialog waiting in the queue.
     * <br><br>
     * Should be called by every dialog in its <tt>onDismiss()</tt> or in case it will not show because
     * its problem(s) has been fixed - in {@link DialogFrag#showDialog()}.
     * <br>
     *
     * @see a_DialogFrag_AskProblemMultiFix#a_DialogFrag_AskProblemMultiFix(Main, AppState, Dialogs, ProblemFixer, Consumer, Callable, int, int, ProblemArr)
     * @see a_DialogFrag_AskProblemSingleFix#a_DialogFrag_AskProblemSingleFix(Main, AppState, Dialogs, ProblemFixer, EProblem, Callable, boolean)
     */
    public synchronized void showNextDialog() {
        if (dialogQueue.isEmpty())
            dialogShowingNow = null;
        else {
            DialogFrag dialogFrag = dialogQueue.poll();
            dialogShowingNow = dialogFrag;
            dialogFrag.showDialog();
        }
    }


    // INFO DIALOGS
    // =============================================================================================
    public synchronized void cantCopyFromUnreadOrd() {
        scheduleDialogLast(new a_DialogFrag_InfoMessage(main, appState, this,
                R.string.dialog_info_cant_copy_unread_order));
    }

    public synchronized void infoZeroCurrOrders() {
        scheduleDialogLast(new a_DialogFrag_InfoMessage(main, appState, this,
                R.string.dialog_info_zero_curr_orders));
    }

    public synchronized void showAuthProgres() {
        scheduleDialogLast(new a_DialogFrag_ProgressAuth(main, appState, this));
    }

    public synchronized void infoServerStatus(@Nullable ProblemArr problems) {
        scheduleDialogLast(new a_DialogFrag_InfoServerStatus(main, appState, this,
                problemFixer, problems, reqsStorage, utilsTime));
    }


    // TRACKING DIALOGS
    // =============================================================================================
    public synchronized void locTrackerStart() {
        scheduleDialogLast(new a_DialogFrag_LocTrackerStart(main, appState, this,
                eventReport, locActivator, trackingAutoActivator));
    }

    public synchronized void locTrackerStop() {
        scheduleDialogLast(new a_DialogFrag_LocTrackerStop(main, appState, this,
                eventReport, locActivator, trackingAutoActivator));
    }

    public synchronized void askEnableTracking(@NotNull String txt, @Nullable ProblemArr problems, boolean butStop) {
        scheduleDialogLast(new DialogFrag_AskEnableTracking(main, appState, this));
    }


    // DIALOGS ASKING FOR DECISION OR PROBLEMS FIX
    // =============================================================================================
    public synchronized void askRodo() {
        scheduleDialogLast(new a_DialogFrag_AskRodo(main, appState, this,
                reqsStorage));
    }

    public synchronized void askPhoneNo() {
        scheduleDialogLast(new a_DialogFrag_AskPhoneNo(main, appState, this,
                reqsStorage));
        // TODO after PHONE-NO first-time save | change saved-No to new number => immediately call AuthChecker
        //  to get new Firebase and password. Do NOT rely on MainLoop.checkRequirements() with this
        //  since that may not be called in a minute or so while we need to establish new auth IMMEDIATELY
    }

    public synchronized void askInstallGoogle() {
        scheduleProblemSingleFix(
                EProblem.GOOGLE_MISSING,
                appState::isGoogleInstalled);
    }

    public synchronized void askTurnOnGoogle() {
        scheduleProblemSingleFix(
                EProblem.GOOGLE_OFF,
                appState::isGoogleOn);
    }

    public synchronized void askEnableNetwork(@Nullable ProblemArr problems) {
        scheduleProblemMultiFix(problems,
                R.string.dialog_problems_network,
                R.string.dialog_problems_network_ok,
                this::askEnableNetwork,
                appState::checkForNetwork);
    }

    public synchronized void askEnableCamera(@Nullable ProblemArr problems) {
        scheduleProblemMultiFix(problems,
                R.string.dialog_problems_camera,
                R.string.dialog_problems_camera_ok,
                this::askEnableCamera,
                appState::checkForCamera);
    }

    public synchronized void askEnableGallery(@Nullable ProblemArr problems) {
        scheduleProblemMultiFix(problems,
                R.string.dialog_problems_files,
                R.string.dialog_problems_files_ok,
                this::askEnableGallery,
                appState::checkForFiles);
    }

    public synchronized void askEnableAuth(@Nullable ProblemArr problems) {
        scheduleProblemMultiFix(problems,
                R.string.dialog_problems_auth,
                R.string.dialog_problems_auth_ok,
                this::askEnableAuth,
                appState::checkForAuth);
    }

    public synchronized void askPermissionsAll() {
        scheduleProblemSingleFix(
                PERMISSIONS_ANY_OFF,
                appState::hasPermissionsAll);
    }

    public synchronized void askDoExit() {
        scheduleDialogLast(new a_DialogFrag_AskDoExit(main, appState, this));
    }

    public synchronized void askDoNotExit() {
        scheduleDialogLast(new a_DialogFrag_AskDoNotExit(main, appState, this));
    }


    /**
     * Can be called by <tt>Dialogs</tt> :
     * <ul>
     *     <li>immediately - when <tt>dialogQueue</tt> is empty; in such a case
     *     {@link a_DialogFrag_AskProblemMultiFix}, will show not-null {@link EProblem} list
     *     passed here,</li>
     *     <li>with some delay - when the <tt>dialogQueue</tt> is not empty; in such a case
     *     <tt>null problems</tt> will be passed here and {@link a_DialogFrag_AskProblemMultiFix} will check
     *     again before showing the list of problems, and will either show current list of problems
     *     or not show at all if the list is empty
     *     by then.</li>
     * </ul>
     *
     * @param problems {@link EProblem}s found by object calling <tt>Dialogs.askEnableAuth()</tt>;
     *                 <tt>null</tt> if this <tt>dialogQueue</tt> is not empty
     *                 <br><br>
     * @see a_DialogFrag_AskProblemMultiFix#a_DialogFrag_AskProblemMultiFix(Main, AppState, Dialogs, ProblemFixer, Consumer, Callable, int, int, ProblemArr)
     */
    private void scheduleProblemMultiFix(
            @Nullable ProblemArr problems,
            int messageFixProblemsId,
            int messageAllFixedId,
            @NotNull Consumer<ProblemArr> parentDialogCall,
            @NotNull Callable<ProblemArr> checkProblemsCall) {

        if (!isDialogQueueEmpty())
            problems = null;

        scheduleDialogLast(new a_DialogFrag_AskProblemMultiFix(
                main, appState, this, problemFixer,
                parentDialogCall, checkProblemsCall,
                messageFixProblemsId, messageAllFixedId,
                problems
        ));
    }

    /**
     * Can be called by <tt>Dialogs</tt> :
     * <ul>
     *     <li>immediately - when <tt>dialogQueue</tt> is empty; in such a case
     *     {@link a_DialogFrag_AskProblemSingleFix}, will ask for fixing {@link EProblem} passed here
     *     right away,</li>
     *     <li>with some delay - when the <tt>dialogQueue</tt> is not empty; in such a case
     *     <tt>{@link a_DialogFrag_AskProblemSingleFix#checkBeforeShow}=true</tt> will be passed here ,
     *     <tt>a_DialogFrag_AskProblemSingleFix</tt> will check if the problem still persists before
     *     asking the user for fixing it, and will not show if the problem has been fixed by then.</li>.
     * </ul>
     *
     * @see a_DialogFrag_AskProblemSingleFix#a_DialogFrag_AskProblemSingleFix(Main, AppState, Dialogs, ProblemFixer, EProblem, Callable, boolean)
     */
    private void scheduleProblemSingleFix(
            @NotNull EProblem problem,
            @NotNull Callable<Boolean> isProblemFixedCall) {

        scheduleDialogLast(new a_DialogFrag_AskProblemSingleFix(
                main, appState, this, problemFixer,
                problem, isProblemFixedCall, !isDialogQueueEmpty()
        ));
    }

    private boolean isDialogQueueEmpty() {
        return dialogQueue.size() == 0;
    }


    // OLD METHODS - REVIEW THEM
    // ==============================================================================================
//    public synchronized void showTurnOnGps() {
//        scheduleDialogLast(TurnOnGps);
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
//        dialogFragFactory.scheduleDialogLast(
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
