package smartloc.truckphone.main.controller.main;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

import javax.inject.Singleton;

import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;
import lombok.Setter;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.geofencing.model.GeofStorage;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.messages.view.ActvMessages;
import smartloc.truckphone.features.messages.view.ActvMessagesQuick;
import smartloc.truckphone.features.orders.model.Order;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.orders.view.ActvOrderCurrent;
import smartloc.truckphone.features.orders.view.ActvOrdersAll;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.model.EServerStatus;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.ESendNowMode;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.testTools.DebugSettings;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_interval;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.FIREBASE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GSM_SIGNAL_LOST;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.HTTP_CONN_TIMEOUT;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.HTTP_SERV_NOT_FOUND;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_LONG_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PASSWORD_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSIONS_ANY_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_CAMERA_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_FILES_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_NET_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_SMS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PHONE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.RODO_DENIED;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERVER_OUT;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_ACTIVATE_WINDOW_EXPIRED;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_INTERNAL_ERR;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_PASSWORD_REJECT;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_PHONE_UNKNOWN_TO_SERVER;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.model.EServerStatus.HTTP_OK;
import static smartloc.truckphone.info.infoForPhoneUser.model.EServerStatus.OUT;
import static smartloc.truckphone.info.infoForPhoneUser.model.EServerStatus.SMS_OK;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_HTTP_CONN_TIMEOUT;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_HTTP_SERV_INTERNAL_ERR;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_HTTP_SERV_NOT_FOUND;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_SERV_ACTIV_WINDOW_EXPIRED;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_SERV_PASSWORD_REJECT;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_SERV_PHONE_UNKNOWN;
import static smartloc.truckphone.main.controller.requirements.Permissions.PHONE_NO_PERMISSIONS_ARR;
import static smartloc.truckphone.main.model.ReqsStorage.SERVER_AVAILABLE;
import static smartloc.truckphone.netGsmComm.model.packet.EPacketToServer.POSITION_REPORT;
import static smartloc.truckphone.testTools.MyLog.cleanName;


@Singleton
public class AppState {

    protected final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private final ILocationManagerWrapper locationManagerWrapper;
    private final TelephonyManager telephonyManager;
    private final WifiManager wifiManager;
    private final ConnectivityManager connectivityManager;
    private final GoogleApiAvailability googleApiAvailability;

    private final Main main;
    private final Config config;
    private final UtilsTime utilsTime;

    private final MainStorage mainStorage;
    private final ReqsStorage reqsStorage;
    private final LocStorage locStorage;
    private final SendStorage sendStorage;
    private final MessagesStorage messagesStorage;
    private final OrdersStorage ordersStorage;
    private final GeofStorage geofStorage;

    private final Permissions permissions;
    private final VisibilityChecker visibilityChecker;
    private final DebugSettings debugSettings;

    @Setter private boolean isAuthCheckerWorking;


    // CONSTRUCTOR
    // ==============================================================================================
//    @Inject
    public AppState(
            @NotNull TelephonyManager telephonyManager,
            @NotNull ILocationManagerWrapper locationManagerWrapper,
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

        this.locationManagerWrapper = locationManagerWrapper;
        this.telephonyManager = telephonyManager;
        this.wifiManager = wifiManager;
        this.connectivityManager = connectivityManager;
        this.googleApiAvailability = googleApiAvailability;

        this.main = main;
        this.config = config;
        this.utilsTime = utilsTime;

        this.mainStorage = mainStorage;
        this.reqsStorage = reqsStorage;
        this.locStorage = locStorage;
        this.sendStorage = sendStorage;
        this.messagesStorage = messagesStorage;
        this.ordersStorage = ordersStorage;
        this.geofStorage = geofStorage;

        this.permissions = permissions;
        this.visibilityChecker = visibilityChecker;

        this.debugSettings = debugSettings;

        REQUIREMENTS_SERVER_ALL = joinReqsArrays(
                REQUIREMENTS_SERVER_COMMON,
                REQUIREMENTS_SERVER_HTTP,
                REQUIREMENTS_SERVER_SMS);

        REQUIREMENTS_REMINDERS = joinReqsArrays(
                REQUIREMENTS_SERVER_ALL,
                REQUIREMENTS_TRACKING_ANY,
                REQUIREMENTS_TRACKING_GPS,
                REQUIREMENTS_TRACKING_NET,
                REQUIREMENTS_TRACKING_ITSELF,
                REQUIREMENTS_SENDING);

        REQUIREMENTS_TRACKING_GPS_ALL = joinReqsArrays(
                REQUIREMENTS_TRACKING_ANY,
                REQUIREMENTS_TRACKING_GPS,
                REQUIREMENTS_TRACKING_ITSELF);

        REQUIREMENTS_TRACKING_NET_ALL = joinReqsArrays(
                REQUIREMENTS_TRACKING_ANY,
                REQUIREMENTS_TRACKING_NET,
                REQUIREMENTS_TRACKING_ITSELF);
    }

