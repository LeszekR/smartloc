package smartloc.truckphone.info.infoForPhoneUser.controller.problems;

import android.content.Intent;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.messages.view.ActvMessages;
import smartloc.truckphone.features.orders.view.ActvOrdersAll;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;

/**
 * All fix-methods are <tt>protected</tt> only for <tt>MockProblemFixer</tt> to mock them for tests.
 */
@Singleton
public class ProblemFixer {


    private final String TAG = getClass().getSimpleName();

    private final Main main;
    protected final AppState appState;
    protected final Info info;
    protected final LocActivator locActivator;
//    @Setter protected Info info;


    public ProblemFixer(
            @NonNull Main main,
            @NonNull AppState appState,
            @NonNull Info info,
            @NonNull LocActivator locActivator) {
        this.main = main;
        this.appState = appState;
        this.info = info;
        this.locActivator = locActivator;
    }

    // PUBLIC
    // ==============================================================================================
    public void fix(EProblem problem) {

//        // By the time askFixProblems dialog appears (possibly after some waiting in Dialogs.dialogQueue)
//        // this problem may have been fixed - so we will just skip fixing it again
//        if (!appState.hasProblem(problem))
//            return;


        switch (problem) {

            // MESSAGE EVENT
            case MESSAGE_NEW:
                fix_MSG_NEW();
                break;

            // ORDER EVENT
            case ORDER_NEW:
                fix_ORDER_NEW();
                break;

            // PERMISSIONS
            case PERMISSIONS_ANY_OFF:
                fix_PERMISSIONS_OFF();
                break;
            case PERMISSION_CAMERA_OFF:
                fix_PERMIS_CAMERA_OFF();
                break;
            case PERMISSION_FILES_OFF:
                fix_PERMIS_FILES_OFF();
                break;

            // APP PERSISTENT DATA STATE
            case DATA_WIPED:
                fix_DATA_WIPED();
                break;
            case RODO_DENIED:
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
            case SERVER_OUT:
                fix_SERVER_OUT();
                break;
            case SERVER_SMS_ONLY:
                fix_SERVER_SMS_ONLY();
                break;
            case SIGNAL_LOST:
                // user cannot fix it from within the app
                fix_SIGNAL_LOST();
                break;
            case HTTP_CONN_TIMEOUT:
                // user cannot fix it from within the app
                // fix_CONN_TIMEOUT();
                break;
            case HTTP_SERV_NOT_FOUND:
                // user cannot fix it from within the app
                // fix_SERV_NOT_FOUND();
                break;
            case SERV_INTERNAL_ERR:
                // user cannot fix it from within the app
                // fix_SERV_INTERNAL_ERR();
                break;
            case SERV_PHONE_UNKNOWN_TO_SERVER:
                fix_PHONE_UNKNOWN();
                break;
            case SERV_ACTIVATE_WINDOW_EXPIRED:
                // user cannot fix it from within the app
                // fix_ACTIV_WINDOW_EXPIRED();
                break;
            case SERV_PASSWORD_REJECT:
                fix_PASSWORD_REJECT();
                break;

            // TRACKING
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
            case GOOGLE_MISSING:
                fix_GOOGLE_MISSING();
                break;
            case GOOGLE_OFF:
                fix_GOOGLE_OFF();
                break;

            default:
                throw MException.get(EProdException.SWITCH_MISSING_CASE, problem.name());
        }
    }


    // MESSAGE EVENT
    protected void fix_MSG_NEW() {
        if (!appState.isAppVisible()) {
            Intent intent = main.getPackageManager().getLaunchIntentForPackage("smartloc.truckphone")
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
    protected void fix_ORDER_NEW() {
        if (!appState.isAppVisible()) {
            Intent intent = main.getPackageManager().getLaunchIntentForPackage("smartloc.truckphone")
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

    protected void fix_PERMISSIONS_OFF() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     PERMISSIONS.grantPermissions (null);
    }

    protected void fix_PERMIS_CAMERA_OFF() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     PERMISSIONS.grantPermissions ({PERM_FILES});
    }

    protected void fix_PERMIS_FILES_OFF() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     PERMISSIONS.grantPermissions ({PERM_CAMERA});
    }


    // APP PERSISTENT DATA STATE

    protected void fix_DATA_WIPED() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     // BaseActv.onResume will open rodo and phone dialogs
        //     ... if not APP_ST.isAppVisible
        //         ... open app
        //     else
        //         ... return to app
    }

    protected void fix_RODO_MISSING() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     THIS.fix_DATA_WIPED;
    }

    protected void fix_PHONE_MISSING() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     THIS.fix_DATA_WIPED;
    }

    protected void fix_PASSWORD_MISSING() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     THIS.fix_DATA_WIPED;
    }

    protected void fix_FIREBASE_MISSING() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     UTILS.openSettings (Google);
    }


    // SERVER AND CONNECTIVITY

    protected void fix_SERVER_OUT() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     ... if not APP_ST.isAppVisible  => ... open app
        //     EProblem problems[] = APP_ST.checkForServer;
        //     INFO.showServerStatus(problems);
    }

    protected void fix_SERVER_SMS_ONLY() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     ... if not APP_ST.isAppVisible  => ... open app
        //     problems[] = APP_ST.checkForServer;
        //     INFO.showServerStatus;
    }

    protected void fix_SIGNAL_LOST() {
        //     user cannot fix it from within the app
    }
//    protected void fix_CONN_TIMEOUT() {
//        //     user cannot fix it from within the app
//    }
//    protected void fix_SERV_NOT_FOUND() {
//        //     user cannot fix it from within the app
//    }
//    protected void fix_SERV_INTERNAL_ERR() {
//        //     user cannot fix it from within the app
//    }

    protected void fix_PHONE_UNKNOWN() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     INFO.askPhone;
        //     // VERIFY CORRECTION: bool hasPhone = APP_ST.hasPhoneNo
        //     // VERIFY CORRECTION: DIALOGS.dlgAskPhoneNo (hasPhone)
    }

//    protected void fix_ACTIV_WINDOW_EXPIRED() {
//        //     user cannot fix it from within the app
//    }

    protected void fix_PASSWORD_REJECT() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     AUTH_CHECKER.refreshPassword;
    }


    // TRACKING
    protected void fix_TRACKING_OFF() {
        info.askTrackingUpdateStatus("", null, false);
//        if (!appState.isAppVisible()) {
//            Intent intent = main.getPackageManager().getLaunchIntentForPackage("smartloc.truckphone")
//                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            main.startActivity(intent);
//        }
//
//        if (!appState.isMainActvVisible()) {
//            Intent intent = new Intent(main, ActvMain.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            main.startActivity(intent);
//        }

        //     ... if not APP_ST.isAppVisible  => open app
        //     ... show MainActivity;
    }

    // TODO 0: test fix_GPS_OFF() {
    protected void fix_GPS_OFF() {
        locActivator.askGpsOn();
    }

    protected void fix_SWITCH_TO_GPS() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     UTILS.openSettings (GPS);
    }

    protected void fix_NETWORK_OFF() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     UTILS.openSettings (WIFI, GSM_DATA);
    }


    // GOOGLE
    protected void fix_GOOGLE_MISSING() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     ... go to GooglePlay ...
        //     ... if possible - open GooglePlay on GoogleServices / install;
    }

    protected void fix_GOOGLE_OFF() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     UTILS.openSettings / Applications (GOOGLE);
    }
}
