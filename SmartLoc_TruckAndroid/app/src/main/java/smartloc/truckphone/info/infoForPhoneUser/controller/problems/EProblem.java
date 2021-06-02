package smartloc.truckphone.info.infoForPhoneUser.controller.problems;

import com.google.android.gms.tasks.RuntimeExecutionException;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.Getter;
import smartloc.truckphone.R;
//import smartloc.truckphone.globals.components.problemList.ActvProblemList;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems;

import static smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications.CHANNEL_ID_MSG;
import static smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications.CHANNEL_ID_ORDER;
import static smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications.CHANNEL_ID_TRACKING;

public enum EProblem {

    /** MESSAGE EVENT */
    // ============================================================================================
    MESSAGE_NEW(
            null,
            R.string.problem_msg_new_remind,
            R.string.problem_msg_new_notif_title,
            R.string.problem_msg_new_notif_text,
            CHANNEL_ID_MSG),

    /** ORDER EVENT */
    // ============================================================================================
    ORDER_NEW(
            null,
            R.string.problem_order_new_remind,
            R.string.problem_order_new_notif_title,
            R.string.problem_order_new_notif_text,
            CHANNEL_ID_ORDER),

    /** TRACKING */
    // ============================================================================================
    TRACKING_OFF(
            R.string.problem_tracking_off_dialog,
            R.string.problem_tracking_off_remind,
            R.string.problem_tracking_off_notif_title,
            R.string.problem_tracking_off_notif_text,
            CHANNEL_ID_TRACKING),

    // TODO 9: does it bring any value above TRACKING_OFF? If not - remove it
    ORDER_ON_TRACKING_OFF(
            R.string.problem_order_on_tracking_off_dialog,
            R.string.problem_order_on_tracking_off_remind,
            R.string.problem_order_on_tracking_off_notif_title,
            R.string.problem_order_on_tracking_off_notif_text,
            CHANNEL_ID_TRACKING),

    GPS_OFF(
            R.string.problem_gps_off_dialog,
            R.string.problem_gps_off_remind,
            R.string.problem_gps_off_notif_title,
            R.string.problem_gps_off_notif_text,
            CHANNEL_ID_TRACKING
    ),

    // TODO 9: does it bring any value above GPS_OFF? If not - remove it
    SWITCH_TO_GPS(
            R.string.problem_switch_to_gps_dialog,
            R.string.problem_switch_to_gps_remind,
            R.string.problem_switch_to_gps_notif_title,
            R.string.problem_switch_to_gps_notif_text,
            CHANNEL_ID_TRACKING),

    /** PERMISSIONS */
    // ============================================================================================
    PERMISSIONS_ANY_OFF(
            R.string.problem_permissions_any_off_dialog,
            R.string.problem_permissions_any_off_remind,
            R.id.notif_ask_requirements),
//            R.string.problem_permissions_any_off_notif_title,
//            R.string.problem_permissions_any_off_notif_text,
//            CHANNEL_ID_REQUIREMENTS),

    PERMISSION_CAMERA_OFF(
            R.string.problem_permission_camera_off_dialog,
            R.string.problem_permission_camera_off_remind,
            R.id.notif_ask_requirements),

    PERMISSION_FILES_OFF(
            R.string.problem_permission_files_off_dialog,
            R.string.problem_permission_files_off_remind,
            R.id.notif_ask_requirements),

    PERMISSION_NET_OFF(
            null,
            R.string.problem_permission_network_off_remind,
            R.id.notif_ask_requirements),

    PERMISSION_SMS_OFF(
            null,
            R.string.problem_permission_sms_off_remind,
            R.id.notif_ask_requirements),

    PERMISSION_LOC_OFF(
            null,
            R.string.problem_permission_location_off_remind,
            R.id.notif_ask_requirements),