    private EProblem[] joinReqsArrays(@NotNull EProblem[]... problemCheckLists) {
        ProblemArr requirements = new ProblemArr();
        for (EProblem[] problemCheckList : problemCheckLists)
            requirements.addAllElementsUnique(Arrays.asList(problemCheckList));

        EProblem[] problemArray = new EProblem[requirements.size()];
        for (int i = 0; i < requirements.size(); i++)
            problemArray[i] = requirements.get(i);

        return problemArray;
    }


    // TODO 9: finish when all atomic app-state methods are ready so can be used here
    // // (marker for Excel filter only) {
    //     ...follow sheet "app_state" here;
    //     Enum dialogType {Sender_DLG, Server_DLG, Tracking_DLG, …};
    //     var HashMap<Enum.dialogType, bool> dialogStates;
    //     dialogStates.put (Sender_DLG, true);
    //     dialogStates.put (Server_DLG, true);
    //     dialogStates.put (Tracking_DLG, true);
    //     …;
    // }


    /**
     * REQUIREMENTS
     */
    // =============================================================================================
    private final EProblem[] REQUIREMENTS_REMINDERS;

    @Nullable
    public ProblemArr checkForReminders() {
        return checkForFeature(REQUIREMENTS_REMINDERS);
    }

    /**
     * Check problems that block tracking
     */
    // ---------------------------------------------------------------------------------------------

    /**
     * Checks problems that block connection to app server over http or sms
     */
    // ---------------------------------------------------------------------------------------------
    @Nullable
    public ProblemArr checkForServer() {
        return checkForFeature(REQUIREMENTS_SERVER_ALL);
    }

    // This array is created in constructor by combining all three following server-connect-problem arrays
    private final EProblem[] REQUIREMENTS_SERVER_ALL;

    private final EProblem[] REQUIREMENTS_SERVER_COMMON = {
            RODO_DENIED,
            PHONE_MISSING,
            PASSWORD_MISSING,
            GSM_SIGNAL_LOST,
            SERV_PHONE_UNKNOWN_TO_SERVER,
            SERV_ACTIVATE_WINDOW_EXPIRED,
            SERV_PASSWORD_REJECT
    };
    private final EProblem[] REQUIREMENTS_SERVER_HTTP = {
            PERMISSION_NET_OFF,
            NETWORK_OFF,
//            NETWORK_LONG_OFF,
            HTTP_CONN_TIMEOUT,
            HTTP_SERV_NOT_FOUND,
            SERV_INTERNAL_ERR,
            GOOGLE_MISSING,
            GOOGLE_OFF
    };
    private final EProblem[] REQUIREMENTS_SERVER_SMS = {
            PERMISSION_SMS_OFF,
    };


    /**
     * Check problems that block tracking
     */
    // ---------------------------------------------------------------------------------------------

    /**
     * Returns all currently found problems preventing locating BUT IGNORES tracking-on / off.
     */
    @Nullable
    public ProblemArr checkForTrackingNow() {
        return checkForTracking(false);
    }

    /**
     * Returns all currently found problems preventing locating INCLUDING tracking-on / off.
     */
    @Nullable
    public ProblemArr checkForTrackingLater() {
        return checkForTracking(true);
    }

