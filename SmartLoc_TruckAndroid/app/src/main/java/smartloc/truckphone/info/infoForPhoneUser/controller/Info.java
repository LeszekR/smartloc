package smartloc.truckphone.info.infoForPhoneUser.controller;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.utils.EPhoneSettings;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.info.infoForPhoneUser.model.EServerStatus;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_ProgressAuth;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForPhoneUser.view.sounds.Sound;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.main.controller.requirements.RequirementsProblems;
import smartloc.truckphone.main.view.ActvMain;
import smartloc.truckphone.main.view.ActvMainViewModel;
import smartloc.truckphone.main.view.DataButtonWithIcon;
import smartloc.truckphone.main.view.DataButtonWithText;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_NEVER;

@Singleton
public class Info {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    @Setter private ActvMainViewModel actvMainViewModel = null;
    private final AppState appState;
    private final Dialogs dialogs;
    private final GoogleGpsOnDialog googleGpsOnDialog;
    private final Notifications notifications;
    private final Reminders reminders;
    private final Sound sound;
    private final Util util;

    @Setter MainLoop mainLoop;

    private boolean calledFromReminders;

    // TODO 0: BEFORE GOING TO TODOs 1 - FIX ALL TESTS, CHECK APP WORKS NO ERRORS

    public Info(
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull GoogleGpsOnDialog googleGpsOnDialog,
            @NotNull Notifications notifications,
            @NotNull Reminders reminders,
            @NotNull Sound sound,
            @NotNull Util util) {

        this.appState = appState;
        this.dialogs = dialogs;
        this.googleGpsOnDialog = googleGpsOnDialog;
        this.notifications = notifications;
        this.reminders = reminders;
        this.sound = sound;
        this.util = util;

        googleGpsOnDialog.setInfo(this);
        dialogs.setInfo(this);
    }

    /**
     * Here we show next dialog from {@link Dialogs#dialogQueue} whenever it was halted because
     * Info called any screen from outside the app, so we had to async wait for our app to
     * come back to front. This happens whey we have just run GoogleGpsDialog, phone Settings, etc
     * and now we are coming back to our app.
     */
    public void showNextAppDialog() {
//        MyLog.i(TAG, "=====> showNextAppDialog 1");
//        if (dialogs.waitForAppResume) {
        MyLog.i(TAG, "=====> showNextAppDialog");
        dialogs.waitForAppResume = false;
//            dialogs.dlgShowRestoredOrNextDialog();
        dialogs.showNextDialog();
//        }
    }

    // MESSAGES */
    // =====================================================================================================================
    public void showNewMsg() {
        // TODO 3: add support for badges ICONS.addLaunchNewMsgsNo;

        // TODO 9: - consider turning off NOTIFICATIONS playing sound on every showNotification
        //      if it irks the driver - play them remove if appState.isAppVisible() here;

        if (!appState.isAppVisible())
            // TODO 2: TEST when app NOT visible then new msg
            //  + shows new-msg-notification
            //  + plays sound
            // notification will play sound
            notifications.showNewMessage();

        else {
            // TODO 2: TEST with app VISIBLE new msg
            //  + does not show notification
            //  + plays sound
            sound.playSound();

            // TODO 4: TEST when app VISIBLE and ActvMain VISIBLE then new msg
            //  + changes Messages-button to yellow
            //  + changes Messages-button text to text with "NEW MESSAGE"
            updateButtonMessages();

            if (appState.isMsgsVisible()) {
                // TODO 1: implement update ActvMessages with new message
                // TODO 1: TEST when app VISIBLE + ActvMessgaes VISIBLE then new message
                //  + appears in ActvMessages
//                ((ActvMessages) appState.getCurrActivity()).showMessage...();
            }
        }
    }

    public void hideNewMsg() {
        // TODO 2: when new-message-notification SHOWN + new-msg notification SHOWING then READING new msg
        //  + cancels new-msg notification
        notifications.cancelNewMessage();

        // TODO 2: TEST when app VISIBLE + ActvMain VISIBLE then SHOWING new msg
        //  + changes Messages-button to green
        //  + changes Messages-button text to one WITHOUT "NEW MESSAGE"
        updateButtonMessages();

        // TODO 3: add support for badges ICONS.addLaunchNewMsgsNo;
        // ICONS.decrLaunchNewMsgsNo;
    }


