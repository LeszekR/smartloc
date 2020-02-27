package smartloc.truckPhone.info.infoForPhoneUser.controller.problems;

import android.content.Intent;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.features.orders.view.ActvOrdersAll;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.view.ActvMain;


// =============================================================================================
@Singleton
public class ProblemFixer {

    private Main main;
    private AppState appState;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public ProblemFixer(
            @NonNull Main main,
            @NonNull AppState appState) {

        this.main = main;
        this.appState = appState;
    }

    // PUBLIC
    // =============================================================================================
    public void fix(Problems problem) {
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
    private void fix_MSG_NEW() {
        if (!appState.isAppVisible()) {
            Intent intent = main.getPackageManager().getLaunchIntentForPackage("smartloc.truckPhone")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            main.startActivity(intent);
        }

        if (!appState.isMsgsVisible()) {
            Intent intent = new Intent(main, ActvMessages.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            main.startActivity(intent);
        }
        //     ... if not APP_ST.isAppVisible  => ... open app
        //     ... open MessagesActivity;
    }

    // ORDER EVENT
    // ----------------------------------------------------------------------------------------------
    private void fix_ORDER_NEW() {
        if (!appState.isAppVisible()) {
            Intent intent = main.getPackageManager().getLaunchIntentForPackage("smartloc.truckPhone")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            main.startActivity(intent);
        }

        if (!appState.isAllOrdersVisible()) {
            Intent intent = new Intent(main, ActvOrdersAll.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            main.startActivity(intent);
        }
        //     ... if not APP_ST.isAppVisible  => ... open app
        //     ... open ActvOrdersAll;
    }


    // PERMISSIONS
    // ----------------------------------------------------------------------------------------------
    private void fix_PERMISSIONS_OFF() {
        //     PERMISSIONS.grantPermissions (null);
    }

    private void fix_PERMIS_CAMERA_OFF() {
        //     PERMISSIONS.grantPermissions ({PERM_FILES});
    }

    private void fix_PERMIS_FILES_OFF() {
        //     PERMISSIONS.grantPermissions ({PERM_CAMERA});
    }


    // APP PERSISTENT DATA STATE
    // ----------------------------------------------------------------------------------------------
    private void fix_DATA_WIPED() {
        //     // BaseActv.onResume will open rodo and phone dialogs
        //     ... if not APP_ST.isAppVisible
        //         ... open app
        //     else
        //         ... return to app
    }

    private void fix_RODO_MISSING() {
        //     THIS.fix_DATA_WIPED;
    }

    private void fix_PHONE_MISSING() {
        //     THIS.fix_DATA_WIPED;
    }

    private void fix_PASSWORD_MISSING() {
        //     THIS.fix_DATA_WIPED;
    }

    private void fix_FIREBASE_MISSING() {
        //     UTILS.openSettings (Google);
    }


    // SERVER AND CONNECTIVITY
    // ----------------------------------------------------------------------------------------------
    private void fix_SERVER_OUT() {
        //     ... if not APP_ST.isAppVisible  => ... open app
        //     Problems problems[] = APP_ST.checkForServer;
        //     INFO.showServerStatus(problems);
    }

    private void fix_SERVER_SMS_ONLY() {
        //     ... if not APP_ST.isAppVisible  => ... open app
        //     problems[] = APP_ST.checkForServer;
        //     INFO.showServerStatus;
    }

//    private void fix_SIGNAL_LOST() {
//        //     user cannot fix it from within the app
//    }
//    private void fix_CONN_TIMEOUT() {
//        //     user cannot fix it from within the app
//    }
//    private void fix_SERV_NOT_FOUND() {
//        //     user cannot fix it from within the app
//    }
//    private void fix_SERV_INTERNAL_ERR() {
//        //     user cannot fix it from within the app
//    }

    private void fix_PHONE_UNKNOWN() {
        //     INFO.askPhone;
        //     // VERIFY CORRECTION: bool hasPhone = APP_ST.hasPhoneNo
        //     // VERIFY CORRECTION: DIALOGS.dlgAskPhoneNo (hasPhone)
    }

//    private void fix_ACTIV_WINDOW_EXPIRED() {
//        //     user cannot fix it from within the app
//    }

    private void fix_PASSWORD_REJECT() {
        //     AUTH_CHECKER.refreshPassword;
    }


    // TRACKING
    // ----------------------------------------------------------------------------------------------
    private void fix_TRACKING_OFF() {
        if (!appState.isAppVisible()) {
            Intent intent = main.getPackageManager().getLaunchIntentForPackage("smartloc.truckPhone")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            main.startActivity(intent);
        }

        if (!appState.isMainActvVisible()) {
            Intent intent = new Intent(main, ActvMain.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            main.startActivity(intent);
        }
        //     ... if not APP_ST.isAppVisible  => open app
        //     ... show MainActivity;
    }

    private void fix_GPS_OFF() {
        //     UTILS.openSettings (GPS);
    }

    private void fix_SWITCH_TO_GPS() {
        //     UTILS.openSettings (GPS);
    }

    private void fix_NETWORK_OFF() {
        //     UTILS.openSettings (WIFI, GSM_DATA);
    }


    // GOOGLE
    // ----------------------------------------------------------------------------------------------
    private void fix_GOOGLE_MISSING() {
        //     ... go to GooglePlay ...
        //     ... if possible - open GooglePlay on GoogleServices / install;
    }

    private void fix_GOOGLE_OFF() {
        //     UTILS.openSettings / Applications (GOOGLE);
    }
}