    private ProblemArr checkForTracking(boolean ignoreTrackingOn) {
        ProblemArr problemsTrackingItself = new ProblemArr();
        if (!ignoreTrackingOn)
            problemsTrackingItself = checkForFeature(REQUIREMENTS_TRACKING_ITSELF);
        ProblemArr problemsTrackingAny = checkForFeature(REQUIREMENTS_TRACKING_ANY);
        ProblemArr problemsTrackingGps = checkForFeature(REQUIREMENTS_TRACKING_GPS);
        ProblemArr problemsTrackingNet = checkForFeature(REQUIREMENTS_TRACKING_NET);

        ProblemArr problems = new ProblemArr().prepForProblemList();
        problems.addAllElementsUnique(problemsTrackingItself);
        problems.addAllElementsUnique(problemsTrackingAny);
        problems.addAllElementsUnique(problemsTrackingGps);
        problems.addAllElementsUnique(problemsTrackingNet);

        return problems.isEmpty() ? null : problems;
    }

    // Theese are created in constructor by combining all three following server-connect-problem arrays
    public final EProblem[] REQUIREMENTS_TRACKING_GPS_ALL;
    public final EProblem[] REQUIREMENTS_TRACKING_NET_ALL;

    // Location Services is part of the Google Play services APK. Since it's hard to anticipate
    // the state of the user's device, you should always check that the APK is installed before you
    // attempt to connect to Location Services.
    // https://docs.huihoo.com/android/4.4/training/location/retrieve-current.html
    private final EProblem[] REQUIREMENTS_TRACKING_ANY = {
            PERMISSION_LOC_OFF,
            RODO_DENIED,
//            TRACKING_OFF,
            GOOGLE_MISSING,
            GOOGLE_OFF
//            ORDER_ON_TRACKING_OFF,
//            SWITCH_TO_GPS
    };
    private final EProblem[] REQUIREMENTS_TRACKING_GPS = {
            GPS_OFF
    };
    private final EProblem[] REQUIREMENTS_TRACKING_NET = {
            PERMISSION_NET_OFF,
            NETWORK_OFF,
            GSM_SIGNAL_LOST
    };
    private final EProblem[] REQUIREMENTS_TRACKING_ITSELF = {
            TRACKING_OFF
    };


    /**
     * Checks problems preventing sending data to server
     */
    // ---------------------------------------------------------------------------------------------
    @Nullable
    public ProblemArr checkForSending() {
        return checkForFeature(REQUIREMENTS_SENDING);
    }

    private final EProblem[] REQUIREMENTS_SENDING = {
            PERMISSION_NET_OFF,
            PERMISSION_SMS_OFF,
            RODO_DENIED,
            PHONE_MISSING,
            PASSWORD_MISSING,
            NETWORK_LONG_OFF,
            GSM_SIGNAL_LOST
    };


    /**
     * Checks problems that prevent getting Firebase authentication token
     */
    // ---------------------------------------------------------------------------------------------
    @Nullable
    public ProblemArr checkForAuth() {
        return checkForFeature(REQUIREMENTS_AUTH);
    }

    private final EProblem[] REQUIREMENTS_AUTH = {
            PERMISSION_NET_OFF,
            NETWORK_LONG_OFF,
            GSM_SIGNAL_LOST,
            GOOGLE_MISSING,
            GOOGLE_OFF
    };


    /**
     * Checks problems that prevent saving files - necessary to save pic received in a message
     */
    // ---------------------------------------------------------------------------------------------
    // TODO 9: test checkForNetwork
    @Nullable
    public ProblemArr checkForNetwork() {
        return checkForFeature(REQUIREMENTS_NETWORK);
    }

    private final EProblem[] REQUIREMENTS_NETWORK = {
            PERMISSION_NET_OFF,
            NETWORK_LONG_OFF,
            GSM_SIGNAL_LOST
    };


//    /**
//     * Checks problems that signal incoming messages
//     */
//    // ---------------------------------------------------------------------------------------------
//    @Nullable
//    public ProblemArr checkForMsgOrder() {
//        return checkForFeature(REQUIREMENTS_MSG_ORDER);
//    }
//
//    private final EProblem[] REQUIREMENTS_MSG_ORDER = {
//            MSG_NEW,
//            ORDER_NEW
//    };