    // ORDERS */
    // =====================================================================================================================
    public void showNewOrder() {
        // TODO 3: add support for badges ICONS.addLaunchNewMsgsNo;

        if (!appState.isAppVisible())
            // TODO 2: TEST when app NOT visible then new order
            //  + shows new-order-notification
            //  + plays sound
            // notification will play sound
            notifications.showNewOrder();

        else {
            // TODO 2: TEST with app VISIBLE new order
            //  + does not show notification
            //  + plays sound
            sound.playSound();

            // TODO 2: TEST when app VISIBLE and ActvMain VISIBLE then new order
            //  + changes orders-all-button to yellow
            //  + changes orders-all-button text to text with "NEW ORDER"
            updateButtonOrdersAll();

            if (appState.isAllOrdersVisible()) {
                // TODO 1: implement update ActvOrdersAll with new order
                // TODO 1: TEST when app VISIBLE + ActvOrdersAll VISIBLE then new order
                //  + appears in ActvOrdersAll
//                ((ActvMessages) appState.getCurrActivity()).showMessage...();
            }
        }
    }

    public void hideNewOrder() {
        // TODO 2: when new-order notification SHOWING then OPENING new the order
        //  + cancels new-order notification
        notifications.cancelNewOrder();

        // TODO 2: TEST when app VISIBLE + ActvMain VISIBLE then OPENING new order
        //  + changes orders-all-button to green
        //  + changes orders-all-button text to one WITHOUT "NEW ORDER"
        updateButtonOrdersAll();

        // TODO 3: add support for badges ICONS.addLaunchNewMsgsNo;
        // ICONS.decrLaunchNewMsgsNo;
    }

    public void noCurrentOrder() {
        dialogs.infoZeroCurrOrders();
    }

    public void cantCopyFromUnreadOrder() {
        dialogs.dlgCantCopyFromUnreadOrd();
    }


    // SERVER STATUS */
    // =====================================================================================================================
    public void showServerStatus(@Nullable ProblemArr problems) {

        // TODO 1: TEST when app is visible
        //  - server-button is updated
        //  - server-status dialog is shown
        buttonServerUpdate(problems);

        // If app is visible - immediately show the user the server status
        if (appState.isAppVisible()) {
            // infoServerStatus() will show dialog which will check the problems by itself
            // This is necessary since the dialog may not be first in Dialogs.dialogQueue and then,
            // between this call and actual showing the dialog the problems may have changed or
            // even been all fixed
            dialogs.infoServerStatus();
        }

        // TODO 2: TEST when notif askNetwork showing + now net available then notif gets cancelled
        if (appState.isNetAvailable())
            clearAskEnableNetwork();

        // CASE 1: problems == null
        // If server problems existed before and now are fixed:
        // - Reminders will check current problems on their next call and they will not show
        // - remindersDialog-notification will be cancelled by MainLoop in next call to runAllTasks()
        // (In case the notification persists while all problems were solved - tapping it will show
        // dialog "All problems are fixed now")

        // TODO 2: TEST when problems not null then
        //  + Reminders.showRemindersDialog is called
        //  + notification askReminders is shown
        // CASE 2: problems != null
        if (problems != null) {
            if (appState.isAppVisible())
                reminders.showReminders(problems, true);
            else
                notifications.showAskReminders();
        } else
            checkCancelRemindersNotif();
    }

    // SENDER
    // =====================================================================================================================
    public void askEnableSender(@NotNull ProblemArr problems) {
        dialogs.repeatAskEnableSending();
    }


    // GOOGLE */
    // =====================================================================================================================
    // TODO 2: TEST all cases of askGoogle()
    public void askGoogle() {
        if (appState.isAppVisible())
            if (!appState.isGoogleInstalled())
                dialogs.askInstallGoogle();
            else
                dialogs.askTurnOnGoogle();
        else
            notifications.showAskReminders();
    }

    // TODO 2: TEST clearAskGoogle()
    public void clearAskGoogle() {
        checkCancelRemindersNotif();
    }

