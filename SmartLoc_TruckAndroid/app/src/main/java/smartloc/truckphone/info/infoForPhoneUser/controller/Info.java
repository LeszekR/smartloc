package smartloc.truckphone.info.infoForPhoneUser.controller;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForPhoneUser.view.sounds.Sound;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.view.ActvMain;

@Singleton
public class Info {

    private final String TAG = getClass().getSimpleName();

    private final AppState appState;
    private final Dialogs dialogs;
    private final Notifications notifications;
    private final Reminders reminders;
    private final Sound sound;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public Info(
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull Notifications notifications,
            @NotNull Reminders reminders,
            Sound sound/*,
            @NotNull ProblemFixer problemFixer,
            @NotNull LocActivator locActivator,
            @NotNull LocTracker locTracker*/) {

        this.appState = appState;
        this.dialogs = dialogs;
        this.notifications = notifications;
        this.reminders = reminders;
        this.sound = sound;

//        // Circular dependencies - must be done out of Dagger DI
//        problemFixer.setInfo(this);
//        locActivator.setInfo(this);
//        locTracker.setInfo(this);
    }

    // TODO 0: replace all calls to Info with external-thread subscription to Observer
    // <= extends OBSERVABLE () {
    // }
    // constructor () {
    //     THIS.subscribe (LOC_TRACKER);
    //     THIS.subscribe (MESSAGES);
    //     …. TODO 9: - list of subscribers;
    // }


    // MESSAGES
    // ==============================================================================================
    public void showNewMsg() {
        // TODO 9: - consider turning off NOTIFICATIONS playing sound on every showNotification
        //      if it irks the driver - play them remove if APP_ST.isAppVisible here;

        // TODO 2: add support for badges ICONS.addLaunchNewMsgsNo;

        if (!appState.isAppVisible())
            // TODO 0: TEST when app NOT visible then new msg
            //  + shows new-msg-notification
            //  + plays sound
            // notification will play sound
            notifications.showNewMessage();

        else {
            // TODO 0: TEST with app VISIBLE new msg
            //  + does not show notification
            //  + plays sound
            sound.playSound();

            if (appState.isMainActvVisible())
                // TODO 0: TEST when app VISIBLE and ActvMain VISIBLE then new msg
                //  + changes Messages-button to yellow
                //  + changes Messages-button text to text with "NEW MESSAGE"
                updateMainButtonMessages();

            else if (appState.isMsgsVisible()) {
                // TODO 0: implement update ActvMessages with new message
                // TODO 0: TEST when app VISIBLE + ActvMessgaes VISIBLE then new message
                //  + appears in ActvMessages
//                ((ActvMessages) appState.getCurrActivity()).showMessage...();
            }
        }
    }


    public void hideNewMsg() {
        // TODO 0: when new-message-notification SHOWN + new-msg notification SHOWING then READING new msg
        //  + cancels new-msg notification
        notifications.cancelNewMessage();

        if (appState.isMainActvVisible()) {
            // TODO 0: TEST when app VISIBLE + ActvMain VISIBLE then SHOWING new msg
            //  + changes Messages-button to green
            //  + changes Messages-button text to one WITHOUT "NEW MESSAGE"
            updateMainButtonMessages();
        }

        // TODO 2: add support for badges ICONS.addLaunchNewMsgsNo;
        // ICONS.decrLaunchNewMsgsNo;
    }

    private void updateMainButtonMessages() {
        ((ActvMain) appState.getCurrActivity()).updateMessagesButton();
    }


    // ORDERS
    // ==============================================================================================
    public void showNewOrder() {
        // TODO 2: add support for badges ICONS.addLaunchNewMsgsNo;

        if (!appState.isAppVisible())
            // TODO 0: TEST when app NOT visible then new order
            //  + shows new-order-notification
            //  + plays sound
            // notification will play sound
            notifications.showNewOrder();

        else {
            // TODO 0: TEST with app VISIBLE new order
            //  + does not show notification
            //  + plays sound
            sound.playSound();

            if (appState.isMainActvVisible())
                // TODO 0: TEST when app VISIBLE and ActvMain VISIBLE then new order
                //  + changes orders-all-button to yellow
                //  + changes orders-all-button text to text with "NEW ORDER"
                updateMainButtonOrdersAll();

            else if (appState.isAllOrdersVisible()) {
                // TODO 0: implement update ActvOrdersAll with new order
                // TODO 0: TEST when app VISIBLE + ActvOrdersAll VISIBLE then new order
                //  + appears in ActvOrdersAll
//                ((ActvMessages) appState.getCurrActivity()).showMessage...();
            }
        }
    }

