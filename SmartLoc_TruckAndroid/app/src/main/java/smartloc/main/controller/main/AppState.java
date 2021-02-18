package smartloc.main.controller.main;

import android.Manifest;
import android.content.Context;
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

import java.util.Arrays;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.features.geofencing.model.GeofStorage;
import smartloc.features.messages.model.MessagesStorage;
import smartloc.features.orders.model.OrdersStorage;
import smartloc.features.tracking.model.LocStorage;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.configuration.Config;
import smartloc.globals.utils.UtilsTime;
import smartloc.globals.utils.VisibilityChecker;
import smartloc.info.infoForPhoneUser.controller.problems.Problems;
import smartloc.info.infoForPhoneUser.model.EServerStatus;
import smartloc.main.controller.main.mainLoop.EMainTask;
import smartloc.main.controller.requirements.Permissions;
import smartloc.main.model.MainStorage;
import smartloc.main.model.ReqsStorage;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.ESendNowMode;
import smartloc.netGsmComm.model.SendStorage;
import smartloc.netGsmComm.model.packet.Packet;
import smartloc.utils.debugTools.DebugSettings;

import static smartloc.globals.components.taskRunner.TaskRunner.makeStorageId_interval;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.FIREBASE_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.GOOGLE_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.GOOGLE_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.GPS_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.HTTP_CONN_TIMEOUT;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.HTTP_SERV_INTERNAL_ERR;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.HTTP_SERV_NOT_FOUND;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.NETWORK_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.ORDER_ON_TRACKING_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.PASSWORD_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.PERMISSION_CAMERA_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.PERMISSION_FILES_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.PERMISSION_LOC_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.PERMISSION_NET_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.PERMISSION_SMS_OFF;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.PHONE_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.RODO_MISSING;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.SERVER_OUT;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.SERV_ACTIV_WINDOW_EXPIRED;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.SERV_PASSWORD_REJECT;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.SERV_PHONE_UNKNOWN;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.SIGNAL_LOST;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.SWITCH_TO_GPS;
import static smartloc.info.infoForPhoneUser.controller.problems.Problems.TRACKING_OFF;
import static smartloc.info.infoForPhoneUser.model.EServerStatus.HTTP_OK;
import static smartloc.info.infoForPhoneUser.model.EServerStatus.OUT;
import static smartloc.info.infoForPhoneUser.model.EServerStatus.SMS_OK;
import static smartloc.main.controller.requirements.EServerErr.ERR_SERV_ACTIV_WINDOW_EXPIRED;
import static smartloc.main.controller.requirements.EServerErr.ERR_SERV_PASSWORD_REJECT;
import static smartloc.main.controller.requirements.EServerErr.ERR_SERV_PHONE_UNKNOWN;
import static smartloc.main.controller.requirements.EServerErr.HTTP_ERR_CONN_TIMEOUT;
import static smartloc.main.controller.requirements.EServerErr.HTTP_ERR_SERV_INTERNAL_ERR;
import static smartloc.main.controller.requirements.EServerErr.HTTP_ERR_SERV_NOT_FOUND;
import static smartloc.netGsmComm.model.packet.EPacketToServer.POSITION_REPORT;


@Singleton
public class AppState {

    private final String TAG = getClass().getSimpleName();

    private final LocationManager locationManager;
    private final TelephonyManager telephonyManager;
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


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public AppState(
            @NonNull TelephonyManager telephonyManager,
            @NonNull LocationManager locationManager,
            @NonNull Main main,
            @NonNull Config config,
            @NonNull UtilsTime utilsTime,

            @NonNull MainStorage mainStorage,
            @NonNull ReqsStorage reqsStorage,
            @NonNull LocStorage locStorage,
            @NonNull SendStorage sendStorage,
            @NonNull MessagesStorage messagesStorage,
            @NonNull OrdersStorage ordersStorage,
            @NonNull GeofStorage geofStorage,

            @NonNull Permissions permissions,
            @NonNull VisibilityChecker visibilityChecker,
            @NonNull DebugSettings debugSettings) {

        this.locationManager = locationManager;
        this.telephonyManager = telephonyManager;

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

        REQUIREMENTS_SERVER_ALL = makeReqsServerAll();
    }