    private void checkCancelRemindersNotif() {
        if (appState.checkForReminders() == null) {
            dialogs.dropDialog(Reminders.makeBrotherRemindersName());
            notificationRemindersShowCancel(false);
        }
    }

    // TODO 2: TEST consider testing all methods below, create necessary tests - for those
    //  whose actions are not tested as part of functional tests

    // RODO */
    // ====================================================================================================================
    public void infAskRodo() {
        if (appState.isAppVisible())
            dialogs.askRodo();
        else
            notifications.showAskReminders();
    }

    public void askPhone() {
        if (appState.isAppVisible())
            dialogs.askPhoneNo();
        else
            notifications.showAskReminders();
    }

    public void clearAskRodoPhone() {
        checkCancelRemindersNotif();
    }


    // ====================================================================================================================
    public void openPhoneSettingsToFix(@NotNull EPhoneSettings ePhoneSettings) {
        startWaitForAppResume();
        util.openPhoneSettings(ePhoneSettings);
    }


    // TRACKING
    // ====================================================================================================================
    // TODO 9: - if:
    //  - tracking is off while should be on (order under way) - ask user for turning on and solving problems.
    //  - tracking is off while does not have to be on - do NOT ask the user for tracking and solving
    //  (follow "track_status" sheet in SmartLoc_project_01.xls)

    // TODO 2: probably introduce "synchronized" to many methods - analyze it

    // TODO 0: instr test all scenarios of showing GPS-on and askTracking dialogs +
    //  update-tracking-status in UI - test by calling from top: MainLoop, Messages, Orders,
    //  LocActivator, HttpReceiver - etc
    // TODO 0: test - or check/refactor existing test: trackingAskUpdateStatus()

    private enum EAskFixLocating {
        DONT_ASK_LOCATING_FIX,
        ASK_TRACKING_FIX_FIRST,
        ASK_PROBLEMS_FIX_SKIP_TRACKING
    }

    /**
     * 1. Shows Google "Turn on GPS" dialog
     * <br>
     * 2. Then on async result calls
     * {@link Info#updateUiAll} which
     * updates tracking status in whole app (notification, tracking button).
     */
    public void askGpsNoDialog() {
        calledFromReminders = true;
        askGoogleGps(0, 0, DIALOG_NEVER);
    }

    /**
     * If GPS is off - calls {@link GoogleGpsOnDialog#googleAskGpsOn(int, int, EShowAskTracking)}.
     * In case any problems other than gps-off are found also <tt>trackingAskUpdateStatus(...)</tt>
     * will be called there.
     * <br><br>
     * Else calls {@link Info#updateUiAll}
     */
    public void askGpsAndProblemsFix(int messageFixProblemsId,
                                     int messageAllFixedId,
                                     @NotNull EShowAskTracking eShowProblems,
                                     boolean shouldUpdateUi) {

        MyLog.d(TAG, "=====> askGpsAndProblemsFix");

        // googleGpsOnDialog.googleAskGpsOn() will async call askFixTrackingLocating()
        if (shouldShowGoogleGpsDialog())
            askGoogleGps(
                    messageFixProblemsId,
                    messageAllFixedId,
                    eShowProblems);
        else
            askFixTrackingLocating(
                    messageFixProblemsId,
                    messageAllFixedId,
                    appState.checkAllRequirements(),
                    eShowProblems,
                    shouldUpdateUi);
    }

    private void askGoogleGps(int messageFixProblemsId, int messageAllFixedId, @NotNull EShowAskTracking eShowProblems) {
        MyLog.d(TAG, "=====> askGoogleGps");
        startWaitForAppResume();
        googleGpsOnDialog.googleAskGpsOn(
                messageFixProblemsId,
                messageAllFixedId,
                eShowProblems);
    }

//    public void updateUiAllNoDialog(@NotNull RequirementsProblems allProblems) {
//        updateUiAll(allProblems);
////        updateUiAll(0, 0, allProblems, DIALOG_NEVER);
//    }

