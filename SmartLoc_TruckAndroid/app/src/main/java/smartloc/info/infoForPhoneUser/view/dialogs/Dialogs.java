package smartloc.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentLinkedQueue;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.info.infoForPhoneUser.controller.Info;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.main.controller.main.AppState;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;

import static smartloc.globals.utils.UtilStatic.isStringNumeric;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFragBase.CONNECTOR;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_AskDoExit.brothersId_AskDoExit;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_AskDoNotExit.brothersId_AskDoNotExit;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_AskPhoneNo.brothersId_AskPhoneNo;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_AskRodo.brothersId_AskRodo;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_InfoMessage.brothersId_InfoMessage;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_LocTrackerStart.brothersId_LocTrackerStart;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_LocTrackerStop.brothersId_LocTrackerStop;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_Problem_SingleFix.brothersId_SingleFix;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems.brothersId_Problems;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems_EnableTracking.brothersId_EnableTracking;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems_ServerStatus.brothersId_ServerStatus;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFrag_ProgressAuth.brothersId_ProgressAuth;

/**
 * Central hub for showing all dialogs in the app.
 * <br>Must ONLY be used by {@link Info} which is central hub for all UI elements other than
 * <tt>Activities</tt> providing communication with the user.
 * <br><br>
 * Rules of showing dialogs:
 * <ul>
 *     <li>"dialog" here must be implementation of {@link DialogFragBase},</li>
 *     <li>multiple dialogs can be scheduled at any time, to be shown one by one (can also be
 *     scheduled while some other dialog is just showing), what is achieved with the use of queue
 *     (<tt>dialogsQueue</tt>) accepting any number of pending dialogs, </li>
 *     <li>if <tt>dialogQueue</tt> is empty new dialog will be shown immediately (provided
 *     the app is showing now, which can not be the case when dialog is called from background
 *     service / thread, what is checked by {@link Info} class which is should be sole user of
 *     <tt>Dialogs</tt> ),</li>
 *     <li>if {@link Dialogs#dialogQueue} is not empty new dialog can be scheduled here either to be
 *     shown immediately after currently showing dialog (at the <tt>dialogQueue</tt> front, to
 *     be shown LIFO) or to be shown last, after all previously scheduled dialogs have been shown
 *     (FIFO), </li>
 *     <li>{@link DialogFragBase#onDetach()} calls {@link Dialogs#showNextDialog()} here - where
 *     dialog waiting at the <tt>dialogsQueue</tt> front is polled from the queue and shown,</li>
 *     <li>then if that implementation just running <tt>onDetach()</tt> returns <tt>true</tt>
 *     from its {@link DialogFragBase#dropWaitingBrothers()} then if <tt>dialogQueue</tt> contains
 *     other instances of the dialog-just-being-dismissed class returning the same <tt>String</tt>
 *     from its {@link DialogFragBase#brothersId()} - all the instances are removed from
 *     <tt>dialogQueue</tt> and never get shown,</li>
 *     <li>one dialog type - {@link DialogFrag_Problems} - is designed to show a list of multiple
 *     {@link EProblem}s as clickable views for the user to tap each of them and fix the problem;
 *     after each such fix the <tt>DialogFrag_Problems</tt> must return to front from <tt>dialogQueue</tt>
 *     LIFO style for the user to fix next problem; this is achieved in <tt>DialogFrag_Problems</tt>
 *     by calling {@link DialogFrag_Problems#parentDialogCall} what schedules the same dialog here
 *     FIFO, resulting in the dialog being called back immediately after the fix - then {@link EProblem}s
 *     in the scope of that <tt>DialogFrag_Problems</tt> are checked immediately before showing the
 *     dialog and the dialog is shown accordingly; once all such problems are fixed
 *     {@link DialogFrag_Problems} implementation with non-null {@link DialogFrag_Problems#messageAllFixedId}
 *     will show once (to tell the user that whatever was bloceked by the problems is now ready to
 *     use), while implementation with <tt>null messageAllFixedId</tt> will never show again</li>
 * </ul>
 *     @see Info
 *     @see DialogFrag_Problems
 */
