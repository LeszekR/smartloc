package smartloc.truckPhone.info.infoForPhoneUser.controller.problems;

import android.content.Intent;

import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.features.orders.view.ActvOrdersAll;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.view.ActvMain;

public class ProblemFixer {

    public static void fix(Problems problem) {
        switch (problem) {

            // MESSAGE EVENT
            // ----------------------------------------------------------------------------------------------
            case MSG_NEW:
                fix_MSG_NEW();
                break;


            // ORDER EVENT
            // ----------------------------------------------------------------------------------------------
            case ORDER_NEW:
                fix_ORDER_NEW();
                break;


            // PERMISSIONS
            // ----------------------------------------------------------------------------------------------
            case PERMISSIONS_OFF:
                fix_PERMISSIONS_OFF();
                break;

            case PERMIS_CAMERA_OFF:
                fix_PERMIS_CAMERA_OFF();
                break;

            case PERMIS_FILES_OFF:
                fix_PERMIS_FILES_OFF();
                break;

            // APP PERSISTENT DATA STATE
            // ----------------------------------------------------------------------------------------------
            case DATA_WIPED:
                fix_DATA_WIPED();
                break;

            case RODO_MISSING:
                fix_RODO_MISSING();
                break;

            case PHONE_MISSING:
                fix_PHONE_MISSING();
                break;

            case PASSWORD_MISSING:
                fix_PASSWORD_MISSING();
                break;

            case FIREBASE_MISSING:
                fix_FIREBASE_MISSING();
                break;

            // SERVER AND CONNECTIVITY
            // ----------------------------------------------------------------------------------------------
            case SERVER_OUT:
                fix_SERVER_OUT();
                break;

            case SERVER_SMS_ONLY:
                fix_SERVER_SMS_ONLY();
                break;

            case SIGNAL_LOST:
                // user cannot fix it from within the app
                // fix_SIGNAL_LOST();
                break;

            case CONN_TIMEOUT:
                // user cannot fix it from within the app
                // fix_CONN_TIMEOUT();
                break;

            case SERV_NOT_FOUND:
                // user cannot fix it from within the app
                // fix_SERV_NOT_FOUND();
                break;

            case SERV_INTERNAL_ERR:
                // user cannot fix it from within the app
                // fix_SERV_INTERNAL_ERR();
                break;

            case PHONE_UNKNOWN:
                fix_PHONE_UNKNOWN();
                break;

            case ACTIV_WINDOW_EXPIRED:
                // user cannot fix it from within the app
                // fix_ACTIV_WINDOW_EXPIRED();
                break;

            case PASSWORD_REJECT:
                fix_PASSWORD_REJECT();
                break;


            // TRACKING
            // ----------------------------------------------------------------------------------------------
            case TRACKING_OFF:
                fix_TRACKING_OFF();
                break;

            case GPS_OFF:
                fix_GPS_OFF();
                break;

            case SWITCH_TO_GPS:
                fix_SWITCH_TO_GPS();
                break;

            case NETWORK_OFF:
                fix_NETWORK_OFF();
                break;


            // GOOGLE
            // ----------------------------------------------------------------------------------------------
            case GOOGLE_MISSING:
                fix_GOOGLE_MISSING();
                break;

            case GOOGLE_OFF:
                fix_GOOGLE_OFF();
                break;
        }
    }


