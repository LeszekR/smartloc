package smartloc.truckPhone.main.model;

import android.Manifest;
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

import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.globals.components.problemList.ProblemArr;
import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.Problems;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.VisibilityChecker;
import smartloc.truckPhone.utils.debugTools.DebugSettings;

import static smartloc.truckPhone.netGsmComm.model.packet.EPacketToServer.POSITION_REPORT;


// =================================================================================================
@Singleton
public class AppState {

    private final String TAG = getClass().getSimpleName();

    private Main main;
    private LocationManager locationManager;
    private TelephonyManager telephonyManager;
    private LocStorage locStorage;
    private SendStorage sendStorage;
    private ReqsStorage reqsStorage;
    private VisibilityChecker visibilityChecker;
    private Permissions permissions;
    private Util util;
    private DebugSettings debugSettings;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public AppState(
            @NonNull Main main,
            @NonNull LocationManager locationManager,
            @NonNull TelephonyManager telephonyManager,
            @NonNull LocStorage locStorage,
            @NonNull SendStorage sendStorage,
            @NonNull ReqsStorage reqsStorage,
            @NonNull VisibilityChecker visibilityChecker,
            @NonNull Permissions permissions,
            @NonNull Util util,
            @NonNull DebugSettings debugSettings) {

        this.main = main;
        this.locationManager = locationManager;
        this.telephonyManager = telephonyManager;
        this.locStorage = locStorage;
        this.sendStorage = sendStorage;
        this.reqsStorage = reqsStorage;
        this.visibilityChecker = visibilityChecker;
        this.permissions = permissions;
        this.util = util;
        this.debugSettings = debugSettings;
    }


    // PUBLIC
    // =============================================================================================
    public Packet passwordRequestPacketQueued() {
        Set<Packet> packetsToSend = sendStorage.getPacketsToSend();
        for (Packet packet : packetsToSend) {
            if (packet.getEPacketToServer() == EPacketToServer.ACTIVATE)
                return packet;
        }
        return null;
    }


    //     ...follow sheet "app_state" here;
    //     Enum dialogType {Sender_DLG, Server_DLG, Tracking_DLG, ...};
    //     var HashMap<Enum.dialogType, bool> dialogStates;
    //     dialogStates.put (Sender_DLG, true);
    //     dialogStates.put (Server_DLG, true);
    //     dialogStates.put (Tracking_DLG, true);
    //     ...;
    // }


    // CHECK REQUIREMENTS
    // =============================================================================================
    // checkForServer () {
    //     return THIS.checkForFeature (serverReqs[];
    //

    // ---------------------------------------------------------------------------------------------
    public ProblemArr checkForTracking() {
//        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD,"checkForTracking", TAG);

        // TODO here we must check also if tracking is enabled

        ProblemArr problems = new ProblemArr();
        if (!permissions.hasGpsPermission() && !permissions.hasNetLocationPermission())
            problems.add(Problems.PERMISSIONS_OFF);

        return problems;
//         return THIS.checkForFeature (trackingReqs[]);
    }

    //----------------------------------------------------------------------------------------------
    // checkForSending () {
    //     return THIS.checkForFeature (sendingReqs[]);
    // }

    //----------------------------------------------------------------------------------------------
    // checkForAuth () {
    //     return THIS.checkForFeature (authReqs[]);
    // }

    //----------------------------------------------------------------------------------------------
    // checkForCamera () {
    //     return THIS.checkForFeature (photoReqs[]);
    // }

    // ----------------------------------------------------------------------------------------------
    // private checkForFeature (requirements[]) {
    //     var problems[] = empty;
    //     for each in requirements[];
    //     if not THIS.checkRequirement (requirement)
    //         problems.add (requirement);
    //     return problems;
    // }

    // ----------------------------------------------------------------------------------------------
    // private checkRequirement (id) {
    //     switch (id)
    //         return ... result of the requirement checking method;
    // }

    // ----------------------------------------------------------------------------------------------
    // isCheckReqsFast () {
    //     return MAIN_SERVICE.getCheckReqsInterval < CONFIG.INTERV_CHECK_REQS_NORM;
    // }


    // REQUIREMENTS
    // =============================================================================================

    /**
     * Method for checking if application has required permission
     *
     * @param permission permission name if form Manifest.permission.PERMISSION_NAME
     * @param context    application context
     * @return TRUE if given permission is granted, FALSE otherwise
     */
    public boolean apstHasPermission(String permission, Context context) {
        int result = -1;

        if (Build.VERSION.SDK_INT < 23) {
            result = ContextCompat.checkSelfPermission(context, permission);
        } else {
            result = context.checkSelfPermission(permission);
        }

        if (result == PackageManager.PERMISSION_GRANTED)
            return true;

        return false;
    }