    private void updateMainButtonOrdersAll() {
        ((ActvMain) appState.getCurrActivity()).updateOrdersAllButton();
    }

    public void hideNewOrder() {
        // TODO 0: when new-order notification SHOWING then OPENING new the order
        //  + cancels new-order notification
        notifications.cancelNewOrder();

        if (appState.isMainActvVisible()) {
            // TODO 0: TEST when app VISIBLE + ActvMain VISIBLE then OPENING new order
            //  + changes orders-all-button to green
            //  + changes orders-all-button text to one WITHOUT "NEW ORDER"
            updateMainButtonOrdersAll();
        }

        // TODO 2: add support for badges ICONS.addLaunchNewMsgsNo;
        // ICONS.decrLaunchNewMsgsNo;
    }

     public void noCurrentOrder () {
         dialogs.infoZeroCurrOrders();
     }

     public void noCopyFromUreadOrder () {
         dialogs.cantCopyFromUnreadOrd();
     }


    // SERVER STATUS
    // ==============================================================================================
    private void updateMainButtonServer() {
        ((ActvMain) appState.getCurrActivity()).updateOrdersAllButton();
    }

    // showServerStatus (problems[]) {
    //     if APP_ST.isAppVisible
    //         MAIN_ACTV.updateServerConnButt (problems);
    //         DIALOGS.dlgInfoServerStatus (problems[]);
    //     if APP_ST.isNetAvailable
    //         THIS.clearAskEnableNetwork;

    //     switch APP_ST.defServerStatus (problems)
    //     case: Enum.SERV_STATUS.HTTP_OK
    //         THIS.hideServerBad (SERVER_OUT);
    //         THIS.hideServerBad (SERVER_SMS_ONLY);
    //     case: Enum.SERV_STATUS.SMS_OK
    //         THIS.hideServerBad (SERVER_OUT);
    //         THIS.showServerBad (SERVER_SMS_ONLY);
    //     case: Enum.SERV_STATUS.OUT
    //         THIS.hideServerBad (SERVER_SMS_ONLY);
    //         THIS.showServerBad (SERVER_OUT);
    // }


    // private showServerBad (type) {
    //     REMINDERS.enableReminders (types[]);
    //     if not APP_ST.isAppVisible
    //         NOTIFICATIONS.showNotification (type)
    // }


    // private hideServerBad (type) {
    //     REMINDERS.disableReminders (types[]);
    //     NOTIFICATIONS.clearNotification (type)
    // }


    // SENDER
    // ==============================================================================================
    // askEnableSender (problems[], forceDialog) {
    //     if APP_ST.shouldShowDialog (Enum.dialogType.Sender_DLG, forceDialog)
    //         DIALOGS.askEnableSender (problems[]);
    // }


    // GOOGLE
    // ==============================================================================================
    // askGoogle (problem) {
    //     if APP_ST.isAppVisible
    //         DIALOGS.dlgAskGetGoogle (problem);
    //     else
    //         NOTIFICATIONS.showNotification (problem)
    //     REMINDERS.enableReminders (problems[]);
    // }


    // clearAskGoogle (problem) {
    //     REMINDERS.disableReminders (problems[]);
    //     NOTIFICATIONS.clearNotification (problem)
    // }


    // RODO
    // ==============================================================================================
    // infAskRodo () {
    //     if APP_ST.isAppVisible
    //         bool hasPhone = APP_ST.hasPhoneNo;
    //     DIALOGS.dlgAskRodo (hasPhone);
    //     else
    //         NOTIFICATIONS.showNotification (DATA_WIPED)
    // }


