package smartloc.truckPhone.main.model;

import com.google.gson.reflect.TypeToken;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.Nullable;
import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.components.storageComponents.JsonEntry;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.LastNetworkRequestStatus;
import smartloc.truckPhone.utils.debugTools.DebugSettings;


//==================================================================================================
@Singleton
public class ReqsStorage extends StorageBase {

    private static final String LAST_NETWORK_REQUEST_STATUS = "lastNetworkRequestStatus";

    private enum EReqsStorage {
        FIRST_TIME_ASKING_PERMISSIONS,
        RODO_AGREEMENT,
        PHONE_NUMBER,
        FIREBASE_ID,
        PASSWORD,
        EVER_HAD_PASSWORD
    }

    private JsonEntry<LastNetworkRequestStatus> lastNetworkRequestStatusData;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public ReqsStorage(Main main) {
        super(main, "REQS_STORAGE");

        lastNetworkRequestStatusData = new JsonEntry<>(
                LAST_NETWORK_REQUEST_STATUS, 
                getSharedPreferences(),
                null, 
                new TypeToken<LastNetworkRequestStatus>() {}.getType());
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
    // =============================================================================================
    public boolean isFirsTimeAskingPermissions() {
        return readBool(EReqsStorage.FIRST_TIME_ASKING_PERMISSIONS, true);
    }

    //----------------------------------------------------------------------------------------------
    public void setFirstTimeAskingPermissions(boolean value) {
        boolApply(EReqsStorage.FIRST_TIME_ASKING_PERMISSIONS, value);
    }

    //---------------------------------------------------------------------------------------------
    public boolean hasEverHadPassword() {
        return readBool(EReqsStorage.EVER_HAD_PASSWORD, false);
    }

    //----------------------------------------------------------------------------------------------
    public void setEverHadPassword(boolean value) {
        boolApply(EReqsStorage.EVER_HAD_PASSWORD, value);
    }

    //----------------------------------------------------------------------------------------------
    // getDontAskAgain (permission) {
    // }
    // **********************************************************************************************


    //----------------------------------------------------------------------------------------------
    public void setFirebaseId(String id) {
        stringApply(EReqsStorage.FIREBASE_ID, id);
    }

    public String getFirebaseId() {
        return readString(EReqsStorage.FIREBASE_ID);
//        return sharedPrefs.getString(FIREBASE_ID, null);
    }

    //----------------------------------------------------------------------------------------------
    public void setPassword(String password) {
        stringApply(EReqsStorage.PASSWORD, password);
    }

    @Nullable
    public String getPassword() {
        return readString(EReqsStorage.PASSWORD);
    }

    //----------------------------------------------------------------------------------------------
    public void setPhoneNo(String phoneNumber) {
        stringApply(EReqsStorage.PHONE_NUMBER, phoneNumber);
    }

    @Nullable
    public String getPhoneNo() {
        if (DebugSettings.USE_FAKE_PHONE_NUMBER)
            return DebugSettings.FAKE_PHONE_NUMBER;
        return readString(EReqsStorage.PHONE_NUMBER);
    }

    //----------------------------------------------------------------------------------------------
    public void setRodoAccepted(boolean accept) {
        boolApply(EReqsStorage.RODO_AGREEMENT, accept);
    }

    public boolean getRodoAccepted() {
        return readBool(EReqsStorage.RODO_AGREEMENT, false);
    }
}
