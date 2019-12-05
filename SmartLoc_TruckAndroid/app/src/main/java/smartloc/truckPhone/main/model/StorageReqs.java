package smartloc.truckPhone.main.model;

import android.content.SharedPreferences;
import android.support.annotation.Nullable;
import com.google.gson.reflect.TypeToken;
import smartloc.truckPhone.components.storageComponents.JsonEntry;
import smartloc.truckPhone.components.storageComponents.BaseStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.LastNetworkRequestStatus;


//==================================================================================================
public class StorageReqs extends BaseStorage {

    private static final String LAST_NETWORK_REQUEST_STATUS = "lastNetworkRequestStatus";

    //    private static final String FIRST_RUN = "firstRun";
    private static final String FIRST_TIME_ASKING_PERMISSIONS = "firstTimeAskingPermissions";
    private static final String RODO_AGREEMENT = "rodoAgreement";
    private static final String PHONE_NUMBER = "phoneNumber";
    private static final String FIREBASE_ID = "firebaseInstanceId";
    private static final String PASSWORD = "password";
    private static final String EVER_HAD_PASSWORD = "everHadPassword";

    private JsonEntry<LastNetworkRequestStatus> lastNetworkRequestStatusData;

    // CONSTRUCTOR
    //==============================================================================================
    public StorageReqs(SharedPreferences sharedPrefs) {
        super(sharedPrefs);

        lastNetworkRequestStatusData = new JsonEntry<>(
                LAST_NETWORK_REQUEST_STATUS, sharedPrefs, null, new TypeToken<LastNetworkRequestStatus>() {}.getType());
    }

    // PUBLIC
    //==============================================================================================

    // SERVER CONNECTION
    // ----------------------------------------------------------------------------------------------
    // TODO replace or remove OLD VERSION ***********************************************************
    //----------------------------------------------------------------------------------------------
    public LastNetworkRequestStatus getLastNetworkRequestStatus() {
        return lastNetworkRequestStatusData.get();
    }

    //----------------------------------------------------------------------------------------------
    public void setLastNetworkRequestStatus(LastNetworkRequestStatus lastNetworkRequestStatus) {
        lastNetworkRequestStatusData.set(lastNetworkRequestStatus);
    }
    // ********************************************************************************************

    // setTimeServerLost (time) {
    // }

    // getTimeServerLost () {
    // }

    // setTimeServerSmsOnly (time) {
    // }

    // getTimeServerSmsOnly () {
    // }


    // REQUIREMENTS
    // ----------------------------------------------------------------------------------------------

    // **********************************************************************************************
    // TODO replace or remove OLD VERSION ***********************************************************
    //----------------------------------------------------------------------------------------------
    public boolean isFirsTimeAskingPermissions() {
        return sharedPrefs.getBoolean(FIRST_TIME_ASKING_PERMISSIONS, true);
    }

    //----------------------------------------------------------------------------------------------
    public void setFirstTimeAskingPermissions(boolean value) {
        sharedPrefs.edit().putBoolean(FIRST_TIME_ASKING_PERMISSIONS, value).apply();
    }

    //----------------------------------------------------------------------------------------------
    public boolean hasEverHadPassword() {
        return sharedPrefs.getBoolean(EVER_HAD_PASSWORD, false);
    }

    //----------------------------------------------------------------------------------------------
    public void setEverHadPassword(boolean value) {
        sharedPrefs.edit().putBoolean(EVER_HAD_PASSWORD, value).apply();
    }

    //----------------------------------------------------------------------------------------------
    // getDontAskAgain (permission) {
    // }
    // **********************************************************************************************


    public void setFirebaseId(String id) {
        sharedPrefs.edit().putString(FIREBASE_ID, id).apply();
    }

    public String getFirebaseId() {
        return sharedPrefs.getString(FIREBASE_ID, null);
    }

    public void setPassword(String password) {
        sharedPrefs.edit().putString(PASSWORD, password).apply();
    }

    @Nullable
    public String getPassword() {
        return sharedPrefs.getString(PASSWORD, null);
    }

    public void setPhoneNo(String phoneNumber) {
        sharedPrefs.edit().putString(PHONE_NUMBER, phoneNumber).apply();
    }

    @Nullable
    public String getPhoneNo() {
        return sharedPrefs.getString(PHONE_NUMBER, null);
    }

    public void setRodoAccepted(boolean accept) {
        sharedPrefs.edit().putBoolean(RODO_AGREEMENT, accept).apply();
    }

    public boolean getRodoAccepted() {
        return sharedPrefs.getBoolean(RODO_AGREEMENT, false);
    }
}