    /** APP PERSISTENT DATA STATE */
    // ============================================================================================
    DATA_WIPED(
            null,
            null,
            R.id.notif_ask_requirements),
//            R.string.problem_data_wiped_notif_title,
//            R.string.problem_data_wiped_notif_text,
//            CHANNEL_ID_REQUIREMENTS),

    RODO_DENIED(
            null,
            R.string.problem_rodo_denied_remind,
            R.id.notif_ask_requirements),

    RODO_MISSING(
            null,
            null,
            R.id.notif_ask_requirements),

    PHONE_MISSING(
            null,
            R.string.problem_phone_missing_remind,
            R.id.notif_ask_requirements),

    PASSWORD_MISSING(
            null,
            R.string.problem_password_missing_remind,
            R.id.notif_ask_requirements),
//            R.string.problem_password_missing_notif_title,
//            R.string.problem_password_missing_notif_text,
//            CHANNEL_ID_REQUIREMENTS),

    FIREBASE_MISSING(
            null,
            R.string.problem_firebase_missing_remind,
            R.id.notif_ask_requirements),
//            R.string.problem_firebase_missing_notif_title,
//            R.string.problem_firebase_missing_notif_text,
//            CHANNEL_ID_REQUIREMENTS),

    /** SERVER AND CONNECTIVITY */
    // ============================================================================================
    NETWORK_OFF(
            R.string.problem_network_off_dialog,
            R.string.problem_network_off_remind,
            R.id.notif_ask_requirements),
//            R.string.problem_network_off_notif_title,
//            R.string.problem_network_off_notif_text,
//            CHANNEL_ID_REQUIREMENTS),

    SERVER_OUT(
            null, // (dialogTxt is created by DIALOGS.dlgInfoServerStatus),
            R.string.problem_server_out_remind,
            R.id.notif_ask_requirements),
//            R.string.problem_server_out_notif_title,
//            R.string.problem_server_out_notif_text,
//            CHANNEL_ID_REQUIREMENTS),

    SERVER_SMS_ONLY(
            null, // (dialogTxt is created by DIALOGS.dlgInfoServerStatus),
            R.string.problem_server_sms_only_remind,
            R.id.notif_ask_requirements),
//            R.string.problem_server_sms_only_notif_title,
//            R.string.problem_server_sms_only_notif_text,
//            CHANNEL_ID_REQUIREMENTS),

    SIGNAL_LOST(
            null,
            R.string.problem_signal_lost_remind,
            R.id.notif_ask_requirements),
//            R.string.problem_signal_lost_notif_title,
//            R.string.problem_signal_lost_notif_text,
//            CHANNEL_ID_REQUIREMENTS),

    HTTP_CONN_TIMEOUT(
            null,
            R.string.problem_http_conn_timeout_remind,
            R.id.notif_ask_requirements),

    HTTP_SERV_NOT_FOUND(
            null,
            R.string.problem_http_serv_not_found_remind,
            R.id.notif_ask_requirements),

    SERV_INTERNAL_ERR(
            null,
            R.string.problem_http_serv_internal_err_remind,
            R.id.notif_ask_requirements),

    SERV_PHONE_UNKNOWN_TO_SERVER(
            null,
            R.string.problem_serv_phone_unknonwn_to_server_remind,
            R.id.notif_ask_requirements),

    SERV_ACTIVATE_WINDOW_EXPIRED(
            null,
            R.string.problem_serv_activate_window_expired_remind,
            R.id.notif_ask_requirements),

    SERV_PASSWORD_REJECT(
            null,
            R.string.problem_serv_password_reject_remind,
            R.id.notif_ask_requirements),

    /** GOOGLE */
    // ============================================================================================
    GOOGLE_MISSING(
            R.string.problem_google_missing_dialog,
            R.string.problem_google_missing_remind,
            R.id.notif_ask_requirements),
//            R.string.problem_google_missing_notif_title,
//            R.string.problem_google_missing_notif_text,
//            CHANNEL_ID_REQUIREMENTS),