    /**
     * Checks problems that block using phone camera - necessary to make a pic and send it
     * immediately in a text message
     */
    // ---------------------------------------------------------------------------------------------
    private final EProblem[] REQUIREMENTS_CAMERA = {
            PERMISSION_FILES_OFF,
            PERMISSION_CAMERA_OFF
    };

    @Nullable
    public ProblemArr checkForCamera() {
        return checkForFeature(REQUIREMENTS_CAMERA);
    }


    /**
     * Checks problems that prevent saving files - necessary to save pic received in a message
     */
    // ---------------------------------------------------------------------------------------------
    @Nullable
    public ProblemArr checkForFiles() {
        return checkForFeature(REQUIREMENTS_FILES);
    }

    private final EProblem[] REQUIREMENTS_FILES = {
            PERMISSION_FILES_OFF
    };


    /**
     * REQUIREMENTS - PRIVATE TOOLS
     */
    // =============================================================================================
    @Nullable
    private ProblemArr checkForFeature(@NotNull EProblem[] eProblemArr) {
        ProblemArr problems = null;

        for (EProblem problem : eProblemArr)
            if (hasProblem(problem)) {

                if (problems == null)
                    problems = new ProblemArr();

                problems.add(problem);
            }

        return problems;
    }

    public boolean hasProblem(EProblem problem) {
        switch (problem) {

            // MESSAGE EVENT
            // =====================================================================================
            case MESSAGE_NEW:
                return hasNewMsg();


            // ORDER EVENT
            // =====================================================================================
            case ORDER_NEW:
                return hasNewOrder();


            // ORDER UNDER WAY BUT TRACKING IS OFF
            // =====================================================================================
            case ORDER_ON_TRACKING_OFF:
                return !isTrackingOn() && isOrderUnderWay();


            // PERMISSIONS
            // =====================================================================================
            case PERMISSIONS_ANY_OFF:
                return !permissions.hasAllPermissions();

            case PERMISSION_NET_OFF:
                return !permissions.hasNetPermissions();

            case PERMISSION_SMS_OFF:
                return !permissions.hasSmsPermissions();

            case PERMISSION_LOC_OFF:
                return !permissions.hasGpsPermissions();

            case PERMISSION_FILES_OFF:
                return !permissions.hasFilesPermission();

            case PERMISSION_CAMERA_OFF:
                return !permissions.hasCameraPermission();


            // APP PERSISTENT DATA STATE
            // =====================================================================================
            case DATA_WIPED:
                return hasProblem(RODO_DENIED)
                        && hasProblem(PHONE_MISSING)
                        && hasProblem(PASSWORD_MISSING)
                        && hasProblem(FIREBASE_MISSING);

            case RODO_DENIED:
                return !reqsStorage.isRodoAccepted();

            case RODO_MISSING:
                return !reqsStorage.hasRodoInStorage();

            case PHONE_MISSING:
                return !hasPhoneNo();

            case PASSWORD_MISSING:
                return !reqsStorage.hasPasswordInStorage();

            case FIREBASE_MISSING:
                return !reqsStorage.hasFirebaseInStorage();


            // SERVER AND CONNECTIVITY
            // =====================================================================================
            case NETWORK_OFF:
                return !isNetAvailable();

            case NETWORK_LONG_OFF:
                return !isNetAvailable() && isServerLongOut();

            case SERVER_OUT:
                return reqsStorage.getTimeServerLost() < SERVER_AVAILABLE;

            case SERVER_SMS_ONLY:
                return hasProblem(SERVER_OUT) && reqsStorage.isServerSmsGood();

            case GSM_SIGNAL_LOST:
                return !hasWifiSignal() && !hasGsmSignal();

            case HTTP_CONN_TIMEOUT:
                return reqsStorage.getLastServerErr() == ERR_HTTP_CONN_TIMEOUT;

            case HTTP_SERV_NOT_FOUND:
                return reqsStorage.getLastServerErr() == ERR_HTTP_SERV_NOT_FOUND;

            case SERV_INTERNAL_ERR:
                return reqsStorage.getLastServerErr() == ERR_HTTP_SERV_INTERNAL_ERR;

            case SERV_PHONE_UNKNOWN_TO_SERVER:
                return reqsStorage.getLastServerErr() == ERR_SERV_PHONE_UNKNOWN;

            case SERV_ACTIVATE_WINDOW_EXPIRED:
                return reqsStorage.getLastServerErr() == ERR_SERV_ACTIV_WINDOW_EXPIRED;

            case SERV_PASSWORD_REJECT:
                return reqsStorage.getLastServerErr() == ERR_SERV_PASSWORD_REJECT;


            ///TRACKING
            // =====================================================================================
            case TRACKING_OFF:
                return !isTrackingOn();

            case GPS_OFF:
                return !isGpsOn();

            case SWITCH_TO_GPS:
                // TODO 9: verify whether this case is correct - check with blueprint while implementing
                return isTrackingOn() && !isGpsOn();


            // GOOGLE
            // =====================================================================================
            case GOOGLE_MISSING:
                return !isGoogleInstalled();

            case GOOGLE_OFF:
                return !isGoogleOn();


            // UNSUPPORTED CASE
            // =====================================================================================
            default:
                throw MException.get(EProdException.SWITCH_MISSING_CASE, "Problem name: " + problem.name(), TAG);
        }
    }


