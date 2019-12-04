package smartloc.truckPhone.info.infoForPhoneUser.controller.problems;

public class ProblemFixer {

    public static void fix (Problems problem) {
        switch (problem) {
            case MSG_NEW:
                fixMsgNew();
                break;
            case ORDER_NEW:
                fixOrderNew();
                break;
            // TODO - all remaining enum cases
            // ...
        }
    }


    // MESSAGE EVENT
    // ----------------------------------------------------------------------------------------------
     private static void fixMsgNew () {
//         if not APP_ST.isAppVisible  => open app
//         open MessagesActivity;
     }

    // ORDER EVENT
    // ----------------------------------------------------------------------------------------------
     private static void fixOrderNew () {
//         if not APP_ST.isAppVisible  => open app
//         open ActvOrdersAll;
     }


    // PERMISSIONS
    // ----------------------------------------------------------------------------------------------
    // Fix_PERMISSIONS_OFF () {
    //     PERMISSIONS.grantPermissions (null);
    // }

    // Fix_PERMIS_CAMERA_OFF () {
    //     PERMISSIONS.grantPermissions ({PERM_FILES});
    // }

    // Fix_PERMIS_FILES_OFF () {
    //     PERMISSIONS.grantPermissions ({PERM_CAMERA});
    // }


    // APP PERSISTENT DATA STATE
    // ----------------------------------------------------------------------------------------------
    // Fix_DATA_WIPED () {
    //     if not APP_ST.isAppVisible
    //         open app(BaseActv onResume will open rodo and phone dialogs);
    //     else
    //         return to app(BaseActv onResume will open rodo and phone dialogs);
    // }

    // Fix_RODO_MISSING () {
    //     THIS.Fix_DATA_WIPED;
    // }

    // Fix_PHONE_MISSING () {
    //     THIS.Fix_DATA_WIPED;
    // }

    // Fix_PASSWORD_MISSING () {
    //     THIS.Fix_DATA_WIPED;
    // }

    // Fix_FIREBASE_MISSING () {
    //     UTILS.openSettings (Google);
    // }


    // SERVER AND CONNECTIVITY
    // ----------------------------------------------------------------------------------------------
    // Fix_SERVER_OUT () {
    //     if not APP_ST.isAppVisible  => open app
    //     problems[] = APP_ST.checkForServer;
    //     INFO.showServerStatus;
    //     // VERIFY CORRECTION: DIALOGS.dlgInfoServerStatus
    // }

    // Fix_SERVER_SMS_ONLY () {
    //     if not APP_ST.isAppVisible  => open app
    //     problems[] = APP_ST.checkForServer;
    //     INFO.showServerStatus;
    //     // VERIFY CORRECTION: DIALOGS.dlgInfoServerStatus
    // }

    // Fix_SIGNAL_LOST () {
    //     null;
    // }

    // Fix_CONN_TIMEOUT () {
    //     null;
    // }

    // Fix_SERV_NOT_FOUND () {
    //     null;
    // }

    // Fix_SERV_INTERNAL_ERR () {
    //     null;
    // }

    // Fix_PHONE_UNKNOWN () {
    //     INFO.askPhone;
    //     // VERIFY CORRECTION: bool hasPhone = APP_ST.hasPhoneNo
    //     // VERIFY CORRECTION: DIALOGS.dlgAskPhoneNo (hasPhone)
    // }

    // Fix_ACTIV_WINDOW_EXPIRED () {
    //     null;
    // }

    // Fix_PASSWORD_REJECT () {
    //     AUTH_CHECKER.refreshPassword;
    // }


    // TRACKING
    // ----------------------------------------------------------------------------------------------
    // Fix_TRACKING_OFF () {
    //     if not APP_ST.isAppVisible  => open app
    //     … show MainActivity;
    // }

    // Fix_GPS_OFF () {
    //     UTILS.openSettings (GPS);
    // }

    // Fix_SWITCH_TO_GPS () {
    //     UTILS.openSettings (GPS);
    // }

    // Fix_NETWORK_OFF () {
    //     UTILS.openSettings (WIFI, GSM_DATA);
    // }


    // GOOGLE
    // ----------------------------------------------------------------------------------------------
    // Fix_GOOGLE_MISSING () {
    //     … go to GooglePlay … if possible - open GooglePlay on GoogleServices install;
    // }

    // Fix_GOOGLE_OFF () {
    //     UTILS.openSettings / Applications (GOOGLE);
    // }
}