    GOOGLE_OFF(
            R.string.problem_google_off_dialog,
            R.string.problem_google_off_remind,
            R.id.notif_ask_requirements);
//            R.string.problem_google_off_notif_title,
//            R.string.problem_google_off_notif_text,
//            CHANNEL_ID_REQUIREMENTS);



    // ============================================================================================
    @Nullable public final Integer dialogTxt;
    @Nullable public final Integer problemListTxt;
    @Nullable public final Integer notifTitle;
    @Nullable public final Integer notifTxt;
    @Nullable public final String notifChannelId;
    @Nullable public final Integer notifId;

    @Getter private int sortOrder;

    /**
     * Problem will not be shown in ProblemArr if any of the problems in its hidingParents were found too
     *
     * @see ProblemArr
     */
    @Getter private EProblem[] hidingParents = null;

    @Getter private EProblem umbrellaToShowToUser = null;

    /**
     * Constructor
     */
    //==============================================================================================
    EProblem(
            @Nullable Integer dialogTxt,
            @Nullable Integer problemListTxt,
            @NotNull Integer notifId) {

        this.dialogTxt = dialogTxt;
        this.problemListTxt = problemListTxt;
        this.notifTitle = null;
        this.notifTxt = null;
        this.notifChannelId = null;
        this.notifId = notifId;
    }
    
    EProblem(
            @Nullable Integer dialogTxt,
            @Nullable Integer problemListTxt,
            @NotNull Integer notifTitle,
            @NotNull Integer notifTxt,
            @NotNull String notifChannelId) {

        this.dialogTxt = dialogTxt;
        this.problemListTxt = problemListTxt;
        this.notifTitle = notifTitle;
        this.notifTxt = notifTxt;
        this.notifChannelId = notifChannelId;
        this.notifId = null;
    }

    /**
     * (This array is <tt>public</tt> for test purposes only.)
     * <br><br>
     * This will be order of problems from top to bottom in Reminders-{@link DialogFrag_Problems}
     * The user should see problem more critical to app operation above problem less critical -
     * so when they start solving the problems from top to bottom they do not try to solve
     * a problem dependant on unsolved one presented above.
     * <br><br>
     */
    public static final EProblem[] sortList = new EProblem[]{
            DATA_WIPED,
            RODO_MISSING,
            RODO_DENIED,
            PHONE_MISSING,

            PERMISSION_FILES_OFF,
            PERMISSION_NET_OFF,
            PERMISSION_SMS_OFF,
            PERMISSION_LOC_OFF,
            PERMISSION_CAMERA_OFF,
            PERMISSIONS_ANY_OFF,

            NETWORK_OFF,
            GOOGLE_MISSING,
            GOOGLE_OFF,
            FIREBASE_MISSING,
            PASSWORD_MISSING,

            SERVER_SMS_ONLY,
            SERVER_OUT,
            HTTP_CONN_TIMEOUT,
            HTTP_SERV_NOT_FOUND,
            SERV_INTERNAL_ERR,
            SERV_PHONE_UNKNOWN_TO_SERVER,
            SERV_ACTIVATE_WINDOW_EXPIRED,
            SERV_PASSWORD_REJECT,
            SIGNAL_LOST,

            ORDER_ON_TRACKING_OFF,
            TRACKING_OFF,
            SWITCH_TO_GPS,
            GPS_OFF,

            MESSAGE_NEW,
            ORDER_NEW,

            SIGNAL_LOST
    };


    static {
        // setting sort-order in each item
        for (int i = 0; i < sortList.length; i++)
            sortList[i].sortOrder = i;

        // If an EProblem has umbrella then this problem will never be shown in DialogFrag_Problems
        // but its umbrella will show instead (umbrellas replace multiple problems)
        setUmbrellas();

        // Problem will not be shown in ProblemArr if any of the problems in its hidingParents were found too
        // See: docs for ProblemArr
        setHidingParentsAll();
    }