@Singleton
public class Dialogs {

    private final String TAG = getClass().getSimpleName();

    //    @Getter private final DialogsInjector dialogsInjector;
    //    private final Main main;
    private final AppState appState;
    //    private final UtilsTime utilsTime;
    private final ReqsStorage reqsStorage;
    //    private final ProblemFixer problemFixer;
//    protected final EventReport eventReport;
//    protected final LocActivator locActivator;

    // TODO 0: serialize queue when app gets killed by OS, deserialize it when the app is revived by OS
    private final ConcurrentLinkedQueue<String> dialogQueue = new ConcurrentLinkedQueue<>();
//    private final ConcurrentLinkedQueue<DialogFragBase> dialogQueue = new ConcurrentLinkedQueue<>();

    @Getter private DialogFragBase dialogShowingNow;
    private String dialogClass;
    private Integer messageFixProblemsId;
    private Integer messageAllFixedId;

    // TODO 3: dodać notę prawną? oraz PrivacyPolicy? do przeczytania w telefonie - uzupełnią RODO
    //  (notuję byle gdzie, żeby nie zapomnieć - to nie ma związku z Dialogs)

    // TODO - poprawić wywołanie dialogu gdy app wraca z back
    //  - przypadek gdy wraca z dialogiem na top: nie wywoływać showNextDialog
    //  - przypadek gdy wraca bez dialogu : wywołać


    //    @Inject
    public Dialogs(@NonNull AppState appState,
                   @NotNull ReqsStorage reqsStorage) {

//        this.main = main;
        this.appState = appState;
//        this.dialogsInjector = dialogsInjector;
//        this.utilsTime = utilsTime;
        this.reqsStorage = reqsStorage;
//        this.problemFixer = problemFixer;
//        this.eventReport = eventReport;
//        this.locActivator = locActivator;

//        dialogsInjector = new DialogsInjector(this, appState);
//        dialogsInjector.setDialogs(this);
        setDialogId(reqsStorage.getDialogId());
    }

    /**
     * Middle-stop between the call <tt>showFragment()</tt> and actual showing the dialog. This method
     * guards multithreaded access to <tt>Dialogs</tt> queueing dialog requests and showing
     * them one-after-another in FIFO.
     *
     * @param dialogId DialogFragBase implementation to be shown
     */
    private void scheduleDialog(boolean showImmediately, @NotNull String dialogId) {
//    private void scheduleDialog(boolean showImmediately, @NotNull DialogFragBase dialog) {
        if (noDialogOnTop() && appState.isAppVisible()) {
            // 1. If the app is not on top now then dialog.showDialogById() will return with no action.
            // 2. Later, when the app comes back from background to top it will trigger Dialogs.showNextDialog().
            showDialogById(dialogId);

        } else if (showImmediately) {
//            ArrayDeque<DialogFragBase> deque = new ArrayDeque<>(dialogQueue);
            ArrayDeque<String> deque = new ArrayDeque<>(dialogQueue);
            dialogQueue.clear();
            dialogQueue.add(dialogId);
            dialogQueue.addAll(deque);

        } else
            dialogQueue.add(dialogId);
    }

    /**
     * If <tt>dialogQueue</tt> is not empty then it immediately shows next dialog waiting in the queue.
     * <br><br>
     * Should be called by every dialog both:
     * <ul>
     *     <li>in its {@link DialogFragBase#onDetach()}</li>
     *     <li>in {@link DialogFragBase#showDialog()} if it will not show because its problems have
     *     been fixed already.</li>
     * </ul>
     *
     * @see DialogFrag_Problems#DialogFrag_Problems()
     * @see DialogFrag_Problem_SingleFix#DialogFrag_Problem_SingleFix()
     */
    public synchronized void showNextDialog() {
        if (dialogQueue.isEmpty())
            dialogShowingNow = null;

        else {
            if (dialogShowingNow.dropWaitingBrothers())
                dropDialog(dialogShowingNow.brothersId());

            if (dialogQueue.isEmpty()) {
                dialogShowingNow = null;
                return;
            }

            String dialogId = dialogQueue.poll();
//            DialogFraaagBase dialog = dialogQueue.poll();
            showDialogById(dialogId);
        }
    }

