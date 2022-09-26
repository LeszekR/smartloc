package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.concurrent.Callable;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.globals.utils.UtilStatic.isStringNumeric;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFragBase.CONNECTOR;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_AskDoExit.brothersId_AskDoExit;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_AskDoNotExit.brothersId_AskDoNotExit;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_AskPhoneNo.brothersId_AskPhoneNo;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_AskRodo.brothersId_AskRodo;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_InfoMessage.brothersId_InfoMessage;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_LocTrackerStart.brothersId_LocTrackerStart;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_LocTrackerStop.brothersId_LocTrackerStop;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problem_SingleFix.brothersId_SingleFix;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems.brothersId_Problems;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems_FixLocating.brothersId_FixLocating;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems_FixServerConn.brothersId_ServerStatus;
import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_ProgressAuth.brothersId_ProgressAuth;
import static smartloc.truckphone.main.controller.requirements.EProblem.GOOGLE_MISSING;
import static smartloc.truckphone.main.controller.requirements.EProblem.GOOGLE_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSIONS_ANY_OFF;

/**
 * Central hub for showing all dialogs in the app.
 * <br>Must ONLY be used by
 *
 * <ul>
 *     <li>{@link Info} which is central hub for all UI elements other than <tt>Activities</tt>
 *     providing communication with the user,</li>
 *     <li>{@link Reminders} whose purpose contains direct control over showing remindersDialog dialog
 *     and which is part of <tt>smartloc.truckphone.info.infoForPhoneUser</tt> package where
 *     {@link Info} resides.</li>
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

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private final AppState appState;
    private final ReqsStorage reqsStorage;
    @Setter private Info info;

    /**
     * Only protected for tests
     */
    protected final DialogQueue dialogQueue = new DialogQueue();

    public boolean waitForAppResume;

    @Setter
    @Getter
    private DialogFragBase dialogShowingNow;
    private String dialogClass;
    private Integer messageFixProblemsId;
    private Integer messageAllFixedId;

    // TODO 1: Wątki
    //        -	główny (dialogi)
    //        -	serwis
    //        -	TimerTask
    //  - czy można wywołać dialog z wątku innego niż główny
    //  - Dialogs = observer
    //  - klasy wywołujące = Observables
    //  - Dialogs dostaje hadler do wątków gdzie są wywoływane?
    //  - lub Dialogs pracuje w wątku background i tylko wywołuje okna dialogowe w wątku głównym -
    //    sprawdzić czy w takich przypadku wątki obsługuje  programista czy OS po prostu wyświetla
    //    wątku głównym

    // TODO 9: dodać notę prawną? oraz PrivacyPolicy? do przeczytania w telefonie - uzupełnią RODO
    //  (notuję byle gdzie, żeby nie zapomnieć - to nie ma związku z Dialogs)


    public Dialogs(@NonNull AppState appState,
                   @NotNull ReqsStorage reqsStorage) {

        this.appState = appState;
        this.reqsStorage = reqsStorage;

        // When the app gets killed by OS and restored from recent-apps we must first set
        // last dialog's params here. Otherwise, if the dialog requires injection and was showing
        // while the app was in background and got killed, and now is being restored - it will get        // null params for its injection here in inject() (called from the dialog's constructor).
        setDialogQueue(reqsStorage.getDialogQueue());
        setDialogId(reqsStorage.getDialogId());
    }


    /**
     * Middle-stop between the call <tt>showFragment()</tt> and actual showing the dialog. This method
     * guards multithreaded access to <tt>Dialogs</tt> queueing dialog requests and showing
     * them one-after-one in FIFO.
     *
     * @param dialogId DialogFragBase implementation to be shown
     */
    private void scheduleDialog(boolean showImmediately, @NotNull String dialogId) {
        if (dlgNoDialogOnTop() && appState.isAppVisible()) {
            // 1. If the app is not on top now then dialog.showDialogById() will return with no action.
            // 2. Later, when the app comes back from background to top then Main it will trigger Dialogs.dlgShowRestoredOrNextDialog().
            showDialogById(dialogId);

        }
        // This will put the dialog at the very front of the dialogQueue because another dialog is
        // showing at the moment. Dialog at the front of the dialogQueue will be shown immediately
        // as next the moment the dialog currently visible on screen is dismissed.
        else if (showImmediately) {
            ArrayDeque<String> deque = new ArrayDeque<>(dialogQueue);
            dialogQueue.clear();
            dialogQueue.add(dialogId);
            dialogQueue.addAll(deque);
            storeDialogQueue();

        }
        // This will put the dialog at the end of the dialogQueue
        else {
            dialogQueue.add(dialogId);
            storeDialogQueue();
        }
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
        // MyLog.d(TAG, "====>  Dialogs.showNextDialog()->dialogQueue (1): " + dialogQueue.size() + ", dialog.dropWaitingBrothers()=" + (dialogShowingNow == null ? "null" : dialogShowingNow.dropWaitingBrothers()));
        if (dialogShowingNow != null && dialogShowingNow.dropWaitingBrothers())
            dropDialog(dialogShowingNow.brothersId());
        // MyLog.d(TAG, "====>  Dialogs.showNextDialog()->dialogQueue (2): " + dialogQueue.size());

        // Scenario we prevent here
        // - showNextDialog() here is called from the last-dialog.super.onDismiss()
        // - the dialog (possibly) has just dropped its brothers in the line above
        // - but the dialog (possibly) also has just run its "repeat.." method after dropping the
        //   brothers from its own onDismiss() (after calling super.onDismiss() )
        // - but (possibly) waitForAppResume=true (because e.g. our dialog called Settings) what
        //   will now prevent the "repeat..." to re-show the dialog right away (it will wait and
        //   only be shown on app resume)
        // - but ain't that true that app-resume will call showNextDialog() here again? yes! and
        //   there (unless we nullify it) our last dialog will still be set as dialogShowingNow
        //   what will make it drop its waiting brother in the preceding line in spite of the fact
        //   that it has just scheduled him to show next
        // And yet - even though we nullify the last dialog here it will be properly set immediately
        // by polling dialogQueue and showing it if waitForAppResume=false and the dialogQueue
        // contains any dialog waiting to be shown next.
        dialogShowingNow = null;

        // Do not show next dialog from Dialogs.dialogQueue whenever it was halted because
        // Info called any screen from outside the app, so we had to async wait for our app to
        // come back to front.
        // The showNextAppDialog()) will be called immediately by Info.showNextAppDialog() from
        // BaseActivity.onResume() the moment the app comes back to front.
        if (waitForAppResume)
            return;

        if (dialogQueue.isEmpty()) {
            // MyLog.d(TAG, "====>  Dialogs.updateUi");
            saveCurrentDialog(null, null);
            info.updateUiAll(appState.checkAllRequirements());
        } else {
            String dialogId = dialogQueue.poll();
            storeDialogQueue();
            // MyLog.d(TAG, "====>  Dialogs.showDialogById: " + dialogId.split("\\.")[dialogId.split("\\.").length - 1]);
            showDialogById(dialogId);
        }
    }

    /**
     * This method shold only be called from Main on coming from background.
     * <br><br>Its purpose is to
     * restore dialog seen by the user the moment the app got to background (and then got killed)
     * or the moment the user killed the app from recents. And then show all dialogs scheduled
     * in {@link Dialogs#dialogQueue} at that moment.
     * <br><br>It will show:
     * <ul>
     *     <li>if there was any dialog on the screen while the app got killed (by OS, or from recents)
     *     then this last-seen dialog,</li>
     *     <li>if there was no visible dialog but any dialogs were present in {@link Dialogs#dialogQueue}
     *     then first of those scheduled there,</li>
     *     <li>if no dialog was on the screen and none scheduled at the moment the app got killed -
     *     will show no dialog at all.</li>
     * </ul>
     */
    public void dlgShowRestoredOrNextDialog() {
        final String storedDialogId = reqsStorage.getDialogId();

        if (storedDialogId != null)
            showDialogById(storedDialogId);
        else
            showNextDialog();
    }

    /**
     * <tt>protected</tt> only for test implementation : test.smartloc.truckphone.testImplementations.SpyDialogs
     */
    protected void showDialogById(@NotNull String dialogId) {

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
        // its constructor based on dialogId saved in sharedPrefs, read back in Dialogs
        // constructor and used in Dialogs.inject().
        DialogFragBase dialog = createDialog();

        saveCurrentDialog(dialogId, dialog);
        dialog.showDialog();
    }

    public void saveCurrentDialog(@Nullable String dialogId, @Nullable DialogFragBase dialog) {
        reqsStorage.setDialogId(dialogId);
        dialogShowingNow = dialog;
    }

    /**
     * When {@link Info} needs to stop previously scheduled dialog. If such dialog is not found
     * then it will not affect <tt>dialogQueue</tt>.
     *
     * @param brotherName class of dialog that no longer needs to be shown
     */
    public void dropDialog(@NotNull String brotherName) {
        // MyLog.d(TAG, "====>  Dialogs.dialogQueue: " + dialogQueue.size());
        // MyLog.d(TAG, "====>  Dialogs.dropWaitingBrothers: " + brotherName.split("\\.")[brotherName.split("\\.").length - 1]);

        ArrayList<String> brothers = new ArrayList<>();
        for (String dialogId : dialogQueue)
            if (dialogId.equals(brotherName))
                brothers.add(dialogId);
        dialogQueue.removeAll(brothers);

        // MyLog.d(TAG, "====>  Dialogs.dialogQueue: " + dialogQueue.size());
    }

    public boolean dlgNoDialogOnTop() {
        return dialogShowingNow == null;
    }

    public void storeDialogQueue() {
        reqsStorage.setDialogQueue(dialogQueue.convertToString());
    }

    private void setDialogQueue(@Nullable String dialogQueueStr) {
        if (dialogQueueStr == null)
            return;

        dialogQueue.restoreFromString(dialogQueueStr);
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
        throw MException.get(EProdException.DIALOG_CREATION_FAILED, dialogClass, TAG);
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

            if (messageFixProblemsId == R.string.dialog_reminders_with_problems) {
                dialogP.setRepeatDialogRunnable(this::repeatReminders);
                dialogP.setCheckProblemArrCall(appState::checkForReminders);

            } else if (messageFixProblemsId == R.string.dialog_problems_network) {
                dialogP.setRepeatDialogRunnable(this::repeatAskEnableNetwork);
                dialogP.setCheckProblemArrCall(appState::checkForNetwork);

            } else if (messageFixProblemsId == R.string.dialog_problems_camera) {
                dialogP.setRepeatDialogRunnable(this::repeatAskEnableCamera);
                dialogP.setCheckProblemArrCall(appState::checkForCamera);

            } else if (messageFixProblemsId == R.string.dialog_problems_files) {
                dialogP.setRepeatDialogRunnable(this::repeatAskEnableGallery);
                dialogP.setCheckProblemArrCall(appState::checkForFiles);

            } else if (messageFixProblemsId == R.string.dialog_problems_auth) {
                dialogP.setRepeatDialogRunnable(this::repeatAskEnableAuth);
                dialogP.setCheckProblemArrCall(appState::checkForAuth);

            } else if (messageFixProblemsId == R.string.dialog_problems_sender_with_problems) {
                dialogP.setRepeatDialogRunnable(this::repeatAskEnableSending);
                dialogP.setCheckProblemArrCall(appState::checkForSending);
            }
        }

        // SPECIALISED CLASSES that still need dynamic setting of some fields
        else if (dialogClass.equals(DialogFrag_Problems_FixLocating.class.getName())) {
            ((DialogFrag_Problems_FixLocating) dialog).setMessageFixProblemsId(messageFixProblemsId);
            ((DialogFrag_Problems_FixLocating) dialog).setMessageAllFixedId(messageAllFixedId);
        }

        // EXCLUDE CLASSES INHERITING AFTER DialogFrag_Problems BUT NOT NEEDING ANY INJECTION
        // THROW IF NOT ONE OF THEM
        else if (!dialogClass.equals(DialogFrag_Problems_FixServerConn.class.getName()))
            throw MException.get(EProdException.DIALOG_UNKNOWN_INJECTION, dialogClass);
    }

    /**
     * Can be called by <tt>Dialogs</tt> :
     * <ul>
     *     <li>immediately - when <tt>dialogQueue</tt> is empty; in such a case
     *     {@link DialogFrag_Problem_SingleFix}, will ask for fixing {@link EProblem} passed here
     *     right away,</li>
     *     <li>with some delay - when the <tt>dialogQueue</tt> is not empty; in such a case
     *     <tt>DialogFrag_Problem_SingleFix</tt> will check if the problem still persists before
     *     asking the user for fixing it, and will not show if the problem has been fixed by then.</li>
     * </ul>
     *
     * @see DialogFrag_Problem_SingleFix#DialogFrag_Problem_SingleFix()
     */
    private void scheduleProblemSingleFix(@NotNull EProblem problem) {
        scheduleDialog(false, brothersId_SingleFix(problem));
    }

    /**
     * Before use you must add case in {@link Dialogs#inject(DialogFragBase)} here - for the
     * Problems-dialog to set its problem-checking <tt>Callable</tt> in {@link DialogFrag_Problems#setCheckProblemArrCall(Callable)}
     * <br><br>
     * Showing a dialog here can be called by <tt>Dialogs</tt> :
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
     * @param messageAllFixedId If <tt>null</tt> then once all problems are fixed the dialog will
     *                          NOT show.
     *                          <br><br>
     * @see DialogFrag_Problems#DialogFrag_Problems()
     */
    private void scheduleProblemMultiFix(boolean showFirst,
                                         int messageFixProblemsId,
                                         @Nullable Integer messageAllFixedId) {
        scheduleDialog(
                showFirst,
                brothersId_Problems(messageFixProblemsId, messageAllFixedId));
    }

    /**
     * INFO DIALOGS
     */
    // ====================================================================================================================
    public synchronized void dlgCantCopyFromUnreadOrd() {
        scheduleDialog(true, brothersId_InfoMessage(R.string.dialog_info_cant_copy_unread_order));
    }

    public synchronized void infoZeroCurrOrders() {
        scheduleDialog(true, brothersId_InfoMessage(R.string.dialog_info_zero_curr_orders));
    }

    public synchronized void dlgShowAuthProgres() {
        scheduleDialog(false, brothersId_ProgressAuth());
    }


    /**
     * TRACKING DIALOGS
     */
    // ====================================================================================================================
    public synchronized void dlgLocTrackerStart() {
        scheduleDialog(true, brothersId_LocTrackerStart());
    }

    public synchronized void dlgLocTrackerStop() {
        scheduleDialog(true, brothersId_LocTrackerStop());
    }


    /**
     * DIALOGS ASKING FOR MULTI PROBLEMS FIX
     */
    // ====================================================================================================================
    public synchronized void askReminders() {
        scheduleReminders(false);
    }

    public synchronized void repeatReminders() {
        scheduleReminders(true);
    }

    private void scheduleReminders(boolean showFirst) {
        MyLog.v(TAG, "::::>> scheduleReminders()");
        scheduleProblemMultiFix(
                showFirst,
                R.string.dialog_reminders_with_problems,
                R.string.dialog_reminders_ok);
    }


    // ---------------------------------------------------------------------------------------------
    public synchronized void infoServerStatus() {
        scheduleInfoServerStatus(false);
    }

    public synchronized void repeatInfoServerStatus() {
        scheduleInfoServerStatus(true);
    }

    private void scheduleInfoServerStatus(boolean showFirst) {
        scheduleDialog(showFirst, brothersId_ServerStatus());
    }


    // ---------------------------------------------------------------------------------------------
    public synchronized void askFixLocating(boolean showFirst,
                                            int messageFixProblemsId,
                                            @Nullable Integer messageAllFixedId) {

        // We store custom elements of this dialog in reqsStorage because some problem fixes
        // navigate the user to Settings. While Settings are on the screen the app can get killed.
        // Since DialogFrag_MultiProblem calls itself back to front after a fix (see docs and code there)
        // we want to make sure that custom message and cancel-button requirement are observed on the
        // comeback, while we must not depend on RAM holding the params.
        reqsStorage.saveAskTrackingMsgId_FixProblems(messageFixProblemsId);
        reqsStorage.saveAskTrackingMsgId_AllFixed(messageAllFixedId);

        scheduleAskFixLocating(showFirst, messageFixProblemsId, messageAllFixedId);
    }

    public void repeatAskFixLocating() {
        // MyLog.d(TAG, "====>  Dialogs.repeatFixLocating");
        // We store custom elements of this dialog in reqsStorage because some problem fixes
        // navigate the user to Settings. While Settings are on the screen the app can get killed.
        // Since DialogFrag_MultiProblem calls itself back to front after a fix (see docs and code
        // there) we want to make sure that custom message and cancel-button requirement are
        // observed on the comeback, while we must not depend on RAM holding the params.
        int messageFixProblemsId = reqsStorage.readAskTrackingMsgId_FixProblems();
        @Nullable Integer messageAllFixedId = reqsStorage.readAskTrackingMsgId_AllFixed();

        // TODO 2: analyze if cancelButton is needed - use or remove the code in next line
        boolean withCancelButton = reqsStorage.isAskTrackingCancelButton();

        if (messageFixProblemsId == 0 || (messageAllFixedId != null && messageAllFixedId == 0))
            throw MException.get(EProdException.FAILED_TO_READ_ASK_TRACKING_MESSAGE_IDS, TAG);

        scheduleAskFixLocating(true, messageFixProblemsId, messageAllFixedId);
        // MyLog.d(TAG, "====>  Dialogs.dialogQueue: " + dialogQueue.size());
    }

    private void scheduleAskFixLocating(boolean showFirst,
                                        int messageFixProblemsId,
                                        @Nullable Integer messageAllFixedId) {
        scheduleDialog(
                showFirst,
                brothersId_FixLocating(messageFixProblemsId, messageAllFixedId));
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void dlgAskEnableNetwork() {
        scheduleAskEnableNetwork(false);
    }

    public void repeatAskEnableNetwork() {
        scheduleAskEnableNetwork(true);
    }

    private void scheduleAskEnableNetwork(boolean showFirst) {
        scheduleProblemMultiFix(
                showFirst,
                R.string.dialog_problems_network,
                R.string.dialog_problems_network_ok);
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void askEnableSending() {
        scheduleAskEnableSending(false);
    }

    public void repeatAskEnableSending() {
        scheduleAskEnableSending(true);
    }

    // TODO 1: TEST add test of showing dialog scheduleAskEnableSending
    private void scheduleAskEnableSending(boolean showFirst) {
        scheduleProblemMultiFix(
                showFirst,
                R.string.dialog_problems_sender_with_problems,
                R.string.dialog_problems_sender_ok);
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void dlgAskEnableCamera() {
        scheduleAskEnableCamera(false);
    }

    public void repeatAskEnableCamera() {
        scheduleAskEnableCamera(true);
    }

    private void scheduleAskEnableCamera(boolean showFirst) {
        scheduleProblemMultiFix(
                showFirst,
                R.string.dialog_problems_camera,
                R.string.dialog_problems_camera_ok);
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void dlgAskEnableGallery() {
        scheduleAskEnableGallery(false);
    }

    public void repeatAskEnableGallery() {
        scheduleAskEnableGallery(true);
    }

    private void scheduleAskEnableGallery(boolean showFirst) {
        scheduleProblemMultiFix(
                showFirst,
                R.string.dialog_problems_files,
                null);
    }

    // ---------------------------------------------------------------------------------------------
    public synchronized void dlgAskEnableAuth() {
        scheduleAskEnableAuth(false);
    }

    public void repeatAskEnableAuth() {
        scheduleAskEnableAuth(true);
    }

    private void scheduleAskEnableAuth(boolean showFirst) {
        scheduleProblemMultiFix(
                showFirst,
                R.string.dialog_problems_auth,
                R.string.dialog_problems_auth_ok);
    }

    /**
     * DIALOGS ASKING FOR DECISION OR DATA
     */
    // ====================================================================================================================
    public synchronized void askRodo() {
        scheduleDialog(true, brothersId_AskRodo());
    }

    public synchronized void askPhoneNo() {
        scheduleDialog(true, brothersId_AskPhoneNo());

        // TODO 9: after PHONE-NO first-time save | change saved-No to new number => immediately call AuthChecker
        //  to get new Firebase and password. Do NOT rely on MainLoop.checkRequirements() with this
        //  since that may not be called in a minute or so while we need to establish new auth IMMEDIATELY
    }

    public synchronized void askInstallGoogle() {
        scheduleProblemSingleFix(GOOGLE_MISSING);
    }

    public synchronized void askTurnOnGoogle() {
        scheduleProblemSingleFix(GOOGLE_OFF);
    }

    public synchronized void dlgAskPermissionsAll() {
        scheduleProblemSingleFix(PERMISSIONS_ANY_OFF);
    }

    public synchronized void dlgAskDoExit() {
        scheduleDialog(true, brothersId_AskDoExit());
    }

    public synchronized void dlgAskDoNotExit() {
        scheduleDialog(true, brothersId_AskDoNotExit());
    }
}
