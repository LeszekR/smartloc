package smartloc.truckphone.main.model;

import com.google.gson.reflect.TypeToken;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.Nullable;
import smartloc.truckphone.globals.components.model.JsonEntry;
import smartloc.truckphone.globals.components.model.StorageBase;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.requirements.EServerErr;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.LastNetworkRequestStatus;



@Singleton
public class ReqsStorage extends StorageBase {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private static final String LAST_NETWORK_REQUEST_STATUS = "lastNetworkRequestStatus";

    private enum EReqsStorage {
        TIME_SERVER_LOST,
        SERVER_SMS_GOOD,
        LAST_SERVER_PROBLEM_SET,
        LAST_SERVER_ERROR,
        FIREBASE_ID,
        PASSWORD,
        DIALOG_ID,
        DIALOG_QUEUE,
        REMINDERS,
        PHONE_NUMBER,
        PHONE_COUNTRY_NAME,
        RODO_AGREEMENT,
        DEBUG_NO_PROBLEMS,
        FIRST_TIME_ASKING_PERMISSIONS,
        EVER_HAD_PASSWORD,
        ASK_TRACKING_MESSAGE_FIX_PROBLEMS,
        ASK_TRACKING_MESSAGE_ALL_FIXED,
        ASK_TRACKING_SHOW_CANCEL_BUTTON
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
    private final long SERVER_AVAILABLE = Long.MAX_VALUE;

    public void setTimeServerLost(@Nullable Long timeLost) {
        commitLong(EReqsStorage.TIME_SERVER_LOST, timeLost == null ? SERVER_AVAILABLE : timeLost);
    }

    @Nullable
    public Long getTimeServerLost() {
        long timeLost = readLong(EReqsStorage.TIME_SERVER_LOST, SERVER_AVAILABLE);
        return timeLost == SERVER_AVAILABLE ? null : timeLost;
    }

    public void setServerSmsGood(boolean smsGood) {
        commitBool(EReqsStorage.SERVER_SMS_GOOD, smsGood);
    }

    public boolean isServerSmsGood() {
        return readBool(EReqsStorage.SERVER_SMS_GOOD, true);
    }

    public void setLastServerErr(@Nullable EServerErr serverErr) {
        commitString(EReqsStorage.LAST_SERVER_ERROR, serverErr == null ? null : serverErr.name());
    }

    @Nullable
    public EServerErr getLastServerErr() {
        String serverErr = readString(EReqsStorage.LAST_SERVER_ERROR, null);
        return serverErr == null ? null : EServerErr.valueOf(serverErr);
    }

    public void setLastServerProblems(List<EProblem> EProblemList) {
        Set<String> problemsSet = new HashSet<>();
        for (EProblem problem : EProblemList)
            problemsSet.add(problem.name());
        commitStringSet(EReqsStorage.LAST_SERVER_PROBLEM_SET, problemsSet);
    }

    public HashSet<String> getLastServerProblems() {
        return (HashSet<String>) readStringSet(EReqsStorage.LAST_SERVER_PROBLEM_SET, null);
    }


    /**
     * REQUIREMENTS' STORAGE
     */
    // =============================================================================================
    public void setPermissionDenied(String permission, boolean shouldShow) {
        commitBool(makeShouldShowRationaleId(permission), shouldShow);
    }

    public boolean isPermissionDenied(String permission) {
        return readBool(makeShouldShowRationaleId(permission), false);
    }

    private String makeShouldShowRationaleId(String permission) {
        return "shouldShowRationale_" + permission;
    }

    // ...........................................................
    public void setFirebaseId(String id) {
        commitString(EReqsStorage.FIREBASE_ID, id);
    }

    public String getFirebaseId() {
        return readString(EReqsStorage.FIREBASE_ID, null);
    }

    public boolean hasFirebaseInStorage() {
        return hasEntry(EReqsStorage.FIREBASE_ID);
    }

    // ...........................................................
    public void setPassword(String password) {
        commitString(EReqsStorage.PASSWORD, password);
    }

    @Nullable
    public String getPassword() {
        return readString(EReqsStorage.PASSWORD, null);
    }

    // ...........................................................
    public void setDialogId(@Nullable String dialogId) {
        commitString(EReqsStorage.DIALOG_ID, dialogId);
    }