    private void showDialogById(@NotNull String dialogId) {
//    private void showDialogById(@NotNull DialogFragBase dialog) {

        reqsStorage.setDialogId(dialogId);

        // This must NOT be moved in createDialog() because it sets the dialogs params which
        // in case of killing and restoring the app by Android OS will be serialized and
        // deserialized setting params for dialog being recreated by OS. The dialog must
        // have only no-arg constructor and pull its dynamic fields from here by calling
        // inject() - and there the dialogId dismantled into class name and message ids will
        // be passed to the freshly created dialog.
        setDialogId(dialogId);

        // Here no-args constructor of DialogFragBase will inject itself by calling
        // dialogsInjector.inject(this).
        //
        // This is necessary for OS to reconstruct last seen dialog after the app had been
        // pushed to background, killed, and now is restored from recent-apps. OS must have
        // no-args constructor for this. This condition  forces inflating the dialog from
        // its constructor based on savedInstanceState dialogId in DialogsInjector.
        DialogFragBase dialog = createDialog();

        dialogShowingNow = dialog;
        dialog.showDialog();
    }

    /**
     * When {@link Info} needs to stop previously scheduled dialog. If such dialog is not found
     * then it will not affect <tt>dialogQueue</tt>.
     *
     * @param brotherName class of dialog that no longer needs to be shown
     */
    public void dropDialog(@NotNull String brotherName) {
        ArrayList<String> brothers = new ArrayList<>();
//        ArrayList<DialogFragBase> brothers = new ArrayList<>();
        for (String dialogId : dialogQueue)
//        for (DialogFragBase dialog : dialogQueue)
            if (dialogId.equals(brotherName))
                brothers.add(dialogId);
        dialogQueue.removeAll(brothers);
    }

    public boolean noDialogOnTop() {
        return dialogShowingNow == null;
    }

    /**
     * Creating and injecting dialogs
     */
    private void setDialogId(@Nullable String dialogId) {
        if (dialogId == null)
            return;

        String[] dialogIdArr = dialogId.split(CONNECTOR);

        dialogClass = dialogIdArr[0];

        messageFixProblemsId = dialogIdArr.length > 1 ?
                Integer.parseInt(dialogIdArr[1]) : null;

        // 3-rd part may not be numeric when it holds EProblem.name() - so we need to check it first
        messageAllFixedId = dialogIdArr.length > 2 && isStringNumeric(dialogIdArr[2]) ?
                Integer.parseInt(dialogIdArr[2]) : null;
    }

    private DialogFragBase createDialog() {
        try {
            return (DialogFragBase) Class.forName(dialogClass).getConstructor().newInstance();
        } catch (Exception e) {
            e.printStackTrace();
        }
        throw MException.get(EProdException.DIALOG_UNKNOWN_CLASS, dialogClass, TAG);
    }

