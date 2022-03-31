package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import lombok.Setter;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;

import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.DATA_WIPED;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERVER_OUT;


@Singleton
public class InstrTestProblemFixer extends ProblemFixer {

    private final InstrTestAppState instrTestAppState;
    @Setter private boolean useRealMethods = false;

    public InstrTestProblemFixer(
            @NotNull Main main,
            @NotNull AppState testAppState,
            @NonNull Info info,
            @NonNull LocActivator locActivator,
            @NonNull Util util) {
        super(main, testAppState, info, locActivator, util);
        this.instrTestAppState = (InstrTestAppState) appState;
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
                instrTestAppState.killProblem(EProblem.PERMISSION_LOC_OFF);
                break;

            // REGULAR PROBLEMS - the user CAN solve those
            default:
                super.fix(problem);
        }
    }

    // MESSAGE EVENT
    protected void fix_MSG_NEW() {
        if (useRealMethods)
            super.fix_MSG_NEW();
        else
            instrTestAppState.killProblem(EProblem.MESSAGE_NEW);
    }

    // ORDER EVENT
    protected void fix_ORDER_NEW() {
        if (useRealMethods)
            super.fix_ORDER_NEW();
        else
            instrTestAppState.killProblem(EProblem.ORDER_NEW);
    }


    // PERMISSIONS
    protected void fix_PERMISSIONS_OFF() {
        if (useRealMethods)
            super.fix_PERMISSIONS_OFF();
        else {
            instrTestAppState.killProblem(EProblem.PERMISSIONS_ANY_OFF);
            instrTestAppState.killProblem(EProblem.PERMISSION_SMS_OFF);
            instrTestAppState.killProblem(EProblem.PERMISSION_NET_OFF);
            instrTestAppState.killProblem(EProblem.PERMISSION_LOC_OFF);
        }
    }

    protected void fix_PERMIS_CAMERA_OFF() {
        if (useRealMethods)
            super.fix_PERMIS_CAMERA_OFF();
        else
            instrTestAppState.killProblem(EProblem.PERMISSION_CAMERA_OFF);
    }

    protected void fix_PERMIS_FILES_OFF() {
        if (useRealMethods)
            super.fix_PERMIS_FILES_OFF();
        else
            instrTestAppState.killProblem(EProblem.PERMISSION_FILES_OFF);
    }


    // APP PERSISTENT DATA STATE
    protected void fix_DATA_WIPED() {
        if (useRealMethods)
            super.fix_DATA_WIPED();
        else
            instrTestAppState.killProblem(DATA_WIPED);
    }

    protected void fix_RODO_MISSING() {
        if (useRealMethods)
            super.fix_RODO_MISSING();
        else {
            instrTestAppState.killProblem(EProblem.RODO_MISSING);
            instrTestAppState.killProblem(EProblem.RODO_DENIED);
        }
    }

    protected void fix_PHONE_MISSING() {
        if (useRealMethods)
            super.fix_PHONE_MISSING();
        else
            instrTestAppState.killProblem(EProblem.PHONE_MISSING);
    }

    protected void fix_PASSWORD_MISSING() {
        if (useRealMethods)
            super.fix_PASSWORD_MISSING();
        else
            instrTestAppState.killProblem(EProblem.PASSWORD_MISSING);
    }

    protected void fix_FIREBASE_MISSING() {
        if (useRealMethods)
            super.fix_FIREBASE_MISSING();
        else
            instrTestAppState.killProblem(EProblem.FIREBASE_MISSING);
    }


    // SERVER AND CONNECTIVITY
    protected void fix_SERVER_OUT() {
        if (useRealMethods)
            super.fix_SERVER_OUT();
        else
            instrTestAppState.killProblem(SERVER_OUT);
    }

    protected void fix_SERVER_SMS_ONLY() {
        if (useRealMethods)
            super.fix_SERVER_SMS_ONLY();
        else
            instrTestAppState.killProblem(EProblem.SERVER_SMS_ONLY);
    }

    protected void fix_GSM_SIGNAL_LOST() {
        if (useRealMethods)
            super.fix_GSM_SIGNAL_LOST();
        else
            instrTestAppState.killProblem(EProblem.GSM_SIGNAL_LOST);
    }


    protected void fix_CONN_TIMEOUT() {
        // TESTS ONLY!    user cannot fix it from within the app
        instrTestAppState.killProblem(EProblem.HTTP_CONN_TIMEOUT);
    }

    protected void fix_SERV_NOT_FOUND() {
        // TESTS ONLY!    user cannot fix it from within the app
        instrTestAppState.killProblem(EProblem.HTTP_SERV_NOT_FOUND);
    }

    protected void fix_SERV_INTERNAL_ERR() {
        // TESTS ONLY!    user cannot fix it from within the app
        instrTestAppState.killProblem(EProblem.SERV_INTERNAL_ERR);
    }

    protected void fix_PHONE_UNKNOWN() {
        if (useRealMethods)
            super.fix_PHONE_UNKNOWN();
        else
            instrTestAppState.killProblem(EProblem.SERV_PHONE_UNKNOWN_TO_SERVER);
    }

    protected void fix_ACTIV_WINDOW_EXPIRED() {
        // TESTS ONLY!    user cannot fix it from within the app
        instrTestAppState.killProblem(EProblem.SERV_ACTIVATE_WINDOW_EXPIRED);
    }

    protected void fix_PASSWORD_REJECT() {
        if (useRealMethods)
            super.fix_PASSWORD_REJECT();
        else
            instrTestAppState.killProblem(EProblem.SERV_PASSWORD_REJECT);
    }


    // TRACKING
    protected void fix_TRACKING_OFF() {
        if (useRealMethods)
            super.fix_TRACKING_OFF();
        else {
            instrTestAppState.killProblem(EProblem.TRACKING_OFF);
            instrTestAppState.killProblem(EProblem.ORDER_ON_TRACKING_OFF);
        }
    }

    protected void fix_GPS_OFF() {
        if (useRealMethods)
            super.fix_GPS_OFF();
        else
            instrTestAppState.killProblem(EProblem.GPS_OFF);
    }

    protected void fix_SWITCH_TO_GPS() {
        if (useRealMethods)
            super.fix_SWITCH_TO_GPS();
        else {
            instrTestAppState.killProblem(EProblem.SWITCH_TO_GPS);
            instrTestAppState.killProblem(EProblem.GPS_OFF);
        }
    }

    protected void fix_NETWORK_OFF() {
        if (useRealMethods)
            super.fix_NETWORK_OFF();
        else {
            instrTestAppState.killProblem(EProblem.NETWORK_OFF);
            instrTestAppState.killProblem(EProblem.NETWORK_LONG_OFF);
        }
    }


    // GOOGLE
    protected void fix_GOOGLE_MISSING() {
        if (useRealMethods)
            super.fix_GOOGLE_MISSING();
        else
            instrTestAppState.killProblem(EProblem.GOOGLE_MISSING);
    }

    protected void fix_GOOGLE_OFF() {
        if (useRealMethods)
            super.fix_GOOGLE_OFF();
        else
            instrTestAppState.killProblem(EProblem.GOOGLE_OFF);
    }
}