    /**
     * Updates tracking status for the user:
     * <ul>
     *     <li>shows/dismisses notification</li>
     *     <li>sets tracking-button color</li>
     *     <li>in some cases (depending on relation between <tt>problems</tt> and
     *     <tt>eShowAskTracking</tt>) shows dialog that asks the user to fix the problems</li>
     * </ul>
     *
     * @param allProblems      all currently persisting {@link EProblem}s for reminders
     * @param eShowAskTracking controls when to show the ask-fix-problems dialog
     *                         <br><br>
     */
    public void updateUiAll(/*int messageFixProblemsId,
                            @Nullable Integer messageAllFixedId,*/
            @NotNull RequirementsProblems allProblems/*,
                            @NotNull EShowAskTracking eShowAskTracking*/) {

        MyLog.d(TAG, "=====> updateUiAll");

        notificationTrackingShowCancel(appState.isTrackingOn());

        notificationGpsShowCancel(appState.isGpsOn());

        // Reminders notification is shown/cancelled independently of reminders dialog. It is shown
        // always when even one reminder problem is found and cancelled when none is.
        notificationRemindersShowCancel(!util.isArrayEmpty(allProblems.reminderProblems));

        buttonTrackingUpdate(allProblems.locatingProblems);

        buttonServerUpdate(allProblems.serverProblems);

//        askFixTrackingLocating(messageFixProblemsId, messageAllFixedId, allProblems, eShowAskTracking);

        calledFromReminders = false;
    }

    public void askFixTrackingLocating(
            int messageFixProblemsId,
            @Nullable Integer messageAllFixedId,
            @NonNull RequirementsProblems allProblems,
            @NonNull EShowAskTracking eShowAskTracking,
            boolean shouldUpdateUi) {

        MyLog.i(TAG, "=====>  askFixTrackingLocating 1");

        if (calledFromReminders)
            return;

        MyLog.i(TAG, "=====>  askFixTrackingLocating - 2");

        // If there are locatingProblems we do not show dialog fixLocating here because
        // - either the app is not visible
        // - or remindersDialog will show the locatingProblems just now if locating problem list has
        // just changed (Reminders will not show if the locatingProblems have not changed and it is
        // still not time to repeat remindersDialog dialog after it was last shown)
//        if (appState.isAppVisible()) {
        if (shouldShowAskEnableLocating(eShowAskTracking, allProblems.locatingProblems)) {
            if (shouldShowLocTrackerStart(eShowAskTracking))
                dialogs.dlgLocTrackerStart();
            else if (shouldShowAskFixLocating(eShowAskTracking, allProblems.locatingProblems))
                dialogs.askFixLocating(true, messageFixProblemsId, messageAllFixedId);
            else if (shouldUpdateUi)
                updateUiAll(allProblems);
        } else if (shouldUpdateUi)
            updateUiAll(allProblems);
    }

    public boolean shouldShowGoogleGpsDialog() {
        return appState.isAppVisible() && !appState.isGpsOn();
    }

    private boolean shouldShowAskEnableLocating(@NotNull EShowAskTracking eShowAskTracking, @Nullable ProblemArr problems) {
        switch (eShowAskTracking) {
            case DIALOG_NEVER:
                return false;

            case DIALOG_ALWAYS:
                return true;

            case DIALOG_IF_HAS_PROBLEMS:
                return !util.isArrayEmpty(problems);

            case DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF: {
                if (problems == null)
                    return false;
                if (problems.size() == 0)
                    return false;
                return problems.size() != 1 || !problems.contains(EProblem.TRACKING_OFF);
            }
            case DIALOG_IF_TRACKING_ON_BUT_HAS_PROBLEMS: {
                if (problems == null)
                    return false;
                if (problems.size() == 0)
                    return false;
                if (!appState.isTrackingOn())
                    return appState.hasFreshLocationRequest();
                return problems.size() != 1 || !problems.contains(EProblem.TRACKING_OFF);
            }
            default:
                throw MException.get(EProdException.SWITCH_MISSING_CASE, "shouldShowAskEnableLocating(...)");
        }
    }

