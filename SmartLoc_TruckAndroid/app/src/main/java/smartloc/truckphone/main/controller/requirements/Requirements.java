package smartloc.truckphone.main.controller.requirements;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

import smartloc.truckphone.globals.components.model.ProblemArr;

import static smartloc.truckphone.main.controller.requirements.EProblem.GOOGLE_MISSING;
import static smartloc.truckphone.main.controller.requirements.EProblem.GOOGLE_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.GPS_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.GSM_SIGNAL_LOST;
import static smartloc.truckphone.main.controller.requirements.EProblem.HTTP_CONN_TIMEOUT;
import static smartloc.truckphone.main.controller.requirements.EProblem.HTTP_SERV_NOT_FOUND;
import static smartloc.truckphone.main.controller.requirements.EProblem.NETWORK_LONG_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.NETWORK_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PASSWORD_MISSING;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_CAMERA_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_FILES_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_NET_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PERMISSION_SMS_OFF;
import static smartloc.truckphone.main.controller.requirements.EProblem.PHONE_MISSING;
import static smartloc.truckphone.main.controller.requirements.EProblem.RODO_DENIED;
import static smartloc.truckphone.main.controller.requirements.EProblem.SERV_ACTIVATE_WINDOW_EXPIRED;
import static smartloc.truckphone.main.controller.requirements.EProblem.SERV_INTERNAL_ERR;
import static smartloc.truckphone.main.controller.requirements.EProblem.SERV_PASSWORD_REJECT;
import static smartloc.truckphone.main.controller.requirements.EProblem.SERV_PHONE_UNKNOWN_TO_SERVER;
import static smartloc.truckphone.main.controller.requirements.EProblem.TRACKING_OFF;

public class Requirements {
    
    // all requirements of the app
    public static final EProblem[] APP_COMMON = {
            RODO_DENIED,
            PHONE_MISSING,
            PASSWORD_MISSING
    };

    public static final EProblem[] SERVER_COMMON = {
            GSM_SIGNAL_LOST,
            SERV_PHONE_UNKNOWN_TO_SERVER,
            SERV_ACTIVATE_WINDOW_EXPIRED,
            SERV_PASSWORD_REJECT
    };
    public static final EProblem[] SERVER_HTTP = {
            PERMISSION_NET_OFF,
            NETWORK_OFF,
            HTTP_CONN_TIMEOUT,
            HTTP_SERV_NOT_FOUND,
            SERV_INTERNAL_ERR
    };
    public static final EProblem[] SERVER_SMS = {
            PERMISSION_SMS_OFF
    };
    public static final EProblem[] AUTH = {
            PHONE_MISSING,
            PERMISSION_NET_OFF,
            NETWORK_OFF,
            GSM_SIGNAL_LOST,
            GOOGLE_MISSING,
            GOOGLE_OFF
    };


    public static final EProblem[] LOCATING_ANY = {
            PERMISSION_LOC_OFF,
            RODO_DENIED,
            GOOGLE_MISSING,
            GOOGLE_OFF
    };
    public static final EProblem[] LOCATING_GPS = {
            GPS_OFF
    };
    public static final EProblem[] LOCATING_NET = {
            PERMISSION_NET_OFF,
            NETWORK_OFF,
            GSM_SIGNAL_LOST
    };
    public static final EProblem[] TRACKING = {
            TRACKING_OFF
    };

    public static final EProblem[] SENDING = {
            PERMISSION_NET_OFF,
            PERMISSION_SMS_OFF,
            RODO_DENIED,
            PHONE_MISSING,
            PASSWORD_MISSING,
            NETWORK_OFF,
            GSM_SIGNAL_LOST
    };
    public static final EProblem[] NETWORK = {
            PERMISSION_NET_OFF,
            NETWORK_OFF,
            GSM_SIGNAL_LOST
    };
    public static final EProblem[] CAMERA = {
            PERMISSION_FILES_OFF,
            PERMISSION_CAMERA_OFF
    };
    public static final EProblem[] FILES = {
            PERMISSION_FILES_OFF
    };


    // Requirement groups
    public static final EProblem[] group_SERVER_ALL = joinReqsArrays(
            APP_COMMON,
            AUTH,
            SERVER_COMMON,
            SERVER_HTTP,
            SERVER_SMS
    );
    public static final EProblem[] group_LOCATING_GPS_ALL = joinReqsArrays(
            LOCATING_ANY,
            LOCATING_GPS,
            TRACKING
    );
    public static final EProblem[] group_LOCATING_NET_ALL = joinReqsArrays(
            LOCATING_ANY,
            LOCATING_NET,
            TRACKING
    );
    public static final EProblem[] group_REMINDERS = joinReqsArrays(
            group_SERVER_ALL,
            LOCATING_ANY,
            LOCATING_GPS,
            LOCATING_NET,
            TRACKING,
            SENDING,
            new EProblem[]{NETWORK_LONG_OFF}
    );

    // =============================================================================================
    private static EProblem[] joinReqsArrays(@NotNull EProblem[]... problemCheckLists) {
        ProblemArr requirements = new ProblemArr();
        for (EProblem[] problemCheckList : problemCheckLists)
            requirements.addAllElementsUnique(Arrays.asList(problemCheckList));

        EProblem[] problemArray = new EProblem[requirements.size()];
        for (int i = 0; i < requirements.size(); i++)
            problemArray[i] = requirements.get(i);

        return problemArray;
    }
}