    // askPhone () {
    //     if APP_ST.isAppVisible
    //         bool hasPhone = APP_ST.hasPhoneNo;
    //     DIALOGS.dlgAskPhoneNo (hasPhone);
    //     else
    //         NOTIFICATIONS.showNotification (DATA_WIPED)
    // }


    // clearAskRodoPhone () {
    //     NOTIFICATIONS.clearNotification (DATA_WIPED)
    // }


    // TRACKING

    /**
     * TODO: implement properly along "Smartloc_projekt_UNKNOWN/track_status"
     * remove arg "trackActive"
     */
    public void askTrackingUpdateStatus(String txt, ProblemArr problems, boolean buttStop) {
        // TODO 9: replace temp mock with full implementation

        // TODO
        //  - circular dependency dialogs-> LocActitor - set it out of constructor
        if (appState.isMainActvVisible())
            ((ActvMain) appState.getCurrActivity()).updateTrackingButton();

        if (appState.isTrackingOn())
            notifications.cancelAskTracking();
        else
            notifications.showAskTracking();

        // TODO 9: - if:
        //  - tracking is off while should be on (order under way) - ask user for turning on and solving problems.
        //  - tracking is off while does not have to be on - do NOT ask the user for tracking and solving
        //  - tracking is on but problems stop it - ask user to solve the problems
        //  (follow "track_status" sheet in SmartLoc_project_01.xls)
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD,"checkForTracking", TAG);
        //     APP_ST.setLastTrackProblems (problems);
        //     APP_ST.isTrackingOn;
        //     APP_ST.isOrderUnderWay;
        //     APP_ST.isGpsOn;
        //     APP_ST.isNetAvailable;
        //     APP_ST.hasPermisLoc;
        //     APP_ST.isRodoAccepted;
        //     APP_ST.isAppVisible;
        //     APP_ST.isMainActvVisible;
        //     APP_ST.hasStatusIcon (other);
        //     APP_ST.apstHasNotification (type);
        //     APP_ST.hasReminder;
        //     APP_ST.isDialogShowing;
        //     (follow "track_status" sheet);
        //         ... DIALOGS.dlgAskEnableTracking ... txt, buttStop ... ...;
        //     (follow "track_status" sheet);
        //         ICONS.switchStatusIcon ... TRACKING_ON ..._OFF ...;
        //     (follow "track_status" sheet);
        //         ... for each problem if shouldNOTIFICATIONS.showNotification (problem)  ||NOTIFICATION.clearNotification (problem)  ...;
        //     (follow "track_status" sheet);
        //         ... for each problem if should REMINDERS.enableReminders (problems[])  || REMINDERS.disableReminders (problems[])  ...;
        //     (follow "track_status" sheet);
        //         ... THIS.updateButtonTracking  ...;
    }


    // askLocTrackerStart () {
    //     DIALOGS.dlgLocTrackerStart;
    // }


    // askLocTrackerStop () {
    //     DIALOGS.dlgLocTrackerStop;
    // }


    // NETWORK
    // ==============================================================================================
    // askEnableNetwork () {
    //     if APP_ST.isAppVisible& APP_ST.shouldShowDialog (Enum.dialogType.Network_DLG, true)
    //         DIALOGS.dlgAskEnableNetwork;
    //     else
    //         NOTIFICATIONS.showNotification (NETWORK_OFF)
    //     REMINDERS.enableReminders (NETWORK_OFF);
    // }

    // clearAskEnableNetwork () {
    //     NOTIFICATIONS.clearNotification (NETWORK_OFF)
    //     REMINDERS.disableReminders (NETWORK_OFF);
    // }


    // CAMERA
    // ==============================================================================================
    // askEnableCamera () {
    //     if APP_ST.isAppVisible
    //         DIALOGS.dlgAskEnableCamera;
    // }


    // askEnableFiles () {
    //     if APP_ST.isAppVisible
    //         DIALOGS.dlgAskEnableFiles;
    // }


    // PERMISSIONS
    // ==============================================================================================
    // askPermissionsAll () {
    //     if APP_ST.isAppVisible
    //         … DIALOGS   PERMISSIONS … show what needed;
    //     else
    //         NOTIFICATIONS.showNotification (PERMISSIONS_OFF)
    //     REMINDERS.enableReminders (PERMISSIONS_OFF);
    // }


    // clearAskPermissionsAll () {
    //     NOTIFICATIONS.clearNotification (PERMISSIONS_OFF)
    //     REMINDERS.disableReminders (PERMISSIONS_OFF);
    // }


    // infAskPermission (Enum.PROBLEMS permission) {
    //     DIALOGS.dlgAskPermission (permission);
    // }


    // AUTHENTICATION
    // ==============================================================================================
    // askAuthentication (problems[], hasFirebase) {
    //     if APP_ST.isAppVisible
    //         DIALOGS.dlgAskEnableAuth (problems[], hasFirebase);
    //     else
    //         NOTIFICATIONS.showNotification (PASSWORD_MISSING)
    //     REMINDERS.enableReminders (PASSWORD_MISSING);
    //     0;
    //     if not hasFirebase
    //         NOTIFICATIONS.showNotification (FIREBASE_MISSING)
    //     REMINDERS.enableReminders (FIREBASE_MISSING);
    // }


    // clearAskAuthentication (clearPassInfo) {
    //     NOTIFICATIONS.clearNotification (PASSWORD_MISSING)
    //     REMINDERS.disableReminders (PASSWORD_MISSING);
    //     if clearPassInfo
    //         NOTIFICATIONS.clearNotification (FIREBASE_MISSING)
    //     REMINDERS.disableReminders (FIREBASE_MISSING);
    // }


    // showAuthProgres (hasFireb, hasPass) {
    //     if APP_ST.isAuthStatusShowing
    //         ... dismiss DIALOGS.dlgInfoAuthStatus    // or instead of dismiss-show - just refresh it to new state following hasFireb and hasPass;
    //     if not hasFireb || not hasPass
    //         DIALOGS.dlgInfoAuthStatus (hasFireb, hasPass);
    // }


    // BUTTONS
    // ==============================================================================================
    // updateButtonTracking (status) {
    //     status = GREEN;
    //         MAIN_ACTV.showTrackingEnabledIcon;
    //     MAIN_ACTV.setButtonColor (tracking, GREEN);
    //     status =  YELLOW;
    //         MAIN_ACTV.showTrackingEnabledIcon;
    //     MAIN_ACTV.setButtonColor (tracking, YELLOW);
    //     status = RED;
    //         MAIN_ACTV.showTrackingDisabledIcon;
    //     MAIN_ACTV.setButtonColor (tracking, RED);
    // }


