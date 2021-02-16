package smartloc.main.model;

import com.google.gson.reflect.TypeToken;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.Nullable;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.globals.components.model.StorageBase;
import smartloc.globals.components.storageComponents.JsonEntry;
import smartloc.main.controller.main.Main;
import smartloc.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.LastNetworkRequestStatus;


@Singleton
public class ReqsStorage extends StorageBase {

    private final String TAG = getClass().getSimpleName();

    private static final String LAST_NETWORK_REQUEST_STATUS = "lastNetworkRequestStatus";

    private enum EReqsStorage {
        TIME_SERVER_LOST,
        TIME_SERVER_SMS_ONLY,
        FIREBASE_ID,
        PASSWORD,
        PHONE_NUMBER,
        RODO_AGREEMENT,
        FIRST_TIME_ASKING_PERMISSIONS,
        EVER_HAD_PASSWORD,
    }

    private final JsonEntry<LastNetworkRequestStatus> lastNetworkRequestStatusData;


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public ReqsStorage(Main main) {
        super(main, "REQS_STORAGE");

        lastNetworkRequestStatusData = new JsonEntry<>(
                LAST_NETWORK_REQUEST_STATUS,
                getSharedPreferences(),
                null,
                new TypeToken<LastNetworkRequestStatus>() {
                }.getType());
    }


    /**
     * SERVER ACCESS
     */
    // =============================================================================================
    public void setTimeServerLost(long timeLost) {
        commitLong(EReqsStorage.TIME_SERVER_LOST, timeLost);
    }

    public long getTimeServerLost() {
        return readLong(EReqsStorage.TIME_SERVER_LOST);
    }

    public void setTimeServerSmsOnly(long timeSmsOnly) {
        commitLong(EReqsStorage.TIME_SERVER_SMS_ONLY, timeSmsOnly);
    }

    public long getTimeServerSmsOnly() {
        return readLong(EReqsStorage.TIME_SERVER_SMS_ONLY);
    }


    /**
     * REQUIREMENTS' STORAGE
     */
    // =============================================================================================
     public boolean isDontAskAgain(String permission) {
         throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
     }

    public void setFirebaseId(String id) {
        commitString(EReqsStorage.FIREBASE_ID, id);
    }

    public String getFirebaseId() {
        return readString(EReqsStorage.FIREBASE_ID, null);
    }

    public void setPassword(String password) {
        commitString(EReqsStorage.PASSWORD, password);
    }

    @Nullable
    public String getPassword() {
        return readString(EReqsStorage.PASSWORD);
    }

    public void setPhoneNo(String phoneNumber) {
        commitString(EReqsStorage.PHONE_NUMBER, phoneNumber);
    }

    @Nullable
    public String getPhoneNo() {
//        if (debugSettings.USE_FAKE_PHONE_NUMBER)
//            return debugSettings.FAKE_PHONE_NUMBER;
        return readString(EReqsStorage.PHONE_NUMBER);
    }

    public void setRodoAccepted(boolean accept) {
        commitBool(EReqsStorage.RODO_AGREEMENT, accept);
    }

    public boolean getRodoAccepted() {
        return readBool(EReqsStorage.RODO_AGREEMENT, false);
    }


    /**
     * DOMINIK ...............................
     */
    public boolean isFirsTimeAskingPermissions() {
        return readBool(EReqsStorage.FIRST_TIME_ASKING_PERMISSIONS, true);
    }

    public void setFirstTimeAskingPermissions(boolean value) {
        commitBool(EReqsStorage.FIRST_TIME_ASKING_PERMISSIONS, value);
    }

    public boolean hasEverHadPassword() {
        return readBool(EReqsStorage.EVER_HAD_PASSWORD, false);
    }

    public void setEverHadPassword(boolean value) {
        commitBool(EReqsStorage.EVER_HAD_PASSWORD, value);
    }
    // DOMINIK ...............................


    /**
     * OLD VERSION ...................................
     */
    public LastNetworkRequestStatus getLastNetworkRequestStatus() {
        return lastNetworkRequestStatusData.get();
    }

    public void setLastNetworkRequestStatus(LastNetworkRequestStatus lastNetworkRequestStatus) {
        lastNetworkRequestStatusData.set(lastNetworkRequestStatus);
    }
    // OLD VERSION ...................................
}
