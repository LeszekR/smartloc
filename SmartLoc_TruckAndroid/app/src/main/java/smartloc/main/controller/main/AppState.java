package smartloc.main.controller.main;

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

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import smartloc.features.tracking.model.LocStorage;
import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.utils.Util;
import smartloc.globals.utils.UtilsTime;
import smartloc.globals.utils.VisibilityChecker;
import smartloc.main.controller.requirements.Permissions;
import smartloc.main.model.ReqsStorage;
import smartloc.netGsmComm.model.SendStorage;
import smartloc.netGsmComm.model.packet.Packet;
import smartloc.utils.debugTools.DebugSettings;

import static smartloc.netGsmComm.model.packet.EPacketToServer.POSITION_REPORT;


@Singleton
public class AppState {

    private final String TAG = getClass().getSimpleName();

    private final Main main;
    private final LocationManager locationManager;
    private final TelephonyManager telephonyManager;
    private final LocStorage locStorage;
    private final SendStorage sendStorage;
    private final ReqsStorage reqsStorage;
    private final VisibilityChecker visibilityChecker;
    private final Permissions permissions;
    private final Util util;
    private final UtilsTime utilsTime;
    private final DebugSettings debugSettings;


    // CONSTRUCTOR
    // ==============================================================================================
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
            @NonNull  UtilsTime utilsTime,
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
        this.utilsTime = utilsTime;
        this.debugSettings = debugSettings;
    }


    // // (marker for Excel filter only) {
    //     ...follow sheet "app_state" here;
    //     Enum dialogType {Sender_DLG, Server_DLG, Tracking_DLG, …};
    //     var HashMap<Enum.dialogType, bool> dialogStates;
    //     dialogStates.put (Sender_DLG, true);
    //     dialogStates.put (Server_DLG, true);
    //     dialogStates.put (Tracking_DLG, true);
    //     …;
    // }


    /** REQUIREMENTS */
    // ----------------------------------------------------------------------------------------------
    // checkForServer () {
    //     return THIS.checkForFeature (serverReqs[];
    // }

    public ProblemArr checkForTracking() {
        // TODO here we must check also if tracking is enabled - implement anew
//         return THIS.checkForFeature (trackingReqs[]);

//        ProblemArr problems = new ProblemArr();
//        if (!permissions.hasGpsPermission() && !permissions.hasNetLocationPermission())
//            problems.add(Problems.PERMISSIONS_OFF);
//
//        return problems;
        // TODO remove MOCK!
        return null;
    }

    // checkForSending () {
    //     return THIS.checkForFeature (sendingReqs[]);
    // }

    // checkForAuth () {
    //     return THIS.checkForFeature (authReqs[]);
    // }

    // checkForCamera () {
    //     return THIS.checkForFeature (photoReqs[]);
    // }


    /** REQUIREMENTS - PRIVATE TOOLS */
    // ----------------------------------------------------------------------------------------------
    // private checkForFeature (requirements[]) {
    //     var problems[] = empty;
    //     for each in requirements[];
    //     if not THIS.checkRequirement (requirement)
    //         problems.add (requirement);
    //     return problems;
    // }

    // private checkRequirement (name) {
    //     switch (name)
    //         return … result of the requirement checking method;
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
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
    // ----------------------------------------------------------------------------------------------
    // isAuthStatusShowing () {
    //     … is dialog dlgInfoAuthStatus visible;
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    // getServerStatus () {
    //     problems[] = THIS.checkForSending;
    //     return THIS.defServerStatus (problems);
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    // defServerStatus (problems[]) {
    //     if (… all checkpoints WWW good …)
    //         return Enum.SERV_STATUS.HTTP_OK;
    //     else if (… all checkpoints SMS good …)
    //         return Enum.SERV_STATUS.SMS_OK;
    //     else
    //         return Enum.SERV_STATUS.OUT;
    // }


    /** WHAT IS VISIBLE ON TOP */
    // ----------------------------------------------------------------------------------------------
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

    // isOrdVisible (ord) {
    // }

    public boolean isCurrentOrderVisible() {
        return visibilityChecker.isCurrentOrderActivityVisible();
    }

    public boolean isAllOrdersVisible() {
        return visibilityChecker.isAllOrdersActivityVisible();
    }

    // isWholeOrdVisible () {
    //     … say whether the whole order fits on the screen (no part is invisible);
    // }

    // hasStatusIcon (type) {
    //     … return ANDROID.andrHasStatusIcon (type) …;
    // }

    // hasNotification (type) {
    //     … return ANDROID.andrHasNotification (type) …;
    // }


    /** MESSAGES, ORDERS, GEOFENCING */
    // ----------------------------------------------------------------------------------------------
    // hasNewOrder () {
    // }

    // hasNewMsg () {
    // }

    // isOrderUnderWay () {
    //     return now() fits in STORAGE.getOrdersTimeSpan;
    // }

    // hasOrdBeenRead (ord) {
    //     return STORAGE.getOrderHasBeenRead (ord);
    // }

    // hasGeofencAny () {
    //     return STORAGE.getGeofencingAll != empty;
    // }

    // hasGeofencPoint (geof) {
    //     return STORAGE.getGeofencingAll.contains(geof);
    // }


    /** SERVER STATUS */
    // ----------------------------------------------------------------------------------------------
    // isServerLongOut () {
    //     return STORAGE.getTimeServerLost > Config.SERVER_LOST_LONG_MS;
    // }


    /** TRACKING */
    // ----------------------------------------------------------------------------------------------
    public boolean isGpsOn() {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    public boolean isTrackingOn() {
        return locStorage.getTrackingEnabled();
    }

    public boolean isFastTracking() {
        return locStorage.getTimeEndFastTracking() > utilsTime.getCurrentTimestamp()
                || locStorage.getGeofencClose()
                || locStorage.getWaitingForFreshLoc();
    }

    // DOMINIK ...............................
    public boolean hasFreshLocationRequest() {
        for (Packet packet : locStorage.getPacketsWaitingForPosition())
            if (packet.getEPacketToServer().equals(POSITION_REPORT))
                return true;
        return false;
    }
    // DOMINIK ...............................


    /** CONNECTIVITY */
    // ----------------------------------------------------------------------------------------------
    public boolean isWifiOn(Context context) {
        WifiManager manager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        return manager.isWifiEnabled();
    }

    public boolean isGsmDataOn(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            return telephonyManager.isDataEnabled();
        } else {
            return (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                    && (telephonyManager.getDataState() != TelephonyManager.DATA_DISCONNECTED);
        }
    }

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

    public boolean hasGsmSignal(Context context) {
        return (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                && (telephonyManager.getDataState() == TelephonyManager.DATA_CONNECTED);
    }

    // isWifiAvailable () {
    //     return THIS.isWifiOn & THIS.hasWifiSignal;
    // }

    // isGsmDataAvailable () {
    //     return THIS.isGsmDataOn & THIS.hasGsmSignal;
    // }

    public boolean isGsmDataAvailable(Context context) {
        return isGsmDataOn(context) && hasGsmSignal(context);
    }

    public boolean isNetAvailable(Context context) {
        // TODO make sure implementation does all checks required in blueprint

        //     return THIS.apstHasPermission (network) &THIS.isWifiAvailable || THIS.isGsmDataAvailable;
        return
                apstHasPermission(Manifest.permission.INTERNET, context)
                        && hasWifiSignal(context)
                        && hasGsmSignal(context);
    }

    // DOMINIK .................................
    public boolean isRoamingEnabled(final Context context) {
        try {
            if (Build.VERSION.SDK_INT < 17)
                return (Settings.System.getInt(context.getContentResolver(), Settings.Secure.DATA_ROAMING, 0) == 1);
            return (Settings.Global.getInt(context.getContentResolver(), Settings.Global.DATA_ROAMING, 0) == 1);
        } catch (Exception ex) {
            return false;
        }
    }

    public boolean isNetworkConnected() {
        ConnectivityManager connMan = (ConnectivityManager) main.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connMan.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }
    // DOMINIK .................................

    public boolean hasSentPasswordRequest() {
        return sendStorage.getPasswordRequestPacketQueued() != null;
    }



    /** DIALOG'S REQUIREMENTS */
    // ----------------------------------------------------------------------------------------------
    // shouldShowReminder () {
    //     return STORAGE.getTimeForReminder != null& STORAGE.getTimeForReminder <= now();
    // }


    /** PACKETS */
    // ----------------------------------------------------------------------------------------------
    // hasPacketsToSend () {
    //     … return true if there is min 1 packet to send in STORAGE;
    // }

    // shouldSendNowAll () {
    //     return STORAGE.getSendNowMode = all;
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    /**
     * Method for checking if application has required permission
     *
     * @param permission permission name if form Manifest.permission.PERMISSION_NAME
     * @param context    application context
     * @return TRUE if given permission is granted, FALSE otherwise
     */
    public boolean apstHasPermission(String permission, Context context) {
        //     … return ANDROID.andrHasPermission (type) … (is implemented);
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

    // isDontAskAgain (permission) {
    //     return STORAGE.getDontAskAgain (permission);
    // }

    // anyDontAskAgain () {
    //     … return true if THIS.isDontAskAgain (p) = true for any p in permissions;
    // }

    public boolean isRodoAccepted() {
        return reqsStorage.getRodoAccepted();
    }

    public boolean isGoogleInstalled() {
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        return
                googleApiAvailability.isGooglePlayServicesAvailable(main)
                        != ConnectionResult.SERVICE_MISSING;
    }

    public boolean isGoogleOn() {
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        if (googleApiAvailability.isGooglePlayServicesAvailable(main) == ConnectionResult.SUCCESS) {
            return true;
        }

        return false;
    }

    // DOMINIK ..........................
    public boolean isGooglePlayServicesAvailable() {
        if (debugSettings.SKIP_GOOGLE_PLAY_SERVICES_CHECK)
            return true;

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        return googleApiAvailability.isGooglePlayServicesAvailable(
                main) == ConnectionResult.SUCCESS;
    }
    // DOMINIK ..........................

    // hasPhoneNo () {
    //     return STORAGE.getPhoneNo != null;
    // }

    // hasFirebase () {
    //     return STORAGE.getFirebaseId != null;
    // }

    // hasPassword () {
    //     return STORAGE.getPassword != null;
    // }


    /** SERVER STATUS */
    // ----------------------------------------------------------------------------------------------
    // setLastServerProblems (problems) {
    //     // … keep var with latest list of server conn  problems - to keep MAIN_SERVICE.checkRequirements from calling INFO.showServerStatus when this list has not changed. Do NOT keep it in STORAGE - this has to be a var to be revised in every LOOP or ACTIVITY.onStart cycle (times when server was lost or moved to sms_only are independentyly kept in STORAGE);
    // }

    // getLastServerProblems () {
    // }


    // SUBTITLE
    // ----------------------------------------------------------------------------------------------
    // isCheckReqsFast () {
    //     return MAIN_SERVICE.getCheckReqsInterval < CONFIG.INTERV_CHECK_REQS_NORM;
    // }
}