    //----------------------------------------------------------------------------------------------
    //public boolean isDontAskAgain (String permission, Context context) {
    //     return StorageMain.getDontAskAgain (permission);
    // }

    //----------------------------------------------------------------------------------------------
    // anyDontAskAgain () {
    //     ... return true if THIS.isDontAskAgain (p) = true for any p in permissions;
    // }

    // ---------------------------------------------------------------------------------------------
    public boolean isRodoAccepted() {
        return reqsStorage.getRodoAccepted();
    }

    //----------------------------------------------------------------------------------------------
    public boolean isGoogleInstalled() {
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        return
                googleApiAvailability.isGooglePlayServicesAvailable(main)
                        != ConnectionResult.SERVICE_MISSING;
    }

    // ---------------------------------------------------------------------------------------------
    public boolean isGoogleOn() {
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        if (googleApiAvailability.isGooglePlayServicesAvailable(main) == ConnectionResult.SUCCESS) {
            return true;
        }

        return false;
    }

    //----------------------------------------------------------------------------------------------
    public boolean isGooglePlayServicesAvailable() {
        if (debugSettings.SKIP_GOOGLE_PLAY_SERVICES_CHECK)
            return true;

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        return googleApiAvailability.isGooglePlayServicesAvailable(
                main) == ConnectionResult.SUCCESS;
    }

    // ---------------------------------------------------------------------------------------------
    // hasPhoneNo () {
    //     return MainStorage.getPhoneNo != null;
    // }

    // ---------------------------------------------------------------------------------------------
    // hasFirebase () {
    //     return MainStorage.getFirebaseId != null;
    // }

    // ---------------------------------------------------------------------------------------------
    // hasPassword () {
    //     return MainStorage.getPassword != null;
    // }


    // DIALOG'S REQUIREMENTS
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

    // ---------------------------------------------------------------------------------------------
    // shouldShowReminder () {
    //     return MainStorage.getTimeForReminder != null& MainStorage.getTimeForReminder <= now();
    // }


    // SERVER STATUS
    // =============================================================================================
    // getServerStatus () {
    //     problems[] = THIS.checkForSending;
    //     return THIS.defServerStatus (problems);
    // }

    // ---------------------------------------------------------------------------------------------
    // isServerLongOut () {
    //     return MainStorage.getTimeServerLost > Config.SERVER_LOST_LONG_MS;
    // }

    // ---------------------------------------------------------------------------------------------
    // setLastServerProblems (problems) {
    //     // ... keep var with latest list of server conn  problems - to keep MAIN_SERVICE.checkRequirements from calling INFO.showServerStatus when this list has not changed. Do NOT keep it in MainStorage - this has to be a var to be revised in every LOOP or ACTIVITY.onStart cycle (times when server was lost or moved to sms_only are independentyly kept in MainStorage);
    // }

    // ---------------------------------------------------------------------------------------------
    // getLastServerProblems () {
    // }

    // ---------------------------------------------------------------------------------------------
    // defServerStatus (problems[]) {
    //     if (... all checkpoints WWW good ...)
    //         return Enum.SERV_STATUS.HTTP_OK;
    //     else if (... all checkpoints SMS good ...)
    //         return Enum.SERV_STATUS.SMS_OK;
    //     else
    //         return Enum.SERV_STATUS.OUT;
    // }


    // WHAT IS VISIBLE ON TOP
    // =============================================================================================
    public boolean isAppVisible() {
        return visibilityChecker.isAppVisible();
    }

    //----------------------------------------------------------------------------------------------
    public boolean isMainActvVisible() {
        return visibilityChecker.isMainActivityVisible();
    }

    //----------------------------------------------------------------------------------------------
    public boolean isMsgsVisible() {
        return visibilityChecker.isMessagesActivityVisible();
    }

    //----------------------------------------------------------------------------------------------
    public boolean isQuickMsgsVisible() {
        return visibilityChecker.isQuickMessagesActivityVisible();
    }

    //----------------------------------------------------------------------------------------------
    public boolean isAllOrdersVisible() {
        return visibilityChecker.isAllOrdersActivityVisible();
    }

    //----------------------------------------------------------------------------------------------
    public boolean isCurrentOrderVisible() {
        return visibilityChecker.isCurrentOrderActivityVisible();
    }

    //----------------------------------------------------------------------------------------------
    // isOrdVisible (ord) {
    // }


    //----------------------------------------------------------------------------------------------
    // isWholeOrdVisible () {
    //     ... say whether the whole model fits on the screen (no part is invisible);
    // }

