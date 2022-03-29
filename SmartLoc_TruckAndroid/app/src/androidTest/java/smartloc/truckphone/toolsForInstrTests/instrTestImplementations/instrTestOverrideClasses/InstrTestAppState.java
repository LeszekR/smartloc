package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.GoogleApiAvailability;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;

import smartloc.truckphone.features.geofencing.model.GeofStorage;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.VisibilityChecker;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.testTools.DebugSettings;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

/**
 * Extension of {@link AppState} withSimple sole purpose of making {@link AppState#hasProblem} public for tests.
 */
public class InstrTestAppState extends AppState {

    public InstrTestAppState(@NotNull TelephonyManager telephonyManager,
                             @NotNull ILocationManagerWrapper locationManager,
                             @NotNull WifiManager wifiManager,
                             @NotNull ConnectivityManager connectivityManager,
                             @NotNull GoogleApiAvailability googleApiAvailability,

                             @NotNull Main main,
                             @NotNull Config config,
                             @NotNull UtilsTime utilsTime,

                             @NotNull MainStorage mainStorage,
                             @NotNull ReqsStorage reqsStorage,
                             @NotNull LocStorage locStorage,
                             @NotNull SendStorage sendStorage,
                             @NotNull MessagesStorage messagesStorage,
                             @NotNull OrdersStorage ordersStorage,
                             @NotNull GeofStorage geofStorage,

                             @NotNull Permissions permissions,
                             @NotNull VisibilityChecker visibilityChecker,
                             @NotNull DebugSettings debugSettings) {

        super(
                telephonyManager, locationManager, wifiManager, connectivityManager, googleApiAvailability,
                main, config,
                utilsTime, mainStorage, reqsStorage, locStorage, sendStorage, messagesStorage, ordersStorage,
                geofStorage, permissions, visibilityChecker, debugSettings);
    }

    public void killProblemsAll() {
        for (EProblem problem : PROBLEM_FIXER_PROBLEMS)
            killProblem(problem);
    }

    public void realMethodsProblemsAll() {
        for (EProblem problem : PROBLEM_FIXER_PROBLEMS)
            realCheckProblems(problem);
    }

    /**
     * Makes <tt>AppState.hasProblem(...)</tt> return <tt>false</tt> for all possible
     * {@link EProblem}s - except of <tt>problemsCheckReal</tt> which are left to return real method result.
     */
    public void killProblemsAllExceptLeaveReal(@NotNull EProblem... problemsCheckReal) {
        reset(this);
        ArrayList<EProblem> problemsArr = new ArrayList<>(Arrays.asList(problemsCheckReal));
        for (EProblem problem : PROBLEM_FIXER_PROBLEMS)
            if (problemsArr.contains(problem))
                realCheckProblems(problem);
            else
                killProblem(problem);
    }

    public void prepProblems(@NotNull ProblemArr problemArr) {
        killProblemsAll();
        prepProblemsLeaveOthers(problemArr);
    }

    public void prepProblemsLeaveOthers(@NotNull ProblemArr problemArr) {
        for (EProblem problem : problemArr)
            makeProblem(problem);
    }

    public void killProblem(@NotNull EProblem problem) {
//        when(this.hasProblem(problem)).thenReturn(false);
        doReturn(false).when(this).hasProblem(problem);
        mockHasProblem(problem, false);
    }

    public void makeProblem(@NotNull EProblem problem) {
        doReturn(true).when(this).hasProblem(problem);
        mockHasProblem(problem, true);
    }

    private void mockHasProblem(@NotNull EProblem problem, boolean hasProblem) {
        if (problem.equals(EProblem.GPS_OFF))
            doReturn(!hasProblem).when(this).isGpsOn();
        else if (problem.equals(EProblem.TRACKING_OFF))
            doReturn(!hasProblem).when(this).isTrackingOn();
        else if (problem.equals(EProblem.ORDER_ON_TRACKING_OFF))
            doReturn(!hasProblem).when(this).isTrackingOn();
        else if (problem.equals(EProblem.NETWORK_OFF))
            doReturn(!hasProblem).when(this).isNetAvailable();
        else if (problem.equals(EProblem.RODO_DENIED))
            doReturn(!hasProblem).when(this).isRodoAccepted();
        else if (problem.equals(EProblem.RODO_MISSING))
            doReturn(!hasProblem).when(this).isRodoAccepted();
        else if (problem.equals(EProblem.GOOGLE_MISSING))
            doReturn(!hasProblem).when(this).isGoogleInstalled();
        else if (problem.equals(EProblem.GOOGLE_OFF))
            doReturn(!hasProblem).when(this).isGoogleOn();
    }

    public void realCheckProblems(@NotNull EProblem... problems) {
        for (EProblem problem : problems) {
            when(this.hasProblem(problem)).thenCallRealMethod();

            if (problem.equals(EProblem.GPS_OFF))
                when(this.isGpsOn()).thenCallRealMethod();
            else if (problem.equals(EProblem.TRACKING_OFF))
                when(this.isTrackingOn()).thenCallRealMethod();
            else if (problem.equals(EProblem.ORDER_ON_TRACKING_OFF))
                when(this.isTrackingOn()).thenCallRealMethod();
            else if (problem.equals(EProblem.NETWORK_OFF))
                when(this.isNetAvailable()).thenCallRealMethod();
            else if (problem.equals(EProblem.RODO_DENIED))
                when(this.isRodoAccepted()).thenCallRealMethod();
            else if (problem.equals(EProblem.RODO_MISSING))
                when(this.isRodoAccepted()).thenCallRealMethod();
            else if (problem.equals(EProblem.GOOGLE_MISSING))
                when(this.isGoogleInstalled()).thenCallRealMethod();
            else if (problem.equals(EProblem.GOOGLE_OFF))
                when(this.isGoogleOn()).thenCallRealMethod();
        }
    }

    private final EProblem[] PROBLEM_FIXER_PROBLEMS = new EProblem[]{
            EProblem.MESSAGE_NEW,
            EProblem.ORDER_NEW,
            EProblem.ORDER_ON_TRACKING_OFF,
            EProblem.PERMISSIONS_ANY_OFF,
            EProblem.PERMISSION_NET_OFF,
            EProblem.PERMISSION_SMS_OFF,
            EProblem.PERMISSION_LOC_OFF,
            EProblem.PERMISSION_FILES_OFF,
            EProblem.PERMISSION_CAMERA_OFF,
            EProblem.DATA_WIPED,
            EProblem.RODO_DENIED,
            EProblem.RODO_MISSING,
            EProblem.PHONE_MISSING,
            EProblem.PASSWORD_MISSING,
            EProblem.FIREBASE_MISSING,
            EProblem.NETWORK_OFF,
            EProblem.NETWORK_LONG_OFF,
            EProblem.SERVER_OUT,
            EProblem.SERVER_SMS_ONLY,
            EProblem.GSM_SIGNAL_LOST,
            EProblem.HTTP_CONN_TIMEOUT,
            EProblem.HTTP_SERV_NOT_FOUND,
            EProblem.SERV_INTERNAL_ERR,
            EProblem.SERV_PHONE_UNKNOWN_TO_SERVER,
            EProblem.SERV_ACTIVATE_WINDOW_EXPIRED,
            EProblem.SERV_PASSWORD_REJECT,
            EProblem.TRACKING_OFF,
            EProblem.GPS_OFF,
            EProblem.SWITCH_TO_GPS,
            EProblem.GOOGLE_MISSING,
            EProblem.GOOGLE_OFF
    };
}