    /**
     * This method MUST be called in constructor of every {@link DialogFragBase} implementation
     * whose fields must be dynamically set.
     * <br><br>
     *
     * @param dialog
     */
    public void inject(@NotNull DialogFragBase dialog) {

        // INFO MESSAGE
        if (dialogClass.equals(DialogFrag_InfoMessage.class.getName())) {
            ((DialogFrag_InfoMessage) dialog).setMessageId(messageFixProblemsId);
        }

        // PROBLEM SINGLE-FIX
        else if (dialogClass.equals(DialogFrag_Problem_SingleFix.class.getName())) {
            ((DialogFrag_Problem_SingleFix) dialog).setProblem(EProblem.values()[messageFixProblemsId]);
        }

        // PROBLEM MULTI-FIX
        else if (dialogClass.equals(DialogFrag_Problems.class.getName())) {
            DialogFrag_Problems dialogP = (DialogFrag_Problems) dialog;
            dialogP.setMessageFixProblemsId(messageFixProblemsId);
            dialogP.setMessageAllFixedId(messageAllFixedId);

            if (messageFixProblemsId == R.string.dialog_reminders) {
                dialogP.setParentDialogCall(this::repeatReminders);
                dialogP.setCheckProblemArrCall(appState::checkRequirementsBase);

            } else if (messageFixProblemsId == R.string.dialog_problems_network) {
                dialogP.setParentDialogCall(this::repeatAskEnableNetwork);
                dialogP.setCheckProblemArrCall(appState::checkForNetwork);

            } else if (messageFixProblemsId == R.string.dialog_problems_camera) {
                dialogP.setParentDialogCall(this::repeatAskEnableCamera);
                dialogP.setCheckProblemArrCall(appState::checkForCamera);

            } else if (messageFixProblemsId == R.string.dialog_problems_files) {
                dialogP.setParentDialogCall(this::repeatAskEnableGallery);
                dialogP.setCheckProblemArrCall(appState::checkForFiles);

            } else if (messageFixProblemsId == R.string.dialog_problems_auth) {
                dialogP.setParentDialogCall(this::repeatAskEnableAuth);
                dialogP.setCheckProblemArrCall(appState::checkForAuth);
            }
        }

        // SPECIALISED CLASSES that still need dynamic setting of some fields
        else if (dialogClass.equals(DialogFrag_Problems_EnableTracking.class.getName())) {
            ((DialogFrag_Problems_EnableTracking) dialog).setMessageFixProblemsId(messageFixProblemsId);
            ((DialogFrag_Problems_EnableTracking) dialog).setMessageAllFixedId(messageAllFixedId);


        } /*else
            throw MException.get(EProdException.DIALOG_UNKNOWN_INJECTION, dialogClass);*/
    }

    /**
     * Can be called by <tt>Dialogs</tt> :
     * <ul>
     *     <li>immediately - when <tt>dialogQueue</tt> is empty; in such a case
     *     {@link DialogFrag_Problem_SingleFix}, will ask for fixing {@link EProblem} passed here
     *     right away,</li>
     *     <li>with some delay - when the <tt>dialogQueue</tt> is not empty; in such a case
     *     <tt>{@link DialogFrag_Problem_SingleFix#checkBeforeShow}=true</tt> will be passed here ,
     *     <tt>DialogFrag_Problem_SingleFix</tt> will check if the problem still persists before
     *     asking the user for fixing it, and will not show if the problem has been fixed by then.</li>.
     * </ul>
     *
     * @see DialogFrag_Problem_SingleFix#DialogFrag_Problem_SingleFix()
     */
    private void scheduleProblemSingleFix(@NotNull EProblem problem) {
        scheduleDialog(false, brothersId_SingleFix(problem));
//        scheduleDialog(false, new DialogFrag_Problem_SingleFix(
//                main, appState, this, problemFixer,
//                problem, !noDialogOnTop()
//        ));
    }

