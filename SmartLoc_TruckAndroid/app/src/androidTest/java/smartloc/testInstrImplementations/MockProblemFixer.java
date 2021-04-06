package smartloc.testInstrImplementations;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.DATA_WIPED;
import static smartloc.info.infoForPhoneUser.controller.problems.EProblem.SERVER_OUT;


@Singleton
public class MockProblemFixer extends ProblemFixer {

    private final MockAppState mockAppState;

    public MockProblemFixer(@NotNull Main main, @NotNull AppState testAppState) {
        super(main, testAppState);
        this.mockAppState = (MockAppState) appState;
    }


    // MESSAGE EVENT
    protected void fix_MSG_NEW() {
        mockAppState.killProblem(EProblem.MSG_NEW);
    }

    // ORDER EVENT
    protected void fix_ORDER_NEW() {
        mockAppState.killProblem(EProblem.ORDER_NEW);
    }


    // PERMISSIONS
    protected void fix_PERMISSIONS_OFF() {
        mockAppState.killProblem(EProblem.PERMISSIONS_ANY_OFF);
        mockAppState.killProblem(EProblem.PERMISSION_SMS_OFF);
        mockAppState.killProblem(EProblem.PERMISSION_NET_OFF);
        mockAppState.killProblem(EProblem.PERMISSION_LOC_OFF);
    }

    protected void fix_PERMIS_CAMERA_OFF() {
        mockAppState.killProblem(EProblem.PERMISSION_CAMERA_OFF);
    }

    protected void fix_PERMIS_FILES_OFF() {
        mockAppState.killProblem(EProblem.PERMISSION_FILES_OFF);
    }


    // APP PERSISTENT DATA STATE
    protected void fix_DATA_WIPED() {
        mockAppState.killProblem(DATA_WIPED);
    }

    protected void fix_RODO_MISSING() {
        mockAppState.killProblem(EProblem.RODO_MISSING);
        mockAppState.killProblem(EProblem.RODO_DENIED);
    }

    protected void fix_PHONE_MISSING() {
        mockAppState.killProblem(EProblem.PHONE_MISSING);
    }

    protected void fix_PASSWORD_MISSING() {
        mockAppState.killProblem(EProblem.PASSWORD_MISSING);
    }

    protected void fix_FIREBASE_MISSING() {
        mockAppState.killProblem(EProblem.FIREBASE_MISSING);
    }


    // SERVER AND CONNECTIVITY
    protected void fix_SERVER_OUT() {
        mockAppState.killProblem(SERVER_OUT);
    }

    protected void fix_SERVER_SMS_ONLY() {
        mockAppState.killProblem(EProblem.SERVER_SMS_ONLY);
    }

    protected void fix_SIGNAL_LOST() {
        mockAppState.killProblem(EProblem.SIGNAL_LOST);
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
        mockAppState.killProblem(EProblem.SERV_PHONE_UNKNOWN_TO_SERVER);
    }

//    protected void fix_ACTIV_WINDOW_EXPIRED() {
//        //     user cannot fix it from within the app
//    }

    protected void fix_PASSWORD_REJECT() {
        mockAppState.killProblem(EProblem.SERV_PASSWORD_REJECT);
    }


    // TRACKING
    protected void fix_TRACKING_OFF() {
        mockAppState.killProblem(EProblem.TRACKING_OFF);
    }

    protected void fix_GPS_OFF() {
        mockAppState.killProblem(EProblem.GPS_OFF);
    }

    protected void fix_SWITCH_TO_GPS() {
        mockAppState.killProblem(EProblem.SWITCH_TO_GPS);
    }

    protected void fix_NETWORK_OFF() {
        mockAppState.killProblem(EProblem.NETWORK_OFF);
    }


    // GOOGLE
    protected void fix_GOOGLE_MISSING() {
        mockAppState.killProblem(EProblem.GOOGLE_MISSING);
    }

    protected void fix_GOOGLE_OFF() {
        mockAppState.killProblem(EProblem.GOOGLE_OFF);
    }
}
