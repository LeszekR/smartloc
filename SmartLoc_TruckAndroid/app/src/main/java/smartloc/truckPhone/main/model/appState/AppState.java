package smartloc.truckPhone.main.model.appState;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.utils.debugTools.DebugSettings;

public class AppState {

    // // (marker for Excel filter only) {
    //     ...follow sheet "app_state" here;
    //     Enum dialogType {Sender_DLG, Server_DLG, Tracking_DLG, …};
    //     var HashMap<Enum.dialogType, bool> dialogStates;
    //     dialogStates.put (Sender_DLG, true);
    //     dialogStates.put (Server_DLG, true);
    //     dialogStates.put (Tracking_DLG, true);
    //     …;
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
    //         return … result of the requirement checking method;
    // }

    // ----------------------------------------------------------------------------------------------
    // isCheckReqsFast () {
    //     return MAIN_SERVICE.getCheckReqsInterval < CONFIG.INTERV_CHECK_REQS_NORM;
    // }


    // REQUIREMENTS
    // ----------------------------------------------------------------------------------------------
    // apstHasPermission (name) {
    //     … return ANDROID.andrHasPermission (type) … (is implemented);
    // }

    // isDontAskAgain (permission) {
    //     return STORAGE.getDontAskAgain (permission);
    // }

    // anyDontAskAgain () {
    //     … return true if THIS.isDontAskAgain (p) = true for any p in permissions;
    // }

    // isRodoAccepted () {
    //     return STORAGE.getRodoAccepted;
    // }

    // isGoogleInstalled () {
    //     … return (… GoogleServices is installed ? true : false);
    // }

    // isGoogleOn () {
    //     … return (… GoogleServices is on ? true : false);
    // }

    //----------------------------------------------------------------------------------------------
    public static boolean isGooglePlayServicesAvailable() {
        if (DebugSettings.SKIP_GOOGLE_PLAY_SERVICES_CHECK)
            return true;

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        return googleApiAvailability.isGooglePlayServicesAvailable(Main.getInstance()) == ConnectionResult.SUCCESS;
    }

    // hasPhoneNo () {
    //     return STORAGE.getPhoneNo != null;
    // }

    // hasFirebase () {
    //     return STORAGE.getFirebaseId != null;
    // }

    // hasPassword () {
    //     return STORAGE.getPassword != null;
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
    //     return STORAGE.getTimeForReminder != null& STORAGE.getTimeForReminder <= now();
    // }


    // SERVER STATUS
    // ----------------------------------------------------------------------------------------------
    // getServerStatus () {
    //     problems[] = THIS.checkForSending;
    //     return THIS.defServerStatus (problems);
    // }

    // isServerLongOut () {
    //     return STORAGE.getTimeServerLost > Config.SERVER_LOST_LONG_MS;
    // }

    // setLastServerProblems (problems) {
    //     // … keep var with latest list of server conn  problems - to keep MAIN_SERVICE.checkRequirements from calling INFO.showServerStatus when this list has not changed. Do NOT keep it in STORAGE - this has to be a var to be revised in every LOOP or ACTIVITY.onStart cycle (times when server was lost or moved to sms_only are independentyly kept in STORAGE);
    // }

    // getLastServerProblems () {
    // }

    // defServerStatus (problems[]) {
    //     if (… all checkpoints WWW good …)
    //         return Enum.SERV_STATUS.HTTP_OK;
    //     else if (… all checkpoints SMS good …)
    //         return Enum.SERV_STATUS.SMS_OK;
    //     else
    //         return Enum.SERV_STATUS.OUT;
    // }


    // WHAT IS VISIBLE ON TOP
    // ----------------------------------------------------------------------------------------------
    // isAppVisible () {
    // }

    // isMsgsVisible () {
    // }

    // isMainActvVisible () {
    // }

    // isOrdVisible (ord) {
    // }

    // isAllOrdersVisible () {
    // }

    // isWholeOrdVisible () {
    //     … say whether the whole model fits on the screen (no part is invisible);
    // }

    // hasStatusIcon (type) {
    //     … return ANDROID.andrHasStatusIcon (type) …;
    // }

    // hasNotification (type) {
    //     … return ANDROID.andrHasNotification (type) …;
    // }

    // isAuthStatusShowing () {
    //     … is dialog dlgInfoAuthStatus visible;
    // }


    // MESSAGES, ORDERS, GEOFENCING POINTS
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


    // TRACKING
    // ----------------------------------------------------------------------------------------------
    // isGpsOn () {
    // }

    // isTrackingOn () {
    //     return STORAGE.getTrackingEnabled;
    // }

    // isFastTracking () {
    //     return STORAGE.getTimeFastTracking > now() || STORAGE.getGeofencClose = true ||STORAGE.getWaitingForFreshLoc = true;
    // }


    // CONNECTIVITY
    // ----------------------------------------------------------------------------------------------
    // isWifiOn () {
    // }

    // isGsmDataOn () {
    // }

    // hasWifiSignal () {
    // }

    // hasGsmSignal () {
    // }

    // isWifiAvailable () {
    //     return THIS.isWifiOn & THIS.hasWifiSignal;
    // }

    // isGsmDataAvailable () {
    //     return THIS.isGsmDataOn & THIS.hasGsmSignal;
    // }

    // isNetAvailable () {
    //     return THIS.apstHasPermission (network) &THIS.isWifiAvailable || THIS.isGsmDataAvailable;
    // }
    //----------------------------------------------------------------------------------------------
    public static boolean isNetworkConnected() {
        ConnectivityManager connMan = (ConnectivityManager) Main.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connMan.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }


    // PACKETS
    // ----------------------------------------------------------------------------------------------
    // hasPacketsToSend () {
    //     … return true if there is min 1 packet to send in STORAGE;
    // }

    // shouldSendNowAll () {
    //     return STORAGE.getSendNowMode = all;
    // }
}