    /**
     * Can be called by <tt>Dialogs</tt> :
     * <ul>
     *     <li>immediately - when <tt>dialogQueue</tt> is empty; in such a case
     *     {@link DialogFrag_Problems}, will show not-null {@link EProblem} list
     *     passed here,</li>
     *     <li>with some delay - when the <tt>dialogQueue</tt> is not empty; in such a case
     *     <tt>null problems</tt> will be passed here and {@link DialogFrag_Problems} will check
     *     again before showing the list of problems, and will either show current list of problems
     *     or not show at all if the list is empty
     *     by then.</li>
     * </ul>
     *
     * @param problems          {@link EProblem}s found by object calling <tt>Dialogs.askEnableAuth()</tt>;
     *                          <tt>null</tt> if this <tt>dialogQueue</tt> is not empty
     * @param messageAllFixedId If <tt>null</tt> then once all problems are fixed the dialog will
     *                          NOT show.
     *                          <br><br>
     * @see DialogFrag_Problems#DialogFrag_Problems()
     */
    private void scheduleProblemMultiFix(boolean showFirst,
                                         int messageFixProblemsId,
                                         @Nullable Integer messageAllFixedId) {

        //    private void scheduleProblemMultiFix(boolean showFirst,
//                                         @Nullable ProblemArr problems,
//                                         int messageFixProblemsId,
//                                         @Nullable Integer messageAllFixedId,
//                                         @NotNull Runnable parentDialogCall,
//                                         @NotNull Callable<ProblemArr> checkProblemsCall) {
//
//        // see javadoc for this method for "why"
//        if (!noDialogOnTop())
//            problems = null;

        scheduleDialog(
                showFirst,
                brothersId_Problems(messageFixProblemsId, messageAllFixedId));
//                new DialogFrag_Problems(
//                        main, appState, this, problemFixer,
//                        parentDialogCall, checkProblemsCall,
//                        messageFixProblemsId, messageAllFixedId,
//                        problems
//                )
//        );
    }

    /** INFO DIALOGS */
    // =============================================================================================
    public synchronized void cantCopyFromUnreadOrd() {
        scheduleDialog(true, brothersId_InfoMessage(R.string.dialog_info_cant_copy_unread_order));

        //        scheduleDialog(true, new DialogFrag_InfoMessage(main, appState, this,
//                R.string.dialog_info_cant_copy_unread_order));
    }

    public synchronized void infoZeroCurrOrders() {
        scheduleDialog(true, brothersId_InfoMessage(R.string.dialog_info_zero_curr_orders));

//        scheduleDialog(true, new DialogFrag_InfoMessage(main, appState, this,
//                R.string.dialog_info_zero_curr_orders));
    }

    public synchronized void showAuthProgres() {
        scheduleDialog(false, brothersId_ProgressAuth());

        //        scheduleDialog(false, new DialogFrag_ProgressAuth(main, appState, this));
    }


    /** TRACKING DIALOGS */
    // =============================================================================================
    public synchronized void locTrackerStart() {
        scheduleDialog(true, brothersId_LocTrackerStart());

        //        scheduleDialog(true, new DialogFrag_LocTrackerStart(main, appState, this,
//                eventReport, locActivator));
    }

    public synchronized void locTrackerStop() {
        scheduleDialog(true, brothersId_LocTrackerStop());

//        scheduleDialog(true, new DialogFrag_LocTrackerStop(main, appState, this,
//                eventReport, locActivator));
    }


    /** DIALOGS ASKING FOR MULTI PROBLEMS FIX */
    // =============================================================================================
    public synchronized void askReminders(@Nullable ProblemArr problems) {
        scheduleReminders(false, problems);
    }

    public synchronized void repeatReminders() {
        scheduleReminders(true, null);
    }

    private void scheduleReminders(boolean showFirst, @Nullable ProblemArr problems) {
        scheduleProblemMultiFix(showFirst, R.string.dialog_reminders, null);

//        scheduleProblemMultiFix(showFirst,
//                problems,
//                R.string.dialog_reminders,
//                null,
//                this::repeatReminders,
//                appState::checkRequirementsBase);
    }


    // ---------------------------------------------------------------------------------------------
    public synchronized void infoServerStatus(@Nullable ProblemArr problems) {
        scheduleInfoServerStatus(false, problems);
    }

    public synchronized void repeatInfoServerStatus() {
        scheduleInfoServerStatus(true, null);
    }