    private Problems[] makeReqsServerAll() {
        ProblemArr requirements = new ProblemArr();
        requirements.addAll(Arrays.asList(REQUIREMENTS_SERVER_COMMON));
        requirements.addAll(Arrays.asList(REQUIREMENTS_SERVER_HTTP));
        requirements.addAll(Arrays.asList(REQUIREMENTS_SERVER_SMS));
        Problems[] problemArray = new Problems[requirements.size()];
        for (int i = 0; i < requirements.size(); i++)
            problemArray[i] = requirements.get(i);
        return problemArray;
    }


    // TODO finish when all atomic app-state methods are ready so can be used here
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
    /**
     * Server access
     */
    // ---------------------------------------------------------------------------------------------
    // This array is created in constructor by combining all three following server-conn arrays
    private final Problems[] REQUIREMENTS_SERVER_ALL;

    private final Problems[] REQUIREMENTS_SERVER_COMMON = {
            RODO_MISSING,
            PHONE_MISSING,
            PASSWORD_MISSING,
            SIGNAL_LOST,
            SERV_PHONE_UNKNOWN,
            SERV_ACTIV_WINDOW_EXPIRED,
            SERV_PASSWORD_REJECT
    };
    private final Problems[] REQUIREMENTS_SERVER_HTTP = {
            PERMISSION_NET_OFF,
            NETWORK_OFF,
            HTTP_CONN_TIMEOUT,
            HTTP_SERV_NOT_FOUND,
            HTTP_SERV_INTERNAL_ERR,
            GOOGLE_MISSING,
            GOOGLE_OFF
    };
    private final Problems[] REQUIREMENTS_SERVER_SMS = {
            PERMISSION_SMS_OFF,
    };


    public ProblemArr checkForServer() {
        return checkForFeature(REQUIREMENTS_SERVER_ALL);
    }


    /**
     * Tracking
     */
    // ---------------------------------------------------------------------------------------------
    private final Problems[] REQUIREMENTS_TRACKING = {
            PERMISSION_LOC_OFF,
            RODO_MISSING,
            NETWORK_OFF,
            SIGNAL_LOST,
            ORDER_ON_TRACKING_OFF,
            TRACKING_OFF,
            GPS_OFF,
            SWITCH_TO_GPS
    };

    public ProblemArr checkForTracking() {
        return checkForFeature(REQUIREMENTS_TRACKING);
    }


    /**
     * Sending data to server
     */
    // ---------------------------------------------------------------------------------------------
    private final Problems[] REQUIREMENTS_SENDING = {
            PERMISSION_NET_OFF,
            PERMISSION_SMS_OFF,
            RODO_MISSING,
            PHONE_MISSING,
            PASSWORD_MISSING,
            NETWORK_OFF,
            SIGNAL_LOST
    };

    public ProblemArr checkForSending() {
        return checkForFeature(REQUIREMENTS_SENDING);
    }


    /**
     * Firebase authentication
     */
    // ---------------------------------------------------------------------------------------------
    private final Problems[] REQUIREMENTS_AUTH = {
            PERMISSION_NET_OFF,
            NETWORK_OFF,
            SIGNAL_LOST,
            GOOGLE_MISSING,
            GOOGLE_OFF
    };

    public ProblemArr checkForAuth() {
        return checkForFeature(REQUIREMENTS_AUTH);
    }


    /**
     * Camera
     */
    // ---------------------------------------------------------------------------------------------
    private final Problems[] REQUIREMENTS_CAMERA = {
            PERMISSION_FILES_OFF,
            PERMISSION_CAMERA_OFF
    };

    public ProblemArr checkForCamera() {
        return checkForFeature(REQUIREMENTS_CAMERA);
    }