    private boolean shouldShowLocTrackerStart(@NotNull EShowAskTracking eShowAskTracking) {
        switch (eShowAskTracking) {
            case DIALOG_ALWAYS:
            case DIALOG_IF_HAS_PROBLEMS:
                return !appState.isTrackingOn();

            case DIALOG_NEVER:
            case DIALOG_IF_TRACKING_ON_BUT_HAS_PROBLEMS:
            case DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF:
                return false;

            default:
                throw MException.get(EProdException.SWITCH_MISSING_CASE, "shouldShowLocTrackerStart(...)");
        }
    }

    private boolean shouldShowAskFixLocating(@NotNull EShowAskTracking eShowProblems, @Nullable ProblemArr problems) {

        if (problems == null)
            return false;

//        // tracking is on and there are more problems than just GPS off
//        if (appState.isTrackingOn())
//            return !problems.containsOnly(EProblem.GPS_OFF);

        // tracking is OFF on purpose but there are other problems which will prevent it from enabling
        if (eShowProblems.equals(DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF))
            return !problems.containsOnly(EProblem.TRACKING_OFF);

        // there are problems which will prevent locating now or on tracking auto-start
        return true;
    }

    public void askLocTrackerStart(boolean calledFromReminders) {
        this.calledFromReminders = calledFromReminders;
        dialogs.dlgLocTrackerStart();
    }

    public void askLocTrackerStop() {
        dialogs.dlgLocTrackerStop();
    }

    public void buttonTrackingUpdate(@Nullable ProblemArr problems) {
        if (actvMainViewModel == null)
            return;

        int textId, colorId;

        if (!appState.isTrackingOn()) {
            textId = R.string.button_main_tracking_enable;
            colorId = R.color.background_button_main_alarm;
        } else if (!appState.isLocatingAvailable(problems)) {
            textId = R.string.button_main_tracking_disable_or_fix;
            colorId = R.color.background_button_main_alarm;
        } else if (!appState.isGpsOn() && appState.isNetAvailable()) {
            textId = R.string.button_main_tracking_disable_or_fix;
            colorId = R.color.background_button_main_warning;
        } else {
            textId = R.string.button_main_tracking_disable;
            colorId = R.color.background_button_main_ok;
        }
        actvMainViewModel.updateButtonTracking(new DataButtonWithText(textId, colorId));
    }

    // TODO 1: TEST
    //  - server status showing bad + server now is ok => updates server button to green + shows dialog server ok
    //  - server status showing ok + server now is ok => shows dialog server ok
    //  - server status showing bad + server now is ok => updates server button to red + shows dialog server bad
    //  - server status showing bad + server now is bad => shows dialog server bad
    public void buttonServerUpdate(@Nullable ProblemArr problems) {
        if (actvMainViewModel == null)
            return;

        EServerStatus serverStatus = appState.getServerStatus(problems);

        int iconId, colorId;
        switch (serverStatus) {
            case HTTP_OK:
                iconId = R.drawable.icons8_online_48;
                colorId = R.color.background_button_main_ok;
                break;
            case SMS_OK:
                iconId = R.drawable.icons8_online_48;
                colorId = R.color.background_button_main_warning;
                break;
            case OUT:
            default:
                iconId = R.drawable.icons8_offline_48;
                colorId = R.color.background_button_main_alarm;
        }
        actvMainViewModel.updateButtonServer(new DataButtonWithIcon(iconId, colorId));
    }

    // TODO 1: TEST updateButtonMessages()
    public void updateButtonMessages() {
        if (actvMainViewModel == null)
            return;

        int textId;
        Integer colorId;
        if (appState.hasNewMsg()) {
            textId = R.string.button_main_messages_new;
            colorId = R.color.background_button_main_warning;
        } else {
            textId = R.string.button_main_messages;
            colorId = null;
        }
        actvMainViewModel.updateButtonMessages(new DataButtonWithText(textId, colorId));
    }

    // TODO 1: TEST updateButtonOrdersAll()
    public void updateButtonOrdersAll() {
        if (actvMainViewModel == null)
            return;

        int textId;
        Integer colorId;
        if (appState.hasNewOrder()) {
            textId = R.string.button_main_all_orders_new;
            colorId = R.color.background_button_main_warning;
        } else {
            textId = R.string.button_main_all_orders;
            colorId = null;
        }
        actvMainViewModel.updateButtonOrders(new DataButtonWithText(textId, colorId));
    }

