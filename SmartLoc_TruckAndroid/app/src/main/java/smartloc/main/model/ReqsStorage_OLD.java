//package smartloc.main.model;
//
//import com.google.gson.reflect.TypeToken;
//
//import javax.inject.Inject;
//import javax.inject.Singleton;
//
//import androidx.annotation.Nullable;
//import smartloc.globals.components.model.StorageBase;
//import smartloc.globals.components.storageComponents.JsonEntry;
//import smartloc.main.controller.main.Main;
//import smartloc.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.LastNetworkRequestStatus;
//
//
//@Singleton
//public class ReqsStorage_OLD extends StorageBase {
//
//    private static final String LAST_NETWORK_REQUEST_STATUS = "lastNetworkRequestStatus";
//
//    private enum EReqsStorage {
//        FIRST_TIME_ASKING_PERMISSIONS,
//        RODO_AGREEMENT,
//        PHONE_NUMBER,
//        FIREBASE_ID,
//        PASSWORD,
//        EVER_HAD_PASSWORD
//    }
//
//    private final JsonEntry<LastNetworkRequestStatus> lastNetworkRequestStatusData;
//
//
//
//    // CONSTRUCTOR
//    //==============================================================================================
//    @Inject
//    public ReqsStorage_OLD(Main main) {
//        super(main, "REQS_STORAGE");
//
//        lastNetworkRequestStatusData = new JsonEntry<>(
//                LAST_NETWORK_REQUEST_STATUS,
//                getSharedPreferences(),
//                null,
//                new TypeToken<LastNetworkRequestStatus>() {}.getType());
//    }
//
//    // PUBLIC
//    //==============================================================================================
//
//    // SERVER CONNECTION
//
//    // TODO replace or remove OLD VERSION ***********************************************************
//    public LastNetworkRequestStatus getLastNetworkRequestStatus() {
//        return lastNetworkRequestStatusData.get();
//    }
//
//    public void setLastNetworkRequestStatus(LastNetworkRequestStatus lastNetworkRequestStatus) {
//        lastNetworkRequestStatusData.set(lastNetworkRequestStatus);
//    }
//    // ********************************************************************************************
//
//    // setTimeServerLost (time) {
//    // }
//
//    // getTimeServerLost () {
//    // }
//
//    // setTimeServerSmsOnly (time) {
//    // }
//
//    // getTimeServerSmsOnly () {
//    // }
//
//
//    // REQUIREMENTS
//    // ==============================================================================================
//    public boolean isFirsTimeAskingPermissions() {
//        return readBool(EReqsStorage.FIRST_TIME_ASKING_PERMISSIONS, true);
//    }
//
//    public void setFirstTimeAskingPermissions(boolean value) {
//        applyBool(EReqsStorage.FIRST_TIME_ASKING_PERMISSIONS, value);
//    }
//
//    //---------------------------------------------------------------------------------------------
//    public boolean hasEverHadPassword() {
//        return readBool(EReqsStorage.EVER_HAD_PASSWORD, false);
//    }
//
//    public void setEverHadPassword(boolean value) {
//        applyBool(EReqsStorage.EVER_HAD_PASSWORD, value);
//    }
//
//    // isDontAskAgain (permission) {
//    // }
//    // **********************************************************************************************
//
//
//    public void setFirebaseId(String id) {
//        applyString(EReqsStorage.FIREBASE_ID, id);
//    }
//
//    public String getFirebaseId() {
//        return readString(EReqsStorage.FIREBASE_ID);
////        return sharedPrefs.getString(FIREBASE_ID, null);
//    }
//
//    public void setPassword(String password) {
//        applyString(EReqsStorage.PASSWORD, password);
//    }
//
//    @Nullable
//    public String getPassword() {
//        return readString(EReqsStorage.PASSWORD);
//    }
//
//    public void setPhoneNo(String phoneNumber) {
//        applyString(EReqsStorage.PHONE_NUMBER, phoneNumber);
//    }
//
//    @Nullable
//    public String getPhoneNo() {
////        if (debugSettings.USE_FAKE_PHONE_NUMBER)
////            return debugSettings.FAKE_PHONE_NUMBER;
//        return readString(EReqsStorage.PHONE_NUMBER);
//    }
//
//    public void setRodoAccepted(boolean accept) {
//        applyBool(EReqsStorage.RODO_AGREEMENT, accept);
//    }
//
//    public boolean getRodoAccepted() {
//        return readBool(EReqsStorage.RODO_AGREEMENT, false);
//    }
//}
