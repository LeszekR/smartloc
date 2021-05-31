package smartloc.truckphone.testInstrImplementations;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;

import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.DATA_WIPED;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERVER_OUT;


@Singleton
public class SpyProblemFixer extends ProblemFixer {

    private final SpyAppState spyAppState;

    public SpyProblemFixer(
            @NotNull Main main,
            @NotNull AppState testAppState,
            @NonNull Info info,
            @NonNull LocActivator locActivator) {
        super(main, testAppState, info, locActivator);
        this.spyAppState = (SpyAppState) appState;
    }


    public void fix(EProblem problem) {

        // TESTS ONLY! The user cannot solve those
        switch (problem) {

            // SERVER AND CONNECTIVITY
            case HTTP_CONN_TIMEOUT:
                // user cannot fix it from within the app
                fix_CONN_TIMEOUT();
                break;
            case HTTP_SERV_NOT_FOUND:
                // user cannot fix it from within the app
                fix_SERV_NOT_FOUND();
                break;
            case SERV_INTERNAL_ERR:
                // user cannot fix it from within the app
                fix_SERV_INTERNAL_ERR();
                break;
            case SERV_ACTIVATE_WINDOW_EXPIRED:
                // user cannot fix it from within the app
                fix_ACTIV_WINDOW_EXPIRED();
                break;
            case PERMISSION_LOC_OFF:
                spyAppState.killProblem(EProblem.PERMISSION_LOC_OFF);
                break;

            // REGULAR PROBLEMS - the user CAN solve those
            default:
                super.fix(problem);
        }
    }

    // MESSAGE EVENT
    protected void fix_MSG_NEW() {
        spyAppState.killProblem(EProblem.MESSAGE_NEW);
    }

    // ORDER EVENT
    protected void fix_ORDER_NEW() {
        spyAppState.killProblem(EProblem.ORDER_NEW);
    }


    // PERMISSIONS
    protected void fix_PERMISSIONS_OFF() {
        spyAppState.killProblem(EProblem.PERMISSIONS_ANY_OFF);
        spyAppState.killProblem(EProblem.PERMISSION_SMS_OFF);
        spyAppState.killProblem(EProblem.PERMISSION_NET_OFF);
        spyAppState.killProblem(EProblem.PERMISSION_LOC_OFF);
    }

    protected void fix_PERMIS_CAMERA_OFF() {
        spyAppState.killProblem(EProblem.PERMISSION_CAMERA_OFF);
    }

    protected void fix_PERMIS_FILES_OFF() {
        spyAppState.killProblem(EProblem.PERMISSION_FILES_OFF);
    }


    // APP PERSISTENT DATA STATE
    protected void fix_DATA_WIPED() {
        spyAppState.killProblem(DATA_WIPED);
    }

    protected void fix_RODO_MISSING() {
        spyAppState.killProblem(EProblem.RODO_MISSING);
        spyAppState.killProblem(EProblem.RODO_DENIED);
    }

    protected void fix_PHONE_MISSING() {
        spyAppState.killProblem(EProblem.PHONE_MISSING);
    }

    protected void fix_PASSWORD_MISSING() {
        spyAppState.killProblem(EProblem.PASSWORD_MISSING);
    }

    protected void fix_FIREBASE_MISSING() {
        spyAppState.killProblem(EProblem.FIREBASE_MISSING);
    }


    // SERVER AND CONNECTIVITY
    protected void fix_SERVER_OUT() {
        spyAppState.killProblem(SERVER_OUT);
    }

    protected void fix_SERVER_SMS_ONLY() {
        spyAppState.killProblem(EProblem.SERVER_SMS_ONLY);
    }

    protected void fix_SIGNAL_LOST() {
        spyAppState.killProblem(EProblem.SIGNAL_LOST);
    }


    protected void fix_CONN_TIMEOUT() {
        // TESTS ONLY!    user cannot fix it from within the app
        spyAppState.killProblem(EProblem.HTTP_CONN_TIMEOUT);
    }

    protected void fix_SERV_NOT_FOUND() {
        // TESTS ONLY!    user cannot fix it from within the app
        spyAppState.killProblem(EProblem.HTTP_SERV_NOT_FOUND);
    }

    protected void fix_SERV_INTERNAL_ERR() {
        // TESTS ONLY!    user cannot fix it from within the app
        spyAppState.killProblem(EProblem.SERV_INTERNAL_ERR);
    }

    protected void fix_PHONE_UNKNOWN() {
        spyAppState.killProblem(EProblem.SERV_PHONE_UNKNOWN_TO_SERVER);
    }

    protected void fix_ACTIV_WINDOW_EXPIRED() {
        // TESTS ONLY!    user cannot fix it from within the app
        spyAppState.killProblem(EProblem.SERV_ACTIVATE_WINDOW_EXPIRED);
    }

    protected void fix_PASSWORD_REJECT() {
        spyAppState.killProblem(EProblem.SERV_PASSWORD_REJECT);
    }


    // TRACKING
    protected void fix_TRACKING_OFF() {
        spyAppState.killProblem(EProblem.TRACKING_OFF);
        spyAppState.killProblem(EProblem.ORDER_ON_TRACKING_OFF);
    }

    protected void fix_GPS_OFF() {
        spyAppState.killProblem(EProblem.GPS_OFF);
    }

    protected void fix_SWITCH_TO_GPS() {
        spyAppState.killProblem(EProblem.SWITCH_TO_GPS);
        spyAppState.killProblem(EProblem.GPS_OFF);
    }

    protected void fix_NETWORK_OFF() {
        spyAppState.killProblem(EProblem.NETWORK_OFF);
    }


    // GOOGLE
    protected void fix_GOOGLE_MISSING() {
        spyAppState.killProblem(EProblem.GOOGLE_MISSING);
    }

    protected void fix_GOOGLE_OFF() {
        spyAppState.killProblem(EProblem.GOOGLE_OFF);
    }
}