    @Nullable
    public String getDialogId() {
        return readString(EReqsStorage.DIALOG_ID, null);
    }

    // ...........................................................
    public void setDialogQueue(@Nullable String dialogQueueStr) {
        commitString(EReqsStorage.DIALOG_QUEUE, dialogQueueStr);
    }

    @Nullable
    public String getDialogQueue() {
        return readString(EReqsStorage.DIALOG_QUEUE, null);
    }

    // ...........................................................
    public void setReminders(@Nullable String remindersStr) {
        commitString(EReqsStorage.REMINDERS, remindersStr);
    }

    @Nullable
    public String getReminders() {
        return readString(EReqsStorage.REMINDERS, null);
    }

    // ...........................................................
    public boolean hasPasswordInStorage() {
        return hasEntry(EReqsStorage.PASSWORD);
    }

    public void setPhoneNo(@Nullable String phoneNumber) {
        commitString(EReqsStorage.PHONE_NUMBER, phoneNumber);
    }

    @Nullable
    public String getPhoneNo() {
//        if (debugSettings.USE_FAKE_PHONE_NUMBER)
//            return debugSettings.FAKE_PHONE_NUMBER;
        return readString(EReqsStorage.PHONE_NUMBER, null);
//        String phoneNo = readString(EReqsStorage.PHONE_NUMBER, null);
//        boolean noPhone =  phoneNo == null || phoneNo.equals("");
//        return noPhone ? null : phoneNo;
    }

    public void setPhoneCountryName(@Nullable String countryCode) {
        commitString(EReqsStorage.PHONE_COUNTRY_NAME, countryCode);
    }

    @Nullable
    public String getPhoneCountryName() {
//        if (debugSettings.USE_FAKE_PHONE_NUMBER)
//            return debugSettings.FAKE_PHONE_NUMBER;
        return readString(EReqsStorage.PHONE_COUNTRY_NAME, null);
    }

    public void setRodoAccepted(boolean accept) {
        commitBool(EReqsStorage.RODO_AGREEMENT, accept);
    }

    public boolean isRodoAccepted() {
        return readBool(EReqsStorage.RODO_AGREEMENT, false);
    }

    public boolean hasRodoInStorage() {
        return hasEntry(EReqsStorage.RODO_AGREEMENT);
    }

    /**
     * This must ONLY be used for testing dialogs that must not show on back-kill-restore flow
     * NEVER use it for anything else, it MUST be reset to false immediately after read of last state.
     */
    public void setNoProblems(boolean noProblems) {
        commitBool(EReqsStorage.DEBUG_NO_PROBLEMS, noProblems);
    }

    public boolean isNoProblems() {
        return readBool(EReqsStorage.DEBUG_NO_PROBLEMS, false);
    }


    /**
     * LOC-TRACKER PROBLEMS DIALOG
     */
    // =============================================================================================
    public void saveAskTrackingMsgId_FixProblems(int messageId) {
        commitInt(EReqsStorage.ASK_TRACKING_MESSAGE_FIX_PROBLEMS, messageId);
    }

    public int readAskTrackingMsgId_FixProblems() {
        return readInt(EReqsStorage.ASK_TRACKING_MESSAGE_FIX_PROBLEMS, 0);
    }

    public void saveAskTrackingMsgId_AllFixed(@Nullable Integer messageId) {
        if (messageId == null)
            messageId = -1;
        commitInt(EReqsStorage.ASK_TRACKING_MESSAGE_ALL_FIXED, messageId);
    }

    @Nullable
    public Integer readAskTrackingMsgId_AllFixed() {
        int messageId = readInt(EReqsStorage.ASK_TRACKING_MESSAGE_ALL_FIXED, 0);
        return messageId == -1 ? null : messageId;
    }

    public void saveAskTrackingShowCancel(boolean showCancelButton) {
        commitBool(EReqsStorage.ASK_TRACKING_SHOW_CANCEL_BUTTON, showCancelButton);
    }

    public boolean isAskTrackingCancelButton() {
        return readBool(EReqsStorage.ASK_TRACKING_SHOW_CANCEL_BUTTON, false);
    }


    /**
     * DOMINIK ...............................
     */
    public boolean isFirstTimeAskingPermissions() {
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
