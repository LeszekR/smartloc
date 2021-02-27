package smartloc.info.infoForPhoneUser.controller.problems;

import com.google.android.gms.tasks.RuntimeExecutionException;

import org.jetbrains.annotations.NotNull;

import lombok.Getter;

public enum EProblem {

    /**
     * MESSAGE EVENT
     */
    // ============================================================================================
    MSG_NEW(
            null,
            "SmartLoc has new message",
            "You have a new message"),

    /**
     * ORDER EVENT
     */
    // ============================================================================================
    ORDER_NEW(
            null,
            "SmartLoc has new or updated order",
            "You have new or updated order"),

    /**
     * ORDER UNDER WAY BUT TRACKING IS OFF
     */
    // ============================================================================================
    ORDER_ON_TRACKING_OFF(
            "You are doing a transport order - turn tracking on.",
            "You are doing a transport order - turn tracking on for SmartLoc.",
            "You are doing a transport order - turn tracking on."),

    /**
     * PERMISSIONS
     */
    // ============================================================================================
    PERMISSIONS_ANY_OFF(
            "SmartLoc needs permissions. Tap here to grant them.",
            "SmartLoc needs permissions. Tap here to grant them.",
            "SmartLoc needs permissions. Tap here to grant them."),

    PERMISSION_CAMERA_OFF(
            null,
            null,
            "To add new photo you must grant permission for camera."),

    PERMISSION_FILES_OFF(
            null,
            null,
            "To add photo from gallery you must grant permission for storage."),

    PERMISSION_NET_OFF(null, null, null),
    PERMISSION_SMS_OFF(null, null, null),
    PERMISSION_LOC_OFF(null, null, null),


    /**
     * APP PERSISTENT DATA STATE
     */
    // ============================================================================================
    DATA_WIPED(
            null,
            "SmartLoc needs some info which is missing. Tap here to open it and fill the data when you are asked.",
            null),

    RODO_DENIED(
            null,
            null,
            "You must accept RODO to use SmartLoc. Tap here to open RODO dialog."),

    RODO_MISSING(null, null, null),

    PHONE_MISSING(
            null,
            null,
            "SmartLoc needs your phone No (to register your account on server),. Tap here to fill it."),

    PASSWORD_MISSING(
            null,
            "SmartLoc needs to getCompositeTo password from server. Tap here to fix it.",
            "Password for communication with SmartLoc server is missing. Please wait, it will be established automatically."),

    FIREBASE_MISSING(
            null,
            "SmartLoc needs to getCompositeTo Firebase id from Google. Tap here to fix it.",
            "Firebase Id for receiving msgs from server is missing. Tap here to make sure Google Services is on and then wait, Firebase will be established automatically."),


    /**
     * SERVER AND CONNECTIVITY
     */
    // ============================================================================================
    NETWORK_OFF(
            "Network has long been off and SmartLoc needs to connect to server. Tap here to turn it on.",
            "SmartLoc needs network. Tap here to turn it on.",
            "Access to network is needed but it is off. Tap here to turn it on."),

    SERVER_OUT(
            null, // (dialogTxt is created by DIALOGS.dlgInfoServerStatus),
            "SmartLoc server is out, you may have pending messages. Tap here to fix it.",
            "SmartLoc server is out of reach. You may have pending messages. Tap here to fix it."),

    SERVER_SMS_ONLY(
            null, // (dialogTxt is created by DIALOGS.dlgInfoServerStatus),
            "Smartloc uses sms because net is off or unavailable. You may have pending messages sent over net. Tap here to fix it.",
            "Smartloc uses sms because net is off or unavailable. You may have pending messages sent over net. Tap here to fix it."),

    SIGNAL_LOST(
            null,
            "SmartLoc needs locProviderNet but there is no signal here where you are now.",
            "No gsm signal. To restore it move where your phone detects gsm locProviderNet."),

    HTTP_CONN_TIMEOUT(
            null,
            null,
            "Timeout in waiting for server. If it persists please call the office for support."),

    HTTP_SERV_NOT_FOUND(
            null,
            null,
            "SmartLoc server could not be found, it may be off. Please call the office for support."),

    HTTP_SERV_INTERNAL_ERR(
            null,
            null,
            "SmartLoc server returned internal error. Please call the office for support."),

    SERV_PHONE_UNKNOWN_TO_SERVER(
            null,
            null,
            "The phone number you entered is not registered in SmartLoc database. Check the phone, fix it or if it's correct call the office for support. Tap here to check the phone."),

    SERV_ACTIVATE_WINDOW_EXPIRED(
            null,
            null,
            "Time for registering your phone expired. Call the office and ask for opening activation window again."),

