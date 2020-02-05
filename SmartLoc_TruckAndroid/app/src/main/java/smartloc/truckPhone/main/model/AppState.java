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
import android.support.v4.content.ContextCompat;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;

import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.utils.VisibilityChecker;
import smartloc.truckPhone.utils.debugTools.DebugSettings;

public class AppState {


    //     ...follow sheet "app_state" here;
    //     Enum dialogType {Sender_DLG, Server_DLG, Tracking_DLG, ...};
    //     var HashMap<Enum.dialogType, bool> dialogStates;
    //     dialogStates.put (Sender_DLG, true);
    //     dialogStates.put (Server_DLG, true);
    //     dialogStates.put (Tracking_DLG, true);
    //     ...;
    // }


    // CHECK REQUIREMENTS
    // ----------------------------------------------------------------------------------------------
    // checkForServer () {
    //     return THIS.checkForFeature (serverReqs[];
    // }

    // checkForTracking () {
    //     return THIS.checkForFeature (trackingReqs[]);
    // }

    // checkForSending () {
    //     return THIS.checkForFeature (sendingReqs[]);
    // }

    // checkForAuth () {
    //     return THIS.checkForFeature (authReqs[]);
    // }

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
    // private checkRequirement (name) {
    //     switch (name)
    //         return ... result of the requirement checking method;
    // }

    // ----------------------------------------------------------------------------------------------
    // isCheckReqsFast () {
    //     return MAIN_SERVICE.getCheckReqsInterval < CONFIG.INTERV_CHECK_REQS_NORM;
    // }


    // REQUIREMENTS
    // ---------------------------------------------------------------------------------------------

    /**
     * Method for checking if application has required permission
     *
     * @param permission permission name if form Manifest.permission.PERMISSION_NAME
     * @param context application context
     * @return TRUE if given permission is granted, FALSE otherwise
     */
    public static boolean apstHasPermission (String permission, Context context) {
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

    //public static boolean isDontAskAgain (String permission, Context context) {
    //     return StorageMain.getDontAskAgain (permission);
    // }

    // anyDontAskAgain () {
    //     ... return true if THIS.isDontAskAgain (p) = true for any p in permissions;
    // }

    public boolean isRodoAccepted() {
        return Main.getInstance().getStorageReqs().getRodoAccepted();
    }

    public static boolean isGoogleInstalled () {
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        if (googleApiAvailability.isGooglePlayServicesAvailable(Main.getInstance()) == ConnectionResult.SERVICE_MISSING) {
            return false;
        }

        return true;
    }

    public static boolean isGoogleOn () {
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        if (googleApiAvailability.isGooglePlayServicesAvailable(Main.getInstance()) == ConnectionResult.SUCCESS) {
            return true;
        }

        return false;
    }

    //----------------------------------------------------------------------------------------------
    public static boolean isGooglePlayServicesAvailable() {
        if (DebugSettings.SKIP_GOOGLE_PLAY_SERVICES_CHECK)
            return true;

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        return googleApiAvailability.isGooglePlayServicesAvailable(Main.getInstance()) == ConnectionResult.SUCCESS;
    }

    // hasPhoneNo () {
    //     return StorageMain.getPhoneNo != null;
    // }

    // hasFirebase () {
    //     return StorageMain.getFirebaseId != null;
    // }

    // hasPassword () {
    //     return StorageMain.getPassword != null;
    // }


    // DIALOG'S REQUIREMENTS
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

    // shouldShowReminder () {
    //     return StorageMain.getTimeForReminder != null& StorageMain.getTimeForReminder <= now();
    // }


    // SERVER STATUS
    // ----------------------------------------------------------------------------------------------
    // getServerStatus () {
    //     problems[] = THIS.checkForSending;
    //     return THIS.defServerStatus (problems);
    // }

    // isServerLongOut () {
    //     return StorageMain.getTimeServerLost > Config.SERVER_LOST_LONG_MS;
    // }

    // setLastServerProblems (problems) {
    //     // ... keep var with latest list of server conn  problems - to keep MAIN_SERVICE.checkRequirements from calling INFO.showServerStatus when this list has not changed. Do NOT keep it in StorageMain - this has to be a var to be revised in every LOOP or ACTIVITY.onStart cycle (times when server was lost or moved to sms_only are independentyly kept in StorageMain);
    // }

    // getLastServerProblems () {
    // }

    // defServerStatus (problems[]) {
    //     if (... all checkpoints WWW good ...)
    //         return Enum.SERV_STATUS.HTTP_OK;
    //     else if (... all checkpoints SMS good ...)
    //         return Enum.SERV_STATUS.SMS_OK;
    //     else
    //         return Enum.SERV_STATUS.OUT;
    // }


    // WHAT IS VISIBLE ON TOP
    // ----------------------------------------------------------------------------------------------

    /**
     * Method for checking if application is on the first plan
     *
     * @return TRUE if app is visible, FALSE otherwise
     */
    public static boolean isAppVisible () {
        return VisibilityChecker.isAppVisible();
    }

    /**
     * Method for checking is Messages Activity is visible
     *
     * @return TRUE if activity is visible, FALSE otherwise
     */
    public static boolean isMsgsVisible () {
        return VisibilityChecker.isMessageActivityVisible();
    }

    /**
     * Method for checking if Main Activity is visible
     *
     * @return TRUE if activity is visible, FALSE otherwise
     */
    public static boolean isMainActvVisible () {
        return VisibilityChecker.isMainActivityVisible();
    }

    /**
     * Method for checking if Current Order Activity is visible
     *
     * @return TRUE if activity is visible, FALSE otherwise
     */
    public static boolean isCurrentOrderVisible() {
        return VisibilityChecker.isCurrentOrderActivityVisible();
    }

    /**
     * Method for checking if Quick Messages Activity is visible
     *
     * @return TRUE if activity is visible, FALSE otherwise
     */
    public static boolean isQuickMsgsVisible() {
        return VisibilityChecker.isQuickMessagesActivityVisible();
    }

    // isOrdVisible (ord) {
    // }

    /**
     * Method for checking if All Orders Activity is visible
     *
     * @return TRUE if activity is visible, FALSE otherwise
     */
    public static boolean isAllOrdersVisible () {
        return VisibilityChecker.isAllOrdersActivityVisible();
    }

    // isWholeOrdVisible () {
    //     ... say whether the whole model fits on the screen (no part is invisible);
    // }

    // hasStatusIcon (type) {
    //     ... return ANDROID.andrHasStatusIcon (type) ...;
    // }

    // hasNotification (type) {
    //     ... return ANDROID.andrHasNotification (type) ...;
    // }

    // isAuthStatusShowing () {
    //     ... is dialog dlgInfoAuthStatus visible;
    // }


    // MESSAGES, ORDERS, GEOFENCING
    // ----------------------------------------------------------------------------------------------
    // hasNewOrder () {
    // }

    // hasNewMsg () {
    // }

    // isOrderUnderWay () {
    //     return now() fits in StorageMain.getOrdersTimeSpan;
    // }

    // hasOrdBeenRead (ord) {
    //     return StorageMain.getOrderHasBeenRead (ord);
    // }

    // hasGeofencAny () {
    //     return StorageMain.getGeofencingAll != empty;
    // }

    // hasGeofencPoint (geof) {
    //     return StorageMain.getGeofencingAll.contains(geof);
    // }


    // TRACKING
    // ----------------------------------------------------------------------------------------------

    /**
     * Method for checking GPS status
     *
     * @param context application context
     * @return GPS status
     */
    public static boolean isGpsOn (Context context) {
        LocationManager manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);

        return manager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

     public boolean isTrackingOn () {
         return Main.getInstance().getStorageTrack().getTrackingEnabled();
     }

    // isFastTracking () {
    //     return StorageMain.getTimeFastTracking > now() || StorageMain.getGeofencClose = true ||StorageMain.getWaitingForFreshLoc = true;
    // }


    // CONNECTIVITY
    // ---------------------------------------------------------------------------------------------

    /**
     * This method checks if WIFI is on (can be connected or not)
     * @param context application context
     * @return TRUE if wifi is on, FALSE otherwise
     */
    public static boolean isWifiOn (Context context) {
        WifiManager manager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        if (manager.isWifiEnabled())
            return true;

        return false;
    }

    /**
     * This method checks if device is connected to any network via WIFI
     *
     * @param context application context
     * @return
     */
    public static boolean haWifiSignal(Context context) {
        WifiManager manager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);

        if (isWifiOn(context)) {
            WifiInfo info = manager.getConnectionInfo();

            // info might be null
            if (info != null) {
                if (info.getNetworkId() == -1)
                    return false;  // wi-fi is on, but no connection established
                else
                    return true;  // wi-fi is on and connection is established
            }
            return false;  // in case if WifiInfo cannot be obtained
        }

        return false;  // wi-fi is off so there is no connection
    }