    // MESSAGE EVENT
    // ----------------------------------------------------------------------------------------------
    private static void fix_MSG_NEW() {
        if (!AppState.isAppVisible()) {
            Intent intent = Main.getInstance().getPackageManager().getLaunchIntentForPackage("smartloc.truckPhone")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Main.getInstance().startActivity(intent);
        }

        if (!AppState.isMsgsVisible()) {
            Intent intent = new Intent(Main.getInstance(), ActvMessages.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Main.getInstance().startActivity(intent);
        }
        //     ... if not APP_ST.isAppVisible  => ... open app
        //     ... open MessagesActivity;
    }

    // ORDER EVENT
    // ----------------------------------------------------------------------------------------------
    private static void fix_ORDER_NEW() {
        if (!AppState.isAppVisible()) {
            Intent intent = Main.getInstance().getPackageManager().getLaunchIntentForPackage("smartloc.truckPhone")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Main.getInstance().startActivity(intent);
        }

        if (!AppState.isAllOrdersVisible()) {
            Intent intent = new Intent(Main.getInstance(), ActvOrdersAll.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Main.getInstance().startActivity(intent);
        }
        //     ... if not APP_ST.isAppVisible  => ... open app
        //     ... open ActvOrdersAll;
    }


    // PERMISSIONS
    // ----------------------------------------------------------------------------------------------
    private static void fix_PERMISSIONS_OFF() {
        //     PERMISSIONS.grantPermissions (null);
    }

    private static void fix_PERMIS_CAMERA_OFF() {
        //     PERMISSIONS.grantPermissions ({PERM_FILES});
    }

    private static void fix_PERMIS_FILES_OFF() {
        //     PERMISSIONS.grantPermissions ({PERM_CAMERA});
    }


    // APP PERSISTENT DATA STATE
    // ----------------------------------------------------------------------------------------------
    private static void fix_DATA_WIPED() {
        //     // BaseActv.onResume will open rodo and phone dialogs
        //     ... if not APP_ST.isAppVisible
        //         ... open app
        //     else
        //         ... return to app
    }

    private static void fix_RODO_MISSING() {
        //     THIS.fix_DATA_WIPED;
    }

    private static void fix_PHONE_MISSING() {
        //     THIS.fix_DATA_WIPED;
    }

    private static void fix_PASSWORD_MISSING() {
        //     THIS.fix_DATA_WIPED;
    }

    private static void fix_FIREBASE_MISSING() {
        //     UTILS.openSettings (Google);
    }


    // SERVER AND CONNECTIVITY
    // ----------------------------------------------------------------------------------------------
    private static void fix_SERVER_OUT() {
        //     ... if not APP_ST.isAppVisible  => ... open app
        //     Problems problems[] = APP_ST.checkForServer;
        //     INFO.showServerStatus(problems);
    }

    private static void fix_SERVER_SMS_ONLY() {
        //     ... if not APP_ST.isAppVisible  => ... open app
        //     problems[] = APP_ST.checkForServer;
        //     INFO.showServerStatus;
    }

//    private static void fix_SIGNAL_LOST() {
//        //     user cannot fix it from within the app
//    }
//    private static void fix_CONN_TIMEOUT() {
//        //     user cannot fix it from within the app
//    }
//    private static void fix_SERV_NOT_FOUND() {
//        //     user cannot fix it from within the app
//    }
//    private static void fix_SERV_INTERNAL_ERR() {
//        //     user cannot fix it from within the app
//    }

    private static void fix_PHONE_UNKNOWN() {
        //     INFO.askPhone;
        //     // VERIFY CORRECTION: bool hasPhone = APP_ST.hasPhoneNo
        //     // VERIFY CORRECTION: DIALOGS.dlgAskPhoneNo (hasPhone)
    }

//    private static void fix_ACTIV_WINDOW_EXPIRED() {
//        //     user cannot fix it from within the app
//    }

    private static void fix_PASSWORD_REJECT() {
        //     AUTH_CHECKER.refreshPassword;
    }


    // TRACKING
    // ----------------------------------------------------------------------------------------------
    private static void fix_TRACKING_OFF() {
        if (!AppState.isAppVisible()) {
            Intent intent = Main.getInstance().getPackageManager().getLaunchIntentForPackage("smartloc.truckPhone")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Main.getInstance().startActivity(intent);
        }

        if(!AppState.isMainActvVisible()) {
            Intent intent = new Intent(Main.getInstance(), ActvMain.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Main.getInstance().startActivity(intent);
        }
        //     ... if not APP_ST.isAppVisible  => open app
        //     ... show MainActivity;
    }

    private static void fix_GPS_OFF() {
        //     UTILS.openSettings (GPS);
    }

    private static void fix_SWITCH_TO_GPS() {
        //     UTILS.openSettings (GPS);
    }

    private static void fix_NETWORK_OFF() {
        //     UTILS.openSettings (WIFI, GSM_DATA);
    }


    // GOOGLE
    // ----------------------------------------------------------------------------------------------
    private static void fix_GOOGLE_MISSING() {
        //     ... go to GooglePlay ...
        //     ... if possible - open GooglePlay on GoogleServices / install;
    }

    private static void fix_GOOGLE_OFF() {
        //     UTILS.openSettings / Applications (GOOGLE);
    }
}