    // NETWORK */
    // =====================================================================================================================
    public void askEnableNetwork() {
        if (appState.isAppVisible())
            dialogs.dlgAskEnableNetwork();
        else
            notifications.showAskNetwork();
    }

    public void clearAskEnableNetwork() {
        notifications.cancelAskNetwork();
    }


    // CAMERA */
    // =====================================================================================================================
    public void askEnableCamera() {
        if (appState.isAppVisible())
            dialogs.dlgAskEnableCamera();
    }

    public void askEnableGallery() {
        if (appState.isAppVisible())
            dialogs.dlgAskEnableGallery();
    }


    // PERMISSIONS */
    // =====================================================================================================================
    public void askPermissionsAll() {
        if (appState.isAppVisible())
            dialogs.dlgAskPermissionsAll();
        else
            notifications.showAskReminders();
    }

    public void clearAskPermissionsAll() {
        checkCancelRemindersNotif();
    }

    // TODO 1: remove after full implementation if proves it redundant - for now only necessary for
    //  Permissions.checkAskPermission() which only is used while trying to add photo from gallery
    //  to message - but this is already solved with Dialogs.dlgAskEnableGallery()
    //  Is infAskPermission necessary at all? If so - add case in ProblemFixer for each single
    //  permission that got don't-ask-again, etc
//     public void infAskPermission (EProblem permissionProblem) {
////         dialogs.askPermission (permissionProblem);
//     }


    // MAINLOOP_AUTHENTICATION */
    // =====================================================================================================================
    public void askAuthentication() {
        if (appState.isAppVisible())
            dialogs.dlgAskEnableAuth();
        else
            notifications.showAskReminders();
    }

    public void clearAskAuthentication() {
        checkCancelRemindersNotif();
    }

    public void showAuthProgres() {
        if (dialogs.getDialogShowingNow() instanceof DialogFrag_ProgressAuth)
            return;
        dialogs.dlgShowAuthProgres();
    }


    // MAINLOOP_REMINDERS */
    // =====================================================================================================================
    // DONE directly in MainLoop -> Reminders - to keep both call to showRemindersDialog and
    // Reminders successChecker in one place
    public boolean shouldRunRemindersNow(@Nullable ProblemArr reminderProblems) {
        return reminders.shouldRunRemindersNow(reminderProblems);
    }

    /**
     * Must ONLY to be called in {@link ActvMain} by notification created in {@link Notifications#showAskReminders()}.
     * <br><br>
     * (Other than that {@link Reminders#showReminders(ProblemArr, boolean)} should only be called by
     * {@link MainLoop} to guarantee their interval in <tt>MainLoop</tt> is properly maintained
     * and adjusted.)
     */
    public void actionNotifShowReminders() {
        reminders.checkShowReminders();
    }

    public void showRemindersDialog(@Nullable ProblemArr reminderProblems) {
        reminders.showReminders(reminderProblems, false);
    }

    public void notificationRemindersShowCancel(boolean hasReminderProblems) {
        if (hasReminderProblems)
            notifications.showAskReminders();
        else
            notifications.cancelAskReminders();
    }

    private void notificationGpsShowCancel(boolean isGpsOn) {
        if (isGpsOn)
            notifications.cancelAskGps();
        else
            notifications.showAskGps();
    }

    private void notificationTrackingShowCancel(boolean isTrackingOn) {
        if (isTrackingOn)
            notifications.cancelAskTracking();
        else
            notifications.showAskTracking();
    }

    public void askDoExit() {
        dialogs.dlgAskDoExit();
    }

    public void askDoNotExit() {
        dialogs.dlgAskDoNotExit();
    }

    // Dialogs API
    public boolean noDialogOnTop() {
        return dialogs.dlgNoDialogOnTop();
    }

    public void showRestoredOrNextDialog() {
        dialogs.dlgShowRestoredOrNextDialog();
    }

    public void startWaitForAppResume() {
        MyLog.d(TAG, "=====> startWaitForAppResume: SMARTLOC-THREAD");
        dialogs.waitForAppResume = true;
    }

    public boolean isWaitForAppResume() {
        return dialogs.waitForAppResume;
    }
}