    /**
     * Method for checking if GSM is on
     *
     * @param context application context
     * @return TRUE if GSM data is on, FALSE otherwise
     */
    public static boolean isGsmDataOn(Context context) {
        TelephonyManager tmanager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);

        if (Build.VERSION.SDK_INT >= 26) {
            return tmanager.isDataEnabled();
        } else {
            return (tmanager.getSimState() == TelephonyManager.SIM_STATE_READY) && (tmanager.getDataState() != TelephonyManager.DATA_DISCONNECTED);
        }
    }

    /**
     * Method for checking if GSM is connected
     *
     * @param context application context
     * @return TRUE if there is an active connection, FALSE otherwise
     */
    public static boolean hasGsmSignal (Context context) {
        TelephonyManager manager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);

        return manager.getDataState() == TelephonyManager.SIM_STATE_READY && manager.getDataState() == TelephonyManager.DATA_CONNECTED;
    }

    /**
     * Method for checking if GSM is on and has active connection
     *
     * @param context application context
     * @return TRUE if GSM is enabled and has active connection, FALSE otherwise
     */
    public static boolean isGsmDataAvailable (Context context) {
        return isGsmDataOn(context) && hasGsmSignal(context);
    }

    /**
     * Method for checking if device is connected to the network
     * 
     * @param context application context
     * @return TRUE if there is a network connection, FALSE otherwise
     */
    public static boolean isNetAvailable (Context context) {
        if (apstHasPermission(Manifest.permission.INTERNET, context) && haWifiSignal(context) && hasGsmSignal(context))
            return true;

        return false;
        //if (apstHasPermission(Manifest.permission.INTERNET, context)) {
    //     return THIS.apstHasPermission (network) &THIS.isWifiAvailable || THIS.isGsmDataAvailable;
    }
    //----------------------------------------------------------------------------------------------

    /**
     * Method for checking if device is connected to any network
     * @return TRUE if device is connected, FALSE otherwise
     */
    public static boolean isNetworkConnected() {
        ConnectivityManager connMan = (ConnectivityManager) Main.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connMan.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }


    // PACKETS
    // ----------------------------------------------------------------------------------------------
    // hasPacketsToSend () {
    //     ... return true if there is min 1 packet to send in StorageMain;
    // }

    // shouldSendNowAll () {
    //     return StorageMain.getSendNowMode = all;
    // }
}
