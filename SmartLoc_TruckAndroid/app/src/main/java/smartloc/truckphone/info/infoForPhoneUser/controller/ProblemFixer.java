package smartloc.truckphone.info.infoForPhoneUser.controller;

import android.content.Intent;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import lombok.Setter;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.messages.view.ActvMessages;
import smartloc.truckphone.features.orders.view.ActvOrdersAll;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.utils.EPhoneSettings;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.BuildConfig.APPLICATION_ID;

/**
 * All fix-methods are <tt>protected</tt> only for <tt>MockProblemFixer</tt> to mock them for tests.
 */
@Singleton
public class ProblemFixer {


    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private final Main main;
    protected final AppState appState;
    protected final Info info;
    protected final LocActivator locActivator;
    protected final Util util;

    @Setter private ProblemArr problems;


    public ProblemFixer(
            @NonNull Main main,
            @NonNull AppState appState,
            @NonNull Info info,
            @NonNull LocActivator locActivator, @NotNull Util util) {

        this.main = main;
        this.appState = appState;
        this.info = info;
        this.locActivator = locActivator;
        this.util = util;
    }

    // PUBLIC
    // ==============================================================================================
    public void fix(EProblem problem) {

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
            case GSM_SIGNAL_LOST:
                // user cannot fix it from within the app
                fix_GSM_SIGNAL_LOST();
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
            case NETWORK_OFF:
                fix_NETWORK_OFF();
                break;
            case NETWORK_LONG_OFF:
                fix_NETWORK_OFF();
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
        openApp();

        if (!appState.isMsgsVisible()) {
            Intent intent = new Intent(main, ActvMessages.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            main.startActivity(intent);
        }
    }

    // ORDER EVENT
    protected void fix_ORDER_NEW() {
        openApp();

        if (!appState.isAllOrdersVisible()) {
            Intent intent = new Intent(main, ActvOrdersAll.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            main.startActivity(intent);
        }
    }

    private void openApp() {
        if (appState.isAppVisible())
            return;

        Intent intent = main.getPackageManager()
                .getLaunchIntentForPackage(APPLICATION_ID)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        main.startActivity(intent);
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
        // openPhoneSettingsToFix (Google? ...);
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

    protected void fix_GSM_SIGNAL_LOST() {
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
        MyLog.d(TAG, "=====> fix_TRACKING_OFF");
        info.askLocTrackerStart(false);
//        info.trackingAskUpdateStatus("", null);

        //     ... if not APP_ST.isAppVisible  => open app
        //     ... show MainActivity;
    }

    protected void fix_GPS_OFF() {
        MyLog.d(TAG, "=====> fix_GPS_OFF");
        info.askGpsNoDialog();
    }

    protected void fix_SWITCH_TO_GPS() {
        info.askGpsNoDialog();
    }

    protected void fix_NETWORK_OFF() {
        openPhoneSettingsToFix(EPhoneSettings.MOBILE_DATA);
    }



    // GOOGLE
    protected void fix_GOOGLE_MISSING() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        //     ... go to GooglePlay ...
        //     ... if possible - open GooglePlay on GoogleServices / install;
    }

    protected void fix_GOOGLE_OFF() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
        // openPhoneSettingsToFix (GOOGLE);
    }

    // =============================================================================================
    private void openPhoneSettingsToFix(@NotNull EPhoneSettings ePhoneSettings) {
        info.startWaitForAppResume();
        util.openPhoneSettings(ePhoneSettings);
    }

}