    /**
     * SERVER STATUS
     */
    // =============================================================================================
    public boolean isServerLongOut() {
        return utilsTime.nowMillis() - reqsStorage.getTimeServerLost() > config.SERVER_LOST_LONG_MS;
    }

    public EServerStatus getServerStatus() {
        ProblemArr problemArr = checkForServer();
        if (problemArr == null || problemArr.isEmpty())
            return HTTP_OK;
        if (problemArr.containsAny(REQUIREMENTS_SERVER_COMMON))
            return OUT;
        else if (problemArr.containsNone(REQUIREMENTS_SERVER_HTTP))
            return HTTP_OK;
        else if (problemArr.containsNone(REQUIREMENTS_SERVER_SMS))
            return SMS_OK;
        else
            return OUT;
    }


    /**
     * WHAT IS VISIBLE ON TOP
     */
    // =============================================================================================
    public boolean isComingFromBackground() {
        return visibilityChecker.wasGoneToBackground();
    }

    public boolean isAppVisible() {
        return visibilityChecker.isAppVisible();
    }

    public boolean isMsgsVisible() {
        return visibilityChecker.isActivityVisible(ActvMessages.class);
    }

    // TODO 1: remove after refactoring ActvQuickMessages to ViewModel
    public boolean isQuickMsgsVisible() {
        return visibilityChecker.isActivityVisible(ActvMessagesQuick.class);
    }

    public boolean isAllOrdersVisible() {
        return visibilityChecker.isActivityVisible(ActvOrdersAll.class);
    }

    public boolean isCurrentOrderVisible(int id) {
        // TODO 9: add check for id of the visible order - for now only temporarily it is NOT checked
        return visibilityChecker.isActivityVisible(ActvOrderCurrent.class);
    }

    public boolean isWholeOrdVisible() {
        // … say whether the whole order fits on the screen (no part is invisible);
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }


    /**
     * MESSAGES
     */
    // =============================================================================================
    public boolean hasNewMsg() {
        // Check in storage?
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }


    /**
     * ORDERS
     */
    // =============================================================================================
    public boolean hasNewOrder() {
        // Check in storage?
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public boolean isOrderUnderWay() {
        List<Order> orderList = ordersStorage.getCurrentOrders();

        if (orderList == null)
            return false;

        final long timeNow = utilsTime.currentTimestamp();
        for (Order order : orderList)
            if (!order.isUnloaded() && order.getLoadingDate() - timeNow < config.ORDER_TRACKING_LOADING_ADVANCE)
                return true;

        return false;
    }

    public boolean hasOrdBeenRead(int ord) {
        //     return STORAGE.getOrderHasBeenRead (ord);
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }


    /**
     * GEOFENCING
     */
    // =============================================================================================
    public boolean hasGeofencAny() {
        return geofStorage.getGeofencingAll().size() > 0;
    }

    public boolean hasGeofencPoint(int geof) {
        //     return STORAGE.getGeofencingAll.contains(geof);
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }


    /**
     * TRACKING
     */
    // =============================================================================================
    public boolean isGpsOn() {
        return locationManagerWrapper.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    public boolean isTrackingOn() {
        MyLog.d(TAG, "LocStorage hash: " + cleanName(locStorage));
        return locStorage.getTrackingEnabled();
    }

    public boolean isFastTracking() {
        return locStorage.getTimeEndFastTracking() > utilsTime.currentTimestamp()
                || geofStorage.isGeofencClose()
                || locStorage.isLocatingFreqFast();
    }

    public boolean hasFreshLocationRequest() {
        for (PacketToServer packet : locStorage.getPacketsWaitingForPosition())
            if (packet.getEPacketToServer().equals(POSITION_REPORT))
                return true;
        return false;
    }

    // IS LOCATING POSSIBLE
    // ==============================================================================================
    public boolean isLocatingAvailableCheck() {
        return isLocatingAvailable(checkForTrackingNow());
    }

    public boolean isLocatingAvailable(@androidx.annotation.Nullable ProblemArr problems) {
        return problems == null || isGpsLocatingAvailable(problems) || isNetLocatingAvailable(problems);
    }

    public boolean isGpsLocatingAvailable(@androidx.annotation.Nullable ProblemArr problems) {
        return problems == null || problems.containsNone(REQUIREMENTS_TRACKING_GPS_ALL);
    }

    public boolean isNetLocatingAvailable(@androidx.annotation.Nullable ProblemArr problems) {
        return problems == null || problems.containsNone(REQUIREMENTS_TRACKING_NET_ALL);
    }


    /**
     * CONNECTIVITY
     */
    // =============================================================================================
    public boolean isWifiOn() {
        return wifiManager.isWifiEnabled();
    }

    public boolean hasWifiSignal() {

        if (!isWifiOn())
            return false;

        // WifiInfo cannot be obtained
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        if (wifiInfo == null)
            return false;

        // check if any WiFi network is connected, if so we will getAlertDialog the network ID
        return wifiInfo.getNetworkId() != -1;
    }

    public boolean isGsmDataOn() {
        if (Build.VERSION.SDK_INT < 26)
            return (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                    && (telephonyManager.getDataState() != TelephonyManager.DATA_DISCONNECTED);
        else if (ActivityCompat.checkSelfPermission(main,
                Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED)
            return telephonyManager.isDataEnabled();
        else
            return false;
    }

    public boolean hasGsmSignal() {
        return (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                && (telephonyManager.getDataState() == TelephonyManager.DATA_CONNECTED);
    }

    public boolean isNetAvailable() {
        final boolean isWiFiAvailable = isWifiOn() && hasWifiSignal();
        final boolean isGsmDataAvailable = isGsmDataOn() && hasGsmSignal();

        return (isWiFiAvailable || isGsmDataAvailable)
                && hasPermission(Manifest.permission.INTERNET);
    }

    // DOMINIK .................................
    // TODO 9:  remove or USE IT wherever net is required (or make sure checking for roaming is NOT required or)
    public boolean isRoamingEnabled(final Context context) {
        try {
            if (Build.VERSION.SDK_INT < 17)
                return (Settings.System.getInt(context.getContentResolver(), Settings.Secure.DATA_ROAMING, 0) == 1);
            return (Settings.Global.getInt(context.getContentResolver(), Settings.Global.DATA_ROAMING, 0) == 1);
        } catch (Exception ex) {
            return false;
        }
    }

    // TODO 9:  remove or USE IT wherever net is required (or make sure checking for roaming is NOT required or)
    public boolean isNetworkConnected() {
        NetworkInfo netInfo = connectivityManager.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }
    // DOMINIK .................................

    public boolean hasSentPasswordRequest() {
        return sendStorage.getPasswordRequestPacket() != null;
    }


    /**
     * APP VISIBILITY
     */
    // =============================================================================================
    public FragmentActivity getCurrActivity() {
        return visibilityChecker.getActivity();
    }


    /**
     * PACKETS
     */
    // =============================================================================================
    public boolean hasPacketsToSend() {
        return sendStorage.getPacketsToSend().size() > 0;
    }

    public boolean shouldSendNowAll() {
        return sendStorage.getSendNowMode().equals(ESendNowMode.ALL);
    }


    /**
     * REQUIREMENTS
     */
    // =============================================================================================
    public boolean hasPermission(String permission) {
        return permissions.isPermissionGranted(permission);
    }

    // TODO 9: test hasPermissionsAll
    public boolean hasPermissionsAll() {
        return !hasProblem(PERMISSIONS_ANY_OFF);
    }

    public boolean isDontAskAgain(String permission) {
        // The system provides the Activity.shouldShowRequestPermissionRationale(String) method.
        // This method returns true if the app has requested this permission previously and
        // the user denied the request. That indicates that you should probably explain to the user
        // why you need the permission.
        // If the user turned down the permission request in the past and chose the Don't ask again
        // option in the permission request system dialog, this method returns false. The method
        // also returns false if the device policy prohibits the app from having that permission.
        if (Build.VERSION.SDK_INT < 23)
            return false;
        else
            return reqsStorage.isPermissionDenied(permission) !=
                    getCurrActivity().shouldShowRequestPermissionRationale(permission);
    }

    public boolean anyDontAskAgain() {
        for (String permission : permissions.APP_PERMISSIONS_REQUIRED_ARR)
            if (isDontAskAgain(permission))
                return true;
        return false;
    }

    public boolean isRodoAccepted() {
        return reqsStorage.isRodoAccepted();
    }

    public boolean isGoogleInstalled() {
        return googleApiAvailability.isGooglePlayServicesAvailable(main) != ConnectionResult.SERVICE_MISSING;
    }

    public boolean isGoogleOn() {
        if (debugSettings.SKIP_GOOGLE_PLAY_SERVICES_CHECK)
            return true;

        if (!isGoogleInstalled())
            return false;

        return googleApiAvailability.isGooglePlayServicesAvailable(main) == ConnectionResult.SUCCESS;
    }

    /**
     * Reading phone No problems:
     * - permissions.... requestPermission() is asynchronous - requires onRequestPermissionsResult()
     * in activity to run once result is obtained - we need to do it synchronously
     * - returned phone No contains country code - and we have no means to know how many characters
     * of it there are - we cannot always extract it from the number
     * Hence for now we will not use this method - it is left here for possible future employment
     */
    @SuppressLint("HardwareIds")
    public String getPhoneNumber() {

        // https://stackoverflow.com/questions/2480288/programmatically-obtain-the-phone-number-of-the-android-phone
        // https://android-developers.googleblog.com/2017/10/effective-phone-number-verification.html

        boolean hasPhoneNoPermissions = true;
        final String[] permissionArr = PHONE_NO_PERMISSIONS_ARR;

        for (String permission : permissionArr)
            hasPhoneNoPermissions &= ActivityCompat.checkSelfPermission(main, permission) == PackageManager.PERMISSION_GRANTED;

        if (!hasPhoneNoPermissions)
            permissions.grantPermissions(getCurrActivity(), Arrays.asList(permissionArr));

        if (!hasPhoneNoPermissions)
            return "";

        return ((TelephonyManager) main.getSystemService(Context.TELEPHONY_SERVICE)).getLine1Number();
    }

    public boolean hasPhoneNo() {
        return reqsStorage.getPhoneNo() != null;
    }

    public boolean hasFirebase() {
        return reqsStorage.getFirebaseId() != null;
    }

    public boolean hasPassword() {
        return reqsStorage.getPassword() != null;
    }

    public boolean isAuthCheckerWorking() {
        return isAuthCheckerWorking;
    }


    /**
     * MAIN-LOOP CHECK-REQUIREMENTS INTERVAL
     */
    // =============================================================================================
    public boolean isCheckReqsFast() {
        long defaultVal = config.INTERVAL_CHECK_REQUIREMENTS_NORMAL;
        long interval = mainStorage.readInterval(makeStorageId_interval(EMainTask.MAINLOOP_CHECK_REQUIREMENTS), defaultVal);
        return interval < defaultVal;
    }
}