    SERV_PASSWORD_REJECT(
            null,
            null,
            "Server rejected your phone password, you need to repeat SmartLoc account activation. Call the office and ask for opening activation window again."),


    //**TRACKING */
    // ============================================================================================
    TRACKING_OFF(
            "During order drive you should keep tracking on. It is off at the moment. Tap here to turn it on.",
            "SmartLoc transport order is under way. Tap here to turn on tracking.",
            "Transport order is under way. You should have tracking on but it is off. Tap here to turn it on."),

    GPS_OFF(
            "Tracking needs GPS but it is off. Tap here to turn it on.",
            "SmartLoc needs GPS. Tap here to turn it on.",
            "Tracking needs GPS which is off. Tap here to turn it on."),

    SWITCH_TO_GPS(
            "Smartloc needs location which now comes from net only. GPS is better (no transfer, better loc), but it is off. Tap here to turn it on.",
            "SmartLoc needs GPS. Tap here to turn it on.",
            "Tracking needs GPS which is off. Tap here to turn it on."),


    /**
     * GOOGLE
     */
    // ============================================================================================
    GOOGLE_MISSING(
            "SmartLoc needs Google Services to receive messages from server but it is not installed. Please install it.",
            "SmartLoc needs Google Services. Please install it.",
            "To receive messages from server SmartLoc needs Google Servies but it is off. Please install it."),

    GOOGLE_OFF(
            "SmartLoc needs Google Services to receive messages from server but it is off. Tap here to turn it on.",
            "SmartLoc needs Google Services. Tap here to turn it on.",
            "To receive messages from server SmartLoc needs Google Servies but it is off. Tap here to turn it on.");


    public final String dialogTxt;
    public final String notifTxt;
    public final String problemListTxt;
    @Getter private int sortOrder;
    @Getter private EProblem[] hidingParents = null;

    /**
     * Constructor
     */
    //==============================================================================================
    EProblem(
            String dialogTxt,
            String notifTxt,
            String problemListTxt) {

        this.dialogTxt = dialogTxt;
        this.notifTxt = notifTxt;
        this.problemListTxt = problemListTxt;
    }


    // This will be order of problems from top to bottom in ProblemList Activity
    // The user should see problem more critical to app operation above problem less critical,
    // so when they start solving the problems from top to bottom they do not try to solve
    // a problem dependant on unsolved one presented above.
    static {

        final EProblem[] sortList = new EProblem[]{
                DATA_WIPED,
                RODO_MISSING,
                PHONE_MISSING,
                GOOGLE_MISSING,
                GOOGLE_OFF,

                PERMISSION_FILES_OFF,
                PERMISSION_NET_OFF,
                PERMISSION_SMS_OFF,
                PERMISSION_LOC_OFF,
                PERMISSION_CAMERA_OFF,
                PERMISSIONS_ANY_OFF,

                SERVER_SMS_ONLY,
                SERVER_OUT,
                NETWORK_OFF,
                HTTP_CONN_TIMEOUT,
                HTTP_SERV_NOT_FOUND,
                HTTP_SERV_INTERNAL_ERR,
                SERV_PHONE_UNKNOWN_TO_SERVER,
                SERV_ACTIVATE_WINDOW_EXPIRED,
                SERV_PASSWORD_REJECT,
                SIGNAL_LOST,

                FIREBASE_MISSING,
                PASSWORD_MISSING,

                ORDER_ON_TRACKING_OFF,
                TRACKING_OFF,
                GPS_OFF,
                SWITCH_TO_GPS,

                MSG_NEW,
                ORDER_NEW
        };
        for (int i = 0; i < sortList.length; i++)
            sortList[i].sortOrder = i;


        // Problem will not be shown in ProblemArr if any of the problems in its hidingParents were found too
        GOOGLE_OFF.setHidingParents(
                GOOGLE_MISSING);

        SIGNAL_LOST.setHidingParents(
                NETWORK_OFF);

        FIREBASE_MISSING.setHidingParents(
                GOOGLE_MISSING,
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                SIGNAL_LOST);

        PASSWORD_MISSING.setHidingParents(
                RODO_MISSING,
                PHONE_MISSING,
                GOOGLE_MISSING,
                FIREBASE_MISSING,
                PERMISSION_FILES_OFF,
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                SIGNAL_LOST,
                SERVER_OUT);
    }

    private void setHidingParents(@NotNull EProblem... hideList) {
        for (EProblem problem : hideList)
            if (problem == this)
                throw new RuntimeExecutionException(
                        new RuntimeException("Circular dependency in EProblem.hidingParents, problem name: " + this.name()));
        hidingParents = hideList;
    }
}