//    public void updateButtonMsgs() {
//        if (appState.isMainActvVisible())
//            ((ActvMain) appState.getCurrActivity()).updateMessagesButton();
//    }


    // updateButtonOrder () {
    //     if APP_ST.hasNewOrder
    //         MAIN_ACTV.showOrderNewIcon;
    //     MAIN_ACTV.setButtonColor (order, YELLOW);
    //     else
    //         MAIN_ACTV.hideOrderNewIcon;
    //     MAIN_ACTV.setButtonColor (order, GREEN);
    // }


    // REMINDERS
    // ==============================================================================================
    // DONE directly in MainLoop -> Reminders - to keep both call to showReminders and
    // Reminders successChecker in one place

    /**
     * Only to be called in {@link Notifications} from notification "Reminders".
     * <br><br>
     * (Other than that {@link Reminders#showReminders(ProblemArr, boolean)} should only be called by
     * {@link MainLoop} to guarantee their interval in <tt>MainLoop</tt> is properly maintained
     * and adjusted.)
     */
    public void notifShowReminder() {
        reminders.notifCheckShowReminders();
    }

    public void cancelNotifReminders() {
        notifications.cancelAskReminders();
    }

    public void showNotifReminders() {
        notifications.showAskReminders();
    }

    // infAskDoNotExit () {
    //     DIALOGS.dlgAskDoNotExit;
    // }

}