    //----------------------------------------------------------------------------------------------
    // hasStatusIcon (type) {
    //     ... return ANDROID.andrHasStatusIcon (type) ...;
    // }

    //----------------------------------------------------------------------------------------------
    // hasNotification (type) {
    //     ... return ANDROID.andrHasNotification (type) ...;
    // }

    //----------------------------------------------------------------------------------------------
    // isAuthStatusShowing () {
    //     ... is dialog dlgInfoAuthStatus visible;
    // }


    // MESSAGES, ORDERS, GEOFENCING
    // =============================================================================================
    // hasNewOrder () {
    // }

    //----------------------------------------------------------------------------------------------
    // hasNewMsg () {
    // }

    //----------------------------------------------------------------------------------------------
    // isOrderUnderWay () {
    //     return now() fits in MainStorage.getOrdersTimeSpan;
    // }

    //----------------------------------------------------------------------------------------------
    // hasOrdBeenRead (ord) {
    //     return MainStorage.getOrderHasBeenRead (ord);
    // }

    //----------------------------------------------------------------------------------------------
    // hasGeofencAny () {
    //     return MainStorage.getGeofencingAll != empty;
    // }

    //----------------------------------------------------------------------------------------------
    // hasGeofencPoint (geof) {
    //     return MainStorage.getGeofencingAll.contains(geof);
    // }


    // TRACKING
    // =============================================================================================
    public boolean isGpsOn() {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    // ---------------------------------------------------------------------------------------------
    public boolean isTrackingOn() {
        return locStorage.getTrackingEnabled();
    }

    // ---------------------------------------------------------------------------------------------
    public boolean isFastTracking() {
        return locStorage.getTimeEndFastTracking() > util.getCurrentTimestamp()
                || locStorage.getGeofencClose()
                || locStorage.getWaitingForFreshLoc();
    }

    // ---------------------------------------------------------------------------------------------
    public boolean hasFreshLocationRequest() {
        for (Packet packet : locStorage.getPacketsWaitingForPosition())
            if (packet.getEPacketToServer().equals(POSITION_REPORT))
                return true;
        return false;
    }


    // CONNECTIVITY
    // =============================================================================================
    public boolean isWifiOn(Context context) {
        WifiManager manager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        return manager.isWifiEnabled();
    }

    // ---------------------------------------------------------------------------------------------
    public boolean isGsmDataOn(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            return telephonyManager.isDataEnabled();
        } else {
            return (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                    && (telephonyManager.getDataState() != TelephonyManager.DATA_DISCONNECTED);
        }
    }

    // ---------------------------------------------------------------------------------------------
    public boolean hasWifiSignal(Context context) {
        WifiManager manager = (WifiManager) context.getApplicationContext().getSystemService((Context.WIFI_SERVICE));

        if (isWifiOn(context)) {
            WifiInfo info = manager.getConnectionInfo();
            // theoretically info may be null
            if (info != null) {
                // wi-fi is on and connection is established
                return info.getNetworkId() != -1;  // wi-fi is on, but no connection
            }
            return false; // in case if WifiInfo cannot be obtained
        }

        return false; // wi-fi is off so there is no connection
    }

    // ---------------------------------------------------------------------------------------------
    public boolean hasGsmSignal(Context context) {
        return (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                && (telephonyManager.getDataState() == TelephonyManager.DATA_CONNECTED);
    }

    // ---------------------------------------------------------------------------------------------
    public boolean isGsmDataAvailable(Context context) {
        return isGsmDataOn(context) && hasGsmSignal(context);
    }

    // ---------------------------------------------------------------------------------------------
    public boolean isNetAvailable(Context context) {
        return
                apstHasPermission(Manifest.permission.INTERNET, context)
                        && hasWifiSignal(context)
                        && hasGsmSignal(context);
    }

    // ---------------------------------------------------------------------------------------------
    public boolean isRoamingEnabled(final Context context) {
        try {
            if (Build.VERSION.SDK_INT < 17)
                return (Settings.System.getInt(context.getContentResolver(), Settings.Secure.DATA_ROAMING, 0) == 1);
            return (Settings.Global.getInt(context.getContentResolver(), Settings.Global.DATA_ROAMING, 0) == 1);
        } catch (Exception ex) {
            return false;
        }
    }

    //----------------------------------------------------------------------------------------------
    public boolean isNetworkConnected() {
        ConnectivityManager connMan = (ConnectivityManager) main.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connMan.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }


    // PACKETS
    // =============================================================================================
    // hasPacketsToSend () {
    //     ... return true if there is min 1 packet to send in MainStorage;
    // }

    //----------------------------------------------------------------------------------------------
    // shouldSendNowAll () {
    //     return MainStorage.getSendNowMode = all;
    // }
}