    /**
     * REQUIREMENTS - PRIVATE TOOLS
     */
    // =============================================================================================
    @Nullable
    private ProblemArr checkForFeature(@NotNull Problems[] problemsArr) {
        ProblemArr problems = null;
        for (Problems problem : problemsArr)
            if (hasProblem(problem)) {
                if (problems == null) problems = new ProblemArr();
                problems.add(problem);
            }
        return problems;
    }

    private boolean hasProblem(Problems problem) {
        switch (problem) {

            // MESSAGE EVENT
            // =====================================================================================
            case MSG_NEW:
                return hasNewMsg();


            // ORDER EVENT
            // =====================================================================================
            case ORDER_NEW:
                return hasNewOrder();


            // ORDER UNDER WAY BUT TRACKING IS OFF
            // =====================================================================================
            case ORDER_ON_TRACKING_OFF:
                return isOrderUnderWay() && !isTrackingOn();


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
                return hasProblem(RODO_MISSING)
                        || hasProblem(PHONE_MISSING)
                        || hasProblem(PASSWORD_MISSING)
                        || hasProblem(FIREBASE_MISSING);

            case RODO_MISSING:
                return !reqsStorage.hasRodoInStorage();

            case PHONE_MISSING:
                return !reqsStorage.hasPhoneInStorage();

            case PASSWORD_MISSING:
                return !reqsStorage.hasPasswordInStorage();

            case FIREBASE_MISSING:
                return !reqsStorage.hasFirebaseInStorage();


            // SERVER AND CONNECTIVITY
            // =====================================================================================
            case NETWORK_OFF:
                return isNetAvailable();

            case SERVER_OUT:
                return reqsStorage.getTimeServerLost() != null;

            case SERVER_SMS_ONLY:
                return hasProblem(SERVER_OUT) && reqsStorage.isServerSmsGood();

            case SIGNAL_LOST:
                return !hasWifiSignal() && !hasGsmSignal();

            case HTTP_CONN_TIMEOUT:
                return reqsStorage.getLastServerErr() == HTTP_ERR_CONN_TIMEOUT;

            case HTTP_SERV_NOT_FOUND:
                return reqsStorage.getLastServerErr() == HTTP_ERR_SERV_NOT_FOUND;

            case HTTP_SERV_INTERNAL_ERR:
                return reqsStorage.getLastServerErr() == HTTP_ERR_SERV_INTERNAL_ERR;

            case PHONE_UNKNOWN_TO_SERVER:
                return reqsStorage.getLastServerErr() == ERR_SERV_PHONE_UNKNOWN;

            case ACTIVATE_WINDOW_EXPIRED:
                return reqsStorage.getLastServerErr() == ERR_SERV_ACTIV_WINDOW_EXPIRED;

            case PASSWORD_REJECT:
                return reqsStorage.getLastServerErr() == ERR_SERV_PASSWORD_REJECT;


            ///TRACKING
            // =====================================================================================
            case TRACKING_OFF:
                return !isTrackingOn();

            case GPS_OFF:
                return !isGpsOn();

            case SWITCH_TO_GPS:
                return !isGpsOn();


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


    // SUBTITLE
    // =============================================================================================
    // shouldShowDialog (Enum.dialogType, currState, forceShow) {
    //     if currState = true
    //         dialogStates [dialogType] = true;
    //     showDialog = false;
    //     else if oldState = true
    //         dialogStates [dialogType] = false;
    //     showDialog = true;
    //     if showDialog = true || forceShow
    //         showDialog = false;
    //     return true;
    //     return false;
    // }


    // SUBTITLE
    // =============================================================================================
    // isAuthStatusShowing () {
    //     … is dialog dlgInfoAuthStatus visible;
    // }


    // SUBTITLE
    // =============================================================================================
    public EServerStatus getServerStatus() {
        return defServerStatus(checkForServer());
    }

    private EServerStatus defServerStatus(ProblemArr problems) {
        if (foundInArray(problems, REQUIREMENTS_SERVER_COMMON))
            return OUT;
        else if (!foundInArray(problems, REQUIREMENTS_SERVER_HTTP))
            return HTTP_OK;
        else if (!foundInArray(problems, REQUIREMENTS_SERVER_SMS))
            return SMS_OK;
        else
            return OUT;
    }

    private boolean foundInArray(ProblemArr problemsFound, Problems[] problemsTemplate) {
        for (Problems problem : problemsFound)
            for (Problems templateProblem : problemsTemplate)
                if (problem == templateProblem)
                    return true;
        return false;
    }


    /**
     * WHAT IS VISIBLE ON TOP
     */
    // =============================================================================================
    public boolean isAppVisible() {
        return visibilityChecker.isAppVisible();
    }

    public boolean isMsgsVisible() {
        return visibilityChecker.isMessagesActivityVisible();
    }

    public boolean isQuickMsgsVisible() {
        return visibilityChecker.isQuickMessagesActivityVisible();
    }

    public boolean isMainActvVisible() {
        return visibilityChecker.isMainActivityVisible();
    }

    public boolean isCurrentOrderVisible(int id) {
        // TODO add check for id of the visible order - for now only temporarily it is NOT checked
        return visibilityChecker.isCurrentOrderActivityVisible();
    }

    public boolean isAllOrdersVisible() {
        return visibilityChecker.isAllOrdersActivityVisible();
    }

    public boolean isWholeOrdVisible() {
        // … say whether the whole order fits on the screen (no part is invisible);
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public boolean hasStatusIcon(int type) {
        //     … return ANDROID.andrHasStatusIcon (type) …;
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public boolean hasNotification(int type) {
        //     … return ANDROID.andrHasNotification (type) …;
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }


    /**
     * MESSAGES
     */
    // =============================================================================================
    public boolean hasNewMsg() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }


    /**
     * ORDERS
     */
    // =============================================================================================
    public boolean hasNewOrder() {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }

    public boolean isOrderUnderWay() {
        //     return now() fits in STORAGE.getOrdersTimeSpan;
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);

        // TODO add / retrieve load-unload dates from Order - implement it there, use here
//        Pair<Long, Long> timeSpan = ordersStorage.getOrdersTimeSpan();
//        List<Order> orderList = ordersStorage.getCurrentOrders();
//        for (Order order : orderList)
//            if (order.getLoadingDate() >= timeSpan.first && order.getUnloadingDate() <= timeSpan.second)
//                return true;
//        return false;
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
     * SERVER STATUS
     */
    // =============================================================================================
    public boolean isServerLongOut() {
        //     return STORAGE.getTimeServerLost > Config.SERVER_LOST_LONG_MS;
        return utilsTime.nowMillis() - reqsStorage.getTimeServerLost() > config.SERVER_LOST_LONG_MS;
    }


    /**
     * TRACKING
     */
    // =============================================================================================
    public boolean isGpsOn() {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    public boolean isTrackingOn() {
        return locStorage.getTrackingEnabled();
    }

    public boolean isFastTracking() {
        return locStorage.getTimeEndFastTracking() > utilsTime.getCurrentTimestamp()
                || geofStorage.getGeofencClose()
                || locStorage.getWaitingForFreshLoc();
    }

    // DOMINIK ...............................
    // TODO verify if still needed and where - refactor if not
    public boolean hasFreshLocationRequest() {
        for (Packet packet : locStorage.getPacketsWaitingForPosition())
            if (packet.getEPacketToServer().equals(POSITION_REPORT))
                return true;
        return false;
    }
    // DOMINIK ...............................


    /**
     * CONNECTIVITY
     */
    // =============================================================================================
    public boolean isWifiOn() {
        WifiManager manager = (WifiManager) main.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        return manager.isWifiEnabled();
    }

    public boolean hasWifiSignal() {
        WifiManager manager = (WifiManager) main.getApplicationContext().getSystemService((Context.WIFI_SERVICE));

        // wi-fi is off so there is no connection
        if (!isWifiOn())
            return false;

        // theoretically wifiInfo may be null
        // WifiInfo cannot be obtained
        WifiInfo wifiInfo = manager.getConnectionInfo();
        if (wifiInfo == null)
            return false;

        // wi-fi is on and connection is established
        return wifiInfo.getNetworkId() != -1;
    }

    public boolean isGsmDataOn() {
        if (Build.VERSION.SDK_INT >= 26) {
            return telephonyManager.isDataEnabled();
        } else {
            return (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                    && (telephonyManager.getDataState() != TelephonyManager.DATA_DISCONNECTED);
        }
    }

    public boolean hasGsmSignal() {
        return (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                && (telephonyManager.getDataState() == TelephonyManager.DATA_CONNECTED);
    }

//    public boolean isWiFiAvailable() {
//        return isWifiOn() && hasWifiSignal();
//    }
//
//    public boolean isGsmDataAvailable() {
//        return isGsmDataOn() && hasGsmSignal();
//    }

    public boolean isNetAvailable() {

        final boolean isWiFiAvailable = isWifiOn() && hasWifiSignal();
        final boolean isGsmDataAvailable = isGsmDataOn() && hasGsmSignal();

        return apstHasPermission(Manifest.permission.INTERNET)
                && (isWiFiAvailable || isGsmDataAvailable);
    }

    // DOMINIK .................................
    // TU PRZERWAŁEM
    // TODO  USE IT wherever net is required (or make sure checking for roaming is NOT required or)
    public boolean isRoamingEnabled(final Context context) {
        try {
            if (Build.VERSION.SDK_INT < 17)
                return (Settings.System.getInt(context.getContentResolver(), Settings.Secure.DATA_ROAMING, 0) == 1);
            return (Settings.Global.getInt(context.getContentResolver(), Settings.Global.DATA_ROAMING, 0) == 1);
        } catch (Exception ex) {
            return false;
        }
    }

    // TODO  USE IT wherever net is required (or make sure checking for roaming is NOT required or)
    public boolean isNetworkConnected() {
        NetworkInfo netInfo =
                ((ConnectivityManager) main.getSystemService(Context.CONNECTIVITY_SERVICE))
                        .getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }
    // DOMINIK .................................

    public boolean hasSentPasswordRequest() {
        return sendStorage.getPasswordRequestPacket() != null;
    }


    /**
     * DIALOG'S REQUIREMENTS
     */
    // =============================================================================================
    public boolean shouldShowReminder() {
        //     return STORAGE.getTimeForReminder != null& STORAGE.getTimeForReminder <= now();
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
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
    public boolean apstHasPermission(String permission) {
        return permissions.hasPermission(permission);
    }

    public boolean isDontAskAgain(String permission) {
        return reqsStorage.isDontAskAgain(permission);
    }

    public boolean anyDontAskAgain() {
        for (String permission : permissions.APP_PERMISSIONS_REQUIRED_ARR)
            if (isDontAskAgain(permission))
                return true;
        return false;
    }

    public boolean isRodoAccepted() {
        return reqsStorage.getRodoAccepted();
    }

    public boolean isGoogleInstalled() {
        return GoogleApiAvailability
                .getInstance()
                .isGooglePlayServicesAvailable(main) != ConnectionResult.SERVICE_MISSING;
    }

    public boolean isGoogleOn() {
        if (debugSettings.SKIP_GOOGLE_PLAY_SERVICES_CHECK)
            return true;
        return isGoogleInstalled() && GoogleApiAvailability
                .getInstance()
                .isGooglePlayServicesAvailable(main) == ConnectionResult.SUCCESS;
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


    /**
     * MAIN-LOOP CHECK-REQUIREMENTS INTERVAL
     */
    // =============================================================================================
    public boolean isCheckReqsFast() {
        long defaultVal = config.INTERVAL_CHECK_REQUIREMENTS_NORMAL;
        long interval = mainStorage.readInterval(makeStorageId_interval(EMainTask.CHECK_REQUIREMENTS), defaultVal);
        return interval < defaultVal;
    }
}