    private static void setUmbrellas() {
        // PERMISSIONS
        // ...........................................................
        PERMISSION_NET_OFF.setUmbrellaToShow(
                PERMISSIONS_ANY_OFF
        );
        PERMISSION_SMS_OFF.setUmbrellaToShow(
                PERMISSIONS_ANY_OFF
        );
        PERMISSION_LOC_OFF.setUmbrellaToShow(
                PERMISSIONS_ANY_OFF
        );
    }

    private static void setHidingParentsAll() {
        // STORAGE
        // ...........................................................
        PASSWORD_MISSING.setHidingParents(
                PERMISSION_NET_OFF,
                RODO_DENIED, RODO_MISSING,
                PHONE_MISSING,
                FIREBASE_MISSING,
                NETWORK_OFF, SIGNAL_LOST,
                HTTP_CONN_TIMEOUT, HTTP_SERV_NOT_FOUND,
                SERV_INTERNAL_ERR, SERV_PHONE_UNKNOWN_TO_SERVER, SERV_ACTIVATE_WINDOW_EXPIRED);

        FIREBASE_MISSING.setHidingParents(
                PERMISSION_NET_OFF,
                PHONE_MISSING,
                NETWORK_OFF,
                SIGNAL_LOST,
                GOOGLE_MISSING,
                GOOGLE_OFF
        );

        RODO_DENIED.setHidingParents(
                RODO_MISSING);


        // CONNECTION
        // ...........................................................
        SIGNAL_LOST.setHidingParents(PERMISSION_NET_OFF, NETWORK_OFF);
        HTTP_CONN_TIMEOUT.setHidingParents(SIGNAL_LOST);
        HTTP_SERV_NOT_FOUND.setHidingParents(SIGNAL_LOST);
        SERV_INTERNAL_ERR.setHidingParents(SIGNAL_LOST);
        SERV_PHONE_UNKNOWN_TO_SERVER.setHidingParents(SIGNAL_LOST);
        SERV_ACTIVATE_WINDOW_EXPIRED.setHidingParents(SIGNAL_LOST);
        SERV_PASSWORD_REJECT.setHidingParents(SIGNAL_LOST);


        // GOOGLE
        // ...........................................................
        GOOGLE_MISSING.setHidingParents(
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                SIGNAL_LOST);

        GOOGLE_OFF.setHidingParents(GOOGLE_MISSING);


        // TRACKING
        // ...........................................................
        ORDER_ON_TRACKING_OFF.setHidingParents(
                TRACKING_OFF,
                PERMISSION_LOC_OFF,
                RODO_MISSING,
                RODO_DENIED

        );

        TRACKING_OFF.setHidingParents(
                PERMISSION_LOC_OFF,
                RODO_MISSING,
                RODO_DENIED
        );

        GPS_OFF.setHidingParents(
                SWITCH_TO_GPS,
                PERMISSION_LOC_OFF,
                RODO_MISSING,
                RODO_DENIED,
                TRACKING_OFF
        );

        SWITCH_TO_GPS.setHidingParents(
                PERMISSION_LOC_OFF,
                RODO_MISSING,
                RODO_DENIED,
                TRACKING_OFF
        );
    }

    private void setHidingParents(@NotNull EProblem... hideList) {
        for (EProblem problem : hideList)
            if (problem == this)
                throw new RuntimeExecutionException(
                        new RuntimeException("Circular dependency in EProblem.hidingParents, problem name: " + this.name()));
        hidingParents = hideList;
    }

    private void setUmbrellaToShow(@NotNull EProblem umbrellaToShow) {
        if (umbrellaToShow == this)
            throw new RuntimeExecutionException(
                    new RuntimeException("Circular dependency in EProblem.umbrellaToShow, problem name: " + this.name()));
        umbrellaToShowToUser = umbrellaToShow;
    }
}
