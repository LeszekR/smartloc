//package smartloc.info.infoForPhoneUser.view.dialogs;
//
//import org.jetbrains.annotations.NotNull;
//
//import java.util.concurrent.ConcurrentLinkedQueue;
//
//import javax.inject.Inject;
//import javax.inject.Singleton;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import lombok.Getter;
//import smartloc.exceptions.EProdException;
//import smartloc.exceptions.MException;
//import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
//import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
//import smartloc.main.controller.main.AppState;
//import smartloc.main.controller.main.Main;
//import smartloc.truckPhone.R;
//
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askDoNotExit;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askEnableAuth;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askEnableCamera;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askEnableFiles;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askEnableNetwork;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askEnableTracking;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askDoExit;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askGetGoogle;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askPermission;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askPermissionsAll;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askPhoneNo;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.askRodo;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.cantCopyFromUnreadOrd;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.infoAuthStatus;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.infoServerStatus;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.infoZeroCurrOrders;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.locTrackerStart;
//import static smartloc.info.infoForPhoneUser.view.dialogs.Dialogs.EDialog.locTrackerStop;
//
//
//@Singleton
//public class Dialogs2 {
//
//    private final String TAG = getClass().getSimpleName();
//
//    private final Main main;
//    private final AppState appState;
//    private final DialogFragFactory dialogFragFactory;
//    private final ProblemFixer problemFixer;
//
//    private final ConcurrentLinkedQueue<DlgDetails> dialogQueue = new ConcurrentLinkedQueue<>();
//    @Getter private EDialog dlgShowingNow;
//
//
//    @Inject
//    public Dialogs2(
//            @NonNull Main main,
//            @NonNull AppState appState,
//            @NonNull DialogFragFactory dialogFragFactory,
//            @NonNull ProblemFixer problemFixer) {
//
//        this.main = main;
//        this.appState = appState;
//        this.dialogFragFactory = dialogFragFactory;
//        this.problemFixer = problemFixer;
//    }
//
//    public enum EDialog {
//        cantCopyFromUnreadOrd,
//        askRodo,
//        askPhoneNo,
//        infoZeroCurrOrders,
//        askGetGoogle,
//        infoAuthStatus,
//        infoServerStatus,
//        locTrackerStart,
//        locTrackerStop,
//        askEnableTracking,
//        askEnableNetwork,
//        askEnableCamera,
//        askEnableFiles,
//        askEnableAuth,
//        askPermission,
//        askPermissionsAll,
//        askDoNotExit,
//        askDoExit
//    }
//
//    /**
//     * Middle-stop between the call <tt>showFragment()</tt> and actual showing the dialog. This method
//     * guards multithreaded access to <tt>Dialogs</tt> queueing dialog requests and showing
//     * them one-after-another in FIFO.
//     *
//     * @param eDialog enum identifying the requested dialog
//     * @param args    optional args required to show given dialog, Nullable, the args types and quantity
//     *                must exactly match requirements of give dialog
//     */
//    // TODO test when queue empty - getDialogDeque() returns empty
//    // TODO test when queue empty - dialog is shown immediately
//    // TODO test when queue NOT empty - getDialogDeque() returns its size
//    // TODO test when queue NOT empty
//    //  - dialog is NOT shown immediately
//    //  - is shown when all previous dialogs have been shown and dismissed
//    private void scheduleDialog(@NonNull EDialog eDialog, @Nullable Object... args) {
//        DlgDetails dlgDetails = new DlgDetails(eDialog, args);
//
//        if (dialogQueue.size() == 0)
//            makeAndShowNextDialog(dlgDetails);
//        else
//            dialogQueue.add(dlgDetails);
//    }
//
//    /**
//     * Should be called by every dialog in its onClose.
//     * <br>If <tt>dialogQueue</tt> is not empty then it immediately shows next dialog waiting in the queue.
//     */
//    public synchronized void showNextDialog() {
//        if (dialogQueue.isEmpty())
//            dlgShowingNow = null;
//        else {
//            DlgDetails dlgDetails = dialogQueue.poll();
//            dlgShowingNow = dlgDetails.eDialog;
//            makeAndShowNextDialog(dlgDetails);
//        }
//    }
//
//    private void makeAndShowNextDialog(DlgDetails dlgData) {
//        switch (dlgData.eDialog) {
//            case cantCopyFromUnreadOrd:
//                dlgCantCopyFromUnreadOrd();
//                break;
//            case askRodo:
//                dlgAskRodo(dlgData.popBool());
//                break;
//            case askPhoneNo:
//                dlgAskPhoneNo(dlgData.popBool());
//                break;
//            case infoZeroCurrOrders:
//                dlgInfoZeroCurrOrders();
//                break;
//            case askGetGoogle:
//                dlgAskGetGoogle(dlgData.popProblem());
//                break;
//            case infoAuthStatus:
//                dlgInfoAuthStatus(dlgData.popBool(), dlgData.popBool());
//                break;
//            case infoServerStatus:
//                dlgInfoServerStatus(dlgData.popProblemArr(), dlgData.popBool());
//                break;
//            case locTrackerStart:
//                dlgLocTrackerStart();
//                break;
//            case locTrackerStop:
//                dlgLocTrackerStop();
//                break;
//            case askEnableTracking:
//                dlgAskEnableTracking(dlgData.popString(), dlgData.popProblemArr(), dlgData.popBool());
//                break;
//            case askEnableNetwork:
//                dlgAskEnableNetwork(dlgData.popProblemArr());
//                break;
//            case askEnableCamera:
//                dlgAskEnableCamera(dlgData.popProblemArr());
//                break;
//            case askEnableFiles:
//                dlgAskEnableFiles(dlgData.popProblemArr());
//                break;
//            case askEnableAuth:
//                dlgAskEnableAuth(dlgData.popProblemArr(), dlgData.popBool());
//                break;
//            case askPermission:
//                dlgAskPermission(dlgData.popProblem());
//                break;
//            case askPermissionsAll:
//                dlgAskPermissionsAll(dlgData.popProblemArr());
//                break;
//            case askDoNotExit:
//                dlgAskDoNotExit();
//                break;
//            case askDoExit:
//                dlgAskExit();
//                break;
//        }
//    }
//
//
//    // DIALOG SHOWING METHODS
//    // =============================================================================================
//    public synchronized void cantCopyFromUnreadOrd() {
//        scheduleDialog(cantCopyFromUnreadOrd);
//    }
//
//    private void dlgCantCopyFromUnreadOrd() {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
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
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askRodo(boolean hasPhone) {
//        scheduleDialog(askRodo, hasPhone);
//    }
//
//    private void dlgAskRodo(boolean hasPhone) {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     (already implemented);
//        // BUT_Rodo_accept () {
//        //     MAIN_SERVICE.rodoAccepted;
//        //     THIS.dismissDialog;
//        // BUT_Exit_app_dlgRodo () {
//        //     MAIN_SERVICE.rodoDenied;
//        //     THIS.dismissDialog;
//
//        //        DialogFragFactory fragment = dialogFragm.newInstance(
//        //                getResources().getString(R.string.rodo_notification_message),
//        //                getResources().getString(R.string.buton_back_to_rodo),
//        //                getResources().getString(R.string.button_quit_smartloc)
//        //        );
//        //
//        ////        fragment.setCancelable(false);
//        ////        fragment.setNegativeButtonListener((v) -> {
//        ////            Log.d(LOG_TAG, "RODO notification Back clicked");
//        ////            fragment.dismiss();
//        ////        });
//        //
//        //        fragment.setPositiveButtonListener((v) -> {
//        //            Log.d(LOG_TAG, "RODO notification Quit SmartLoc clicked");
//        //            fragment.dismiss();
//        //            sendResponse(false);
//        //            DlgAskRodoActv.this.finish();
//        ////            Util.exitWithLocationSave();
//        //        });
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askPhoneNo(boolean hasPhone) {
//        scheduleDialog(askPhoneNo, hasPhone);
//    }
//
//    private void dlgAskPhoneNo(boolean hasPhone) {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     (already implemented);
//        //     if not hasPhone
//        //         say: "The phone No is necessary for communication with SmartLoc server.";
//        //     buttons: Ok, Exit app;
//        //     else
//        //         say "If you change the phone number you will have to call the office and ask them to enable registering your phone as new SmartLoc account."
//        //     buttons: Ok, Cancel;
//        // ::PICK_country_code () {
//        // ::WRITE_number () {
//        // BUT_Ok_dlgAskPhone () {
//        //     MAIN_SERVICE.phoneSet (phoneTextView.value);
//        //     THIS.dismissDialog;
//        // BUT_Cancel_dlgAskPhone () {
//        //     THIS.dismissDialog;
//        // BUT_Exit_app_dlgAskPhone () {
//        //     MAIN.exitAsk;
//        //     THIS.dismissDialog;
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void infoZeroCurrOrders() {
//        scheduleDialog(infoZeroCurrOrders);
//    }
//
//    private void dlgInfoZeroCurrOrders() {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     say: "You have no current order.";
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askGetGoogle(EProblem problem) {
//        scheduleDialog(askGetGoogle, problem);
//    }
//
//    private void dlgAskGetGoogle(EProblem problem) {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     say : problem.dialogTxt;
//        //     switch problem
//        //     case: GOOGLE_MISSING
//        //         … set positive button text: "Install";
//        //     case: GOOGLE_OFF
//        //         … set positive button text: "Turn it on";
//        // BUT_Install_|_Turn_it_on () {
//        //     problem.fix;
//        //     THIS.dismissDialog;
//        // BUT_Exit_app_dlgAskGetGoogle () {
//        //     MAIN.exitNoAsk;
//        //     THIS.dismissDialog;
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void infoAuthStatus(boolean hasFireb, boolean hasPass) {
//        scheduleDialog(infoAuthStatus, hasFireb, hasPass);
//    }
//
//    private void dlgInfoAuthStatus(boolean hasFireb, boolean hasPass) {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     if hasFireb & hasPass
//        //         say "Smartloc has successfully connected to the server.";
//        //     … show FirebaseView GREEN;
//        //     … show PasswordView GREEN;
//        //     button: Ok;
//        //     else
//        //         say "Wait. Smartloc is establishing connection with the server.";
//        //     … show FirebaseView: hasFireb ?  GREEN : RED;
//        //     … show PasswordView: hasPass ?  GREEN : RED;
//        //     … show "waiting" gif with moving circle etc;
//        //     button: Exit app;
//        // BUT_Ok_dlgInfoAuthStatus () {
//        //     THIS.dismissDialog;
//        // BUT_Exit_app_dlgInfoAuthStatus () {
//        //     MAIN.exitNoAsk;
//        //     THIS.dismissDialog;
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void infoServerStatus(@Nullable EProblem[] problems, boolean isLong) {
//        scheduleDialog(infoServerStatus, problems, isLong);
//    }
//
//    private void dlgInfoServerStatus(@Nullable EProblem[] problems, boolean isLong) {
//        if (problems == null)
//            dialogFragFactory.info("Server connection is ok");
//        else if (!isLong)
//            //         THIS.askFixProblems( "Server is unreachable. Please fix the following problems:",problems[]);
//            //     else
//            //         serverOutTime = now() - STORAGE.getTimeServerLost;
//            //         THIS.askFixProblems("Server has been unrechable for [serverOutTime] hrs now. There may be undelivered msgs. To make sure you do not miss anything please fix the following problems:",problems[]);
//
//            throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void locTrackerStart() {
//        scheduleDialog(locTrackerStart);
//    }
//
//    private void dlgLocTrackerStart() {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        // ::PICK_spinner_LOCSTSART_dlgLocTrackerStart () {
//        //     … set time of restart;
//        // BUT_Start_now_dlgLocTrackerStart () {
//        //     MAIN_SERVICE.mainEnableTracking;
//        //     THIS.dismissDialog;
//        // BUT_Start_later_dlgLocTrackerStart () {
//        //     MAIN_SERVICE.mainSetTrackingDelay (THIS.spinner.value);
//        //     THIS.dismissDialog;
//        // BUT_Cancel_dlgLocTrackerStart () {
//        //     THIS.dismissDialog;
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void locTrackerStop() {
//        scheduleDialog(locTrackerStop);
//    }
//
//    private void dlgLocTrackerStop() {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        // ::PICK_spinner_LOCEND_dlgLocTrackerStop () {
//        //     … set time of restart;
//        // BUT_Stop_until_dlgLocTrackerStop () {
//        //     MAIN_SERVICE.mainDisableTracking;
//        //     MAIN_SERVICE.mainSetTrackingDelay (THIS.spinner.value);
//        //     THIS.dismissDialog;
//        // BUT_Cancel_dlgLocTrackerStop () {
//        //     THIS.dismissDialog;
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askEnableTracking(@NotNull String txt, @Nullable EProblem[] problems, boolean butStop) {
//        scheduleDialog(askEnableTracking, txt, problems, butStop);
//    }
//
//    private void dlgAskEnableTracking(@NotNull String txt, @Nullable EProblem[] problems, boolean withButStop) {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     if butStop
//        //         ... add button Stop tracking to existing implementation …;
//        //     … initially set button text: "Cancel"\;
//        //     MAIN.showProblemList (txt, problems);
//        // // Fix () {
//        //     // (… each PROBLEM_LIST_FRAG has Fix button);
//        // if … all problems are solved … () {
//        //     … say: "Tracking can be turned on now.";
//        //     … change button text from Cancel to Ok;
//        //     THIS.dismissDialog;
//        // BUT_Stop_tracking () {
//        //     MAIN.showLocStopDlg;
//        //     THIS.dismissDialog;
//        //     // … come back here if INFO.askLocTrackerStart.cancel;
//        // BUT_Cancel_/_Ok_dlgAskEnableTracking () {
//        //     THIS.dismissDialog;
//
////        DialogFragFactory dialogFragFactory = dialogFragFactory.newInstance(
////                getResources().getString(R.string.dialog_tracking_on_prompt),
////                getResources().getString(R.string.button_no),
////                getResources().getString(R.string.button_yes));
////        dialogFragFactory.setPositiveButtonListener(v -> {
////                    trackingAutoActivator.disable();
////                    locActivator.enableTracking(null);
////                    dialogFragFactory.dismiss();
////                }
////        );
////        dialogFragFactory.setCancelable(true);
//////            dialogFragFactory.setNegativeButtonListener(v -> dialogFragFactory.dismiss());
////        dialogFragFactory.show(getSupportFragmentManager(), DIALOG_TURN_TRACKING_ON_TAG);
//
//    }
//
//
//    // DIALOGS ASKING TO FIX PROBLEMS
//    // =============================================================================================
//    public synchronized void askEnableNetwork(EProblem[] problems) {
//        scheduleDialog(askEnableNetwork, problems);
//    }
//
//    private void dlgAskEnableNetwork(EProblem[] problems) {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     THIS.askFixProblems( null,"SmarLoc needs network to communicate with server but it is off because of the following problems:",problems[]);
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askEnableCamera(EProblem[] problems) {
//        scheduleDialog(askEnableCamera, problems);
//    }
//
//    private void dlgAskEnableCamera(EProblem[] problems) {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     THIS.askFixProblems( null,"To add new photo now you must fix the following  problems:",problems[]);
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askEnableFiles(EProblem[] problems) {
//        scheduleDialog(askEnableFiles, problems);
//    }
//
//    private void dlgAskEnableFiles(EProblem[] problems) {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     // THIS.askFixProblems( null,"To add photo from gallery now you must fix the following  problems:",problems[]);
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askEnableAuth(EProblem[] problems, boolean hasFirebase) {
//        scheduleDialog(askEnableAuth, problems, hasFirebase);
//    }
//
//    private void dlgAskEnableAuth(EProblem[] problems, boolean hasFirebase) {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     if hasFirebase
//        //         THIS.askFixProblems( null,"Password needs to be received from server but to make it possible you must fix the following problems:",problems[]);
//        //     else
//        //         THIS.askFixProblems( null,"Firebase id (from Google) and password (from server) have to be obtained - to make it possible now ou must fix the following problems:",problems[]);
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askPermission(EProblem permissionProblem) {
//        scheduleDialog(askPermission, permissionProblem);
//    }
//
//    private void dlgAskPermission(EProblem permissionProblem) {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askPermissionsAll(EProblem[] permissionProblems) {
//        scheduleDialog(askPermissionsAll, permissionProblems);
//    }
//
//    private void dlgAskPermissionsAll(EProblem[] permissionProblems) {
//        //     THIS.askFixProblems(permissionProblem.dialogTxt, problems[permissionProblem]);
//
//        if (!appState.anyDontAskAgain()) {
//            throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//            //            dialogFragment = dialogFragm.newInstance(
////                    getResources().getString(R.string.permissions_explanation_dialog_message),
////                    getResources().getString(R.string.button_quit_smartloc),
////                    getResources().getString(R.string.permissions_explanation_dialog_positive_button_text)
////            );
////            dialogFragment.setPositiveButtonListener(v -> {
////                permissions.grantPermissions(activity, permissions.getMissingPermissions());
////                dialogFragment.dismiss();
////            });
////            dialogFragment.setNegativeButtonListener(v -> exitWithLocationSave(dialogFragment.getActivity()));
////
//////            dialogFragment.setCancelable(false);
////            dialogFragment.show(baseActivity.getSupportFragmentManager(), DIALOG_TAG);
//
//        } else {
//            throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
////            dialogFragment = dialogFragm.newInstance(
////                    getResources().getString(R.string.disabled_permission_dialog_message),
////                    getResources().getString(R.string.button_quit_smartloc),
////                    getResources().getString(R.string.disabled_permission_positive_button_text)
////            );
////            dialogFragment.setPositiveButtonListener(v -> {
////                dialogFragment.dismiss();
////                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
////                        Uri.fromParts("package", getPackageName(), null));
////                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
////                startActivity(intent);
////            });
////            dialogFragment.setNegativeButtonListener(v -> exitWithLocationSave(dialogFragment.getActivity()));
////
//////            dialogFragment.setCancelable(false);
////            dialogFragment.show(baseActivity.getSupportFragmentManager(), DIALOG_TAG);
//        }
//    }
//
//
//    // ============================================================================================
//    private void askFixProblems(@Nullable String message,
//                                @Nullable EProblem[] problems) {
//
//        // TODO replace this whole method everywhere with ProblemList call
//
//        //     if problems = null
//        //     if txOk != null
//        //         … show txOk;
//        //     else
//        //         MAIN.showProblemList (txProblem, problems);
//        // }
//
//        // // Fix () {
//        //     // (… each PROBLEM_LIST_FRAG has Fix button);
//        //     THIS.dismissDialog;
//        // BUT_Cancel_askFixProblems () {
//        //     THIS.dismissDialog;
//    }
//
//
//    // ----------------------------------------------------------------------------------------------
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askDoNotExit() {
//        scheduleDialog(askDoNotExit);
//    }
//
//    private void dlgAskDoNotExit() {
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
//        //     … say: "You have order under way, you are obliged to keep SmartLoc runing. Do you oconfirm exit?";
//        // BUT_Exit_dlgAskDoNotExit () {
//        //     MAIN.exitNoAsk;
//        //     THIS.dismissDialog;
//        // BUT_Cancel_dlgAskDoNotExit () {
//        //     THIS.dismissDialog;
//    }
//
//
//    // ---------------------------------------------------------------------------------------------
//    public synchronized void askDoExit() {
//        scheduleDialog(askDoExit);
//    }
//
//    private void dlgAskExit() {
////         throw MException.getAlertDialog(EProdException.UNIMPLEMENTED_METHOD, TAG);
////
////        DialogFragFactory exitDialog = dialogFragFactory.newInstance(
////                stringRes(R.string.dialog_really_quit),
////                stringRes(R.string.button_back),
////                stringRes(R.string.button_quit_smartloc)
////        );
////
////        exitDialog.setPositiveButtonListener(v -> {
////            main.exitWithLocationSave(fragmentActivity);
////        });
////
////        exitDialog.show(fragmentActivity.getSupportFragmentManager(), "Smartloc_exit");
//
//        dialogFragFactory.showDialog(
//                "ASK_EXIT",
//                stringRes(R.string.dialog_really_quit),
//                DialogParams.builder()
//                        .txtCancel(stringRes(R.string.button_back))
//                        .txtYes(stringRes(R.string.button_quit_smartloc))
//                        .listenerYes((dialog, which) -> main.exitWithLocationSave())
//                        .build()
//        );
//    }
//
//
//    // OLD METHODS - REVIEW THEM
//    // ==============================================================================================
////    public synchronized void showTurnOnGps() {
////        scheduleDialog(TurnOnGps);
////    }
////
////    private void askTurnOnGps() {
////        DialogInterface.OnClickListener onClickListener = (dialog, which) -> {
////            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
////            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
////            main.startActivity(intent);
////        };
////
////        dialogFragFactory.showDialog(fragmentActivity,
////                "ASK_TURN_ON_GPS",
////                stringRes(R.string.turn_on_gps),
////                DialogParams.builder()
////                        .txtCancel(stringRes(R.string.turn_on_gps_no))
////                        .txtYes(stringRes(R.string.turn_on_gps_yes))
////                        .listenerYes(onClickListener)
////                        .build()
////        );
////    }
//
//
////    /**
////     * Method that is responsible for creating various kinds of dialogs describing locProviderNet errors.
////     *
////     * @param statusCode HTTP status code
////     * @param response   Response from the server
////     * @return New instance of DialogFragFactory
////     * @author Dominik Kreński
////     * @since 2019-02-15
////     */
////
////    public void showNetworkErrorDialog(int statusCode, @Nullable String response) {
////
////        //        String title =  stringRes(R.string.error_title_network_default_err);
////
////        String message = stringRes(R.string.error_label_http_code) + ":   " + statusCode;
////        message += "\n\n" + stringRes(R.string.error_label_response_text) + ":   ";
////
////        switch (statusCode) {
////            case HttpURLConnection.HTTP_UNAUTHORIZED:
////                message += stringRes(R.string.error_title_authentication);
////                break;
////            case HttpURLConnection.HTTP_BAD_REQUEST:
////                message += stringRes(R.string.error_msg_authentication);
////                break;
////            case -1:
////                message += stringRes(R.string.error_msg_network_server_unreachable);
////                break;
////            default:
////                message += stringRes(R.string.error_msg_network_default);
////        }
////        if (response != null)
////            message += stringRes(R.string.error_label_msg_from_server) + ":   " + response;
////
//////        networkErrorDialog.setPositiveButtonListener(v -> networkErrorDialog.dismiss());
//////        networkErrorDialog.show(((BaseActivity) activity).getSupportFragmentManager(),
//////                "NETWORK_ERROR_DIALOG");
//////
//////        return dialogFragFactory.newInstance(
//////                message,
//////                null,
//////                stringRes(R.string.button_ok));
////
////        dialogFragFactory.scheduleDialog(
////                fragmentActivity,
////                "NETWORK_ERROR_DIALOG",
////                message,
////                DialogParams.builder()
////                        .txtYes(stringRes(R.string.button_ok))
////                        .build());
////    }
//
//
////    public void showGpsDialog() {
////        DialogFragFactory gpsDialog = dialogFragFactory.newInstance(
////                stringRes(R.string.gps_text_view_text),
////                null,
////                stringRes(R.string.gps_ok_button_text)
////        );
////
////        gpsDialog.setPositiveButtonListener(v -> {
////            gpsDialog.dismiss();
////            Intent gpsIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
////            gpsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
////            main.startActivity(gpsIntent);
////        });
////
////        gpsDialog.show(fragmentActivity.getSupportFragmentManager(), TAG);
////    }
//
//    @NotNull
//    private String stringRes(int p) {
//        return main.getResources().getString(p);
//    }
//
//}