    private void scheduleInfoServerStatus(boolean showFirst, @Nullable ProblemArr problems) {
        scheduleDialog(showFirst, brothersId_ServerStatus());

//        scheduleDialog(showFirst, new DialogFrag_Problems_ServerStatus(main, appState, this,
//                problemFixer, problems, reqsStorage, utilsTime));
    }


    // ---------------------------------------------------------------------------------------------
    public synchronized void askEnableTracking(boolean showFirst,
                                               int messageFixProblemsId,
                                               int messageAllFixedId,
                                               @Nullable ProblemArr problems) {

        // We store custom elements of this dialog in reqsStorage because some problem fixes
        // navigate the user to Settings. While Settings are on the screen the app can get killed.
        // Since DialogFrag_MultiProblem calls itself back to front after a fix (see docs and code there)
        // we want to make sure that custom message and cancel-button requirement are observed on the
        // comeback, while we must not depend on RAM holding the params.
        reqsStorage.saveAskTrackingMsgId_FixProblems(messageFixProblemsId);
        reqsStorage.saveAskTrackingMsgId_AllFixed(messageAllFixedId);
//        reqsStorage.saveAskTrackingShowCancel(butStop);

        scheduleAskEnableTracking(showFirst, messageFixProblemsId, messageAllFixedId, problems);
    }

    public void repeatAskEnableTracking() {
        // We store custom elements of this dialog in reqsStorage because some problem fixes
        // navigate the user to Settings. While Settings are on the screen the app can get killed.
        // Since DialogFrag_MultiProblem calls itself back to front after a fix (see docs and code there)
        // we want to make sure that custom message and cancel-button requirement are observed on the
        // comeback, while we must not depend on RAM holding the params.
        int messageFixProblemsId = reqsStorage.readAskTrackingMsgId_FixProblems();
        int messageAllFixedId = reqsStorage.readAskTrackingMsgId_AllFixed();
        boolean withCancelButton = reqsStorage.isAskTrackingCancelButton();

        if (messageFixProblemsId == 0 || messageAllFixedId == 0)
            throw MException.get(EProdException.FAILED_TO_READ_ASK_TRACKING_MESSAGE_IDS, TAG);

        scheduleAskEnableTracking(true, messageFixProblemsId, messageAllFixedId, null);
    }

    private void scheduleAskEnableTracking(boolean showFirst,
                                           Integer messageFixProblemsId,
                                           Integer messageAllFixedId,
                                           @Nullable ProblemArr problems) {

        scheduleDialog(
                showFirst,
                brothersId_EnableTracking(messageFixProblemsId, messageAllFixedId));

//        scheduleProblemMultiFix(showFirst,
//                problems,
//                messageFixProblemsId,
//                messageAllFixedId,
//                this::repeatAskEnableTracking,
//                appState::checkForTracking);
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void askEnableNetwork(@Nullable ProblemArr problems) {
        scheduleAskEnableNetwork(false, problems);
    }

    public void repeatAskEnableNetwork() {
        scheduleAskEnableNetwork(true, null);
    }

    private void scheduleAskEnableNetwork(boolean showFirst, @Nullable ProblemArr problems) {
        scheduleProblemMultiFix(
                showFirst,
                R.string.dialog_problems_network,
                R.string.dialog_problems_network_ok);

        //        scheduleProblemMultiFix(showFirst,
//                problems,
//                R.string.dialog_problems_network,
//                R.string.dialog_problems_network_ok,
//                this::repeatAskEnableNetwork,
//                appState::checkForNetwork);
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void askEnableCamera(@Nullable ProblemArr problems) {
        scheduleAskEnableCamera(false, problems);
    }

    public void repeatAskEnableCamera() {
        scheduleAskEnableCamera(true, null);
    }

    private void scheduleAskEnableCamera(boolean showFirst, @Nullable ProblemArr problems) {
        scheduleProblemMultiFix(
                showFirst,
                R.string.dialog_problems_camera,
                R.string.dialog_problems_camera_ok);

        //        scheduleProblemMultiFix(showFirst,
//                problems,
//                R.string.dialog_problems_camera,
//                R.string.dialog_problems_camera_ok,
//                this::repeatAskEnableCamera,
//                appState::checkForCamera);
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void askEnableGallery(@Nullable ProblemArr problems) {
        scheduleAskEnableGallery(false, problems);
    }

    public void repeatAskEnableGallery() {
        scheduleAskEnableGallery(true, null);
    }

    private void scheduleAskEnableGallery(boolean showFirst, @Nullable ProblemArr problems) {
        scheduleProblemMultiFix(
                showFirst,
                R.string.dialog_problems_files,
                null);

//        scheduleProblemMultiFix(showFirst,
//                problems,
//                R.string.dialog_problems_files,
//                null,
////                R.string.dialog_problems_files_ok,
//                this::repeatAskEnableGallery,
//                appState::checkForFiles);
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void askEnableAuth(@Nullable ProblemArr problems) {
        scheduleAskEnableAuth(false, problems);
    }

    public void repeatAskEnableAuth() {
        scheduleAskEnableAuth(true, null);
    }

    private void scheduleAskEnableAuth(boolean showFirst, @Nullable ProblemArr problems) {
        scheduleProblemMultiFix(
                showFirst,
                R.string.dialog_problems_auth,
                R.string.dialog_problems_auth_ok);

//        scheduleProblemMultiFix(showFirst,
//                problems,
//                R.string.dialog_problems_auth,
//                R.string.dialog_problems_auth_ok,
//                this::repeatAskEnableAuth,
//                appState::checkForAuth);
    }

   /** DIALOGS ASKING FOR DECISION OR DATA */
    // =============================================================================================
    public synchronized void askRodo() {
        scheduleDialog(true, brothersId_AskRodo());

//        scheduleDialog(true, new DialogFrag_AskRodo(main, appState, this,
//                reqsStorage));
    }

    public synchronized void askPhoneNo() {
        scheduleDialog(true, brothersId_AskPhoneNo());

//        scheduleDialog(true, new DialogFrag_AskPhoneNo(main, appState, this,
//                reqsStorage));

        // TU PRZERWAŁEM
        // TODO get phone No automatically - maybe only country has to be enhrtered?
        //  https://www.tutorialspoint.com/how-to-get-phone-number-in-android
        //  https://stackoverflow.com/questions/2480288/programmatically-obtain-the-phone-number-of-the-android-phone

        // TODO after PHONE-NO first-time save | change saved-No to new number => immediately call AuthChecker
        //  to get new Firebase and password. Do NOT rely on MainLoop.checkRequirements() with this
        //  since that may not be called in a minute or so while we need to establish new auth IMMEDIATELY
    }

    public synchronized void askInstallGoogle() {
        scheduleProblemSingleFix(GOOGLE_MISSING);
    }

    public synchronized void askTurnOnGoogle() {
        scheduleProblemSingleFix(GOOGLE_OFF);
    }

    public synchronized void askPermissionsAll() {
        scheduleProblemSingleFix(PERMISSIONS_ANY_OFF);
    }

    public synchronized void askDoExit() {
        scheduleDialog(true, brothersId_AskDoExit());

        //        scheduleDialog(true, new DialogFrag_AskDoExit(main, appState, this));
    }

    public synchronized void askDoNotExit() {
        scheduleDialog(true, brothersId_AskDoNotExit());

        //        scheduleDialog(true, new DialogFrag_AskDoNotExit(main, appState, this));
    }

}


// OLD METHODS - REVIEW THEM
// ==============================================================================================
//    public synchronized void showTurnOnGps() {
//        scheduleDialog(false, TurnOnGps);
//    }
//
//    private void askTurnOnGps() {
//        DialogInterface.OnClickListener onClickListener = (dialog, which) -> {
//            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            main.startActivity(intent);
//        };
//
//        dialogFragFactory.showDialogById(fragmentActivity,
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
//        dialogFragFactory.scheduleDialog(false, 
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
