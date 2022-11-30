package smartloc.truckphone.main.controller.requirements;

import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;

import java.util.Objects;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawReceiverPush;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.testTools.MyLog;


@Singleton
public class AuthenticationChecker {

    private int msUntilCheckPassword;

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private final Config config;
    private final AppState appState;
    private final RawReceiverPush rawReceiverPush;
    private final SendStorage sendStorage;
    private final ReqsStorage reqsStorage;

    // TODO 0: presentation - finish, test AuthenticationChecker

    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public AuthenticationChecker(
            @NonNull Config config,
            @NonNull AppState appState,
            @NonNull RawReceiverPush rawReceiverPush,
            @NonNull SendStorage sendStorage,
            @NonNull ReqsStorage reqsStorage) {

        this.config = config;
        this.appState = appState;
        this.rawReceiverPush = rawReceiverPush;
        this.sendStorage = sendStorage;
        this.reqsStorage = reqsStorage;
    }

    // GET FIREBASE TOKEN
    //==============================================================================================
    public void requestFirebaseToken() {
        appState.setAuthCheckerWorking(true);
        FirebaseInstanceId
                .getInstance()
                .getInstanceId()
                .addOnCompleteListener(rawReceiverPush::firebaseNewTokenListener);
    }

    public void setNewFirebaseId(Task<InstanceIdResult> task) {
        String token = null;
        try {
            token = Objects.requireNonNull(task.getResult()).getToken();
        } catch (Exception e) {
            // no op
        }
        setNewFirebaseId(token);
    }

    public void setNewFirebaseId(String newToken) {
        String oldToken = reqsStorage.getFirebaseId();
        if (!isFirebaseIdNew(newToken, oldToken))
            return;

        reqsStorage.setFirebaseId(newToken);
        Log.d(TAG, "New Instance ID token: " + newToken);
        Log.d(TAG, "FIREBASE INSTANCE ID FROM SHARED PREFERENCES: " + reqsStorage.getFirebaseId());

        Main.getMainContext().appGraph.appState().setAuthCheckerWorking(false);
    }

    private boolean isFirebaseIdNew(String newToken, String oldToken) {
        if (newToken == null)
            return false;
        if (oldToken == null)
            return true;
        return oldToken.equals(newToken);
    }

    // GET SERVER PASSWORD
    //==============================================================================================
    public void requestServerPassword() {
        // TU PRZERWAŁEM
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
    }


    // PUBLIC
    //==============================================================================================
//    public void update() {
//        msUntilCheckPassword -= config.UPDATE_INTERVAL_MS;
//
//        if (msUntilCheckPassword <= 0) {
//            checkPassword();
//            msUntilCheckPassword = config.CHECK_PASSWORD_INTERVAL_MS;
//        }
//    }
//
//    //    public Packet getPasswordRequestPacket() {
//
//        Set<Packet> packetsToSend = sendStorage.getPacketsToSend();
//
//        for (Packet packet : packetsToSend) {
//            if (packet.getEPacketTypeToServer() == EPacketTypeToServer.ACTIVATE)
//                return packet;
//        }
//
//        return null;
//    }


    // PRIVATE
    //==============================================================================================
    private void checkPassword() {

        // TODO 0: presentation
        //  - control DialogFrag_ProgressAuth to show progress - getting password, getting Firebase
        //  - preferably do it with LiveData - the the app may not be showing at the moment since
        //    AuthenticationChecker is triggered only by MainLoop from background thread.

        appState.setAuthCheckerWorking(true);

//        // Password request msg includes current position. If it is still not available
//        // then wait until it is. (It may be unavailable when the user has not yet accepted
//        // permissions necessary for the app).
//        if (!Main.getInstance().getLocTracker().hasLocation())
//            return;

        if (reqsStorage.getPassword() == null) {

            if (reqsStorage.getPhoneNo() == null)
                return;

            if (appState.hasSentPasswordRequest())
                return;

            if (!appState.isGoogleOn()) {
                MyLog.e(TAG, "Can't send Firebase ID because google play services are not available.");
                return;
            }

            // TODO 9: why do we keep asking new firebaseId here? How can we detect our id is stale and
            //  only request new one then?

            // TODO 2: show dialog with progress
            //  - czy athentication checker wyświetla / nie wyświetla pasek postępu zależnie
            //  - wyświetlić tylko jesli użytkownik ręcznie uruchomił uzyskanie hasła
            //  - jeśli już ma firebase i hasło - to ma nie wyświetlić progressbaru
            //  - być może dodać dialog że hjasło już jest - zakóńczono - po pobraniu obu - jeśli pzredtem widoczny był progressbar
            //  - wyświetlać za pierwszym otwarciem / po utracie hasła - przy pierwszej próbie authentication checker ? - a przy kolejnych już nie?
            //  - jeśli przyszedł timeout - nie wyświetlać ponownie - rozwiązać to gdy tiemout powoduje że autentykacja jest wywoływana co chwila
//            rawReceiverPush.getCurrentFirebaseInstanceId();
            requestFirebaseToken();
            String firebaseId = reqsStorage.getFirebaseId();

            if (firebaseId == null) {
                MyLog.e(TAG, "Can't send Firebase ID because it's null.");
                return;
            }

            //Temporary solution for testing purposes
            //Main.getInstance().getScheduler().schedulePasswordRequest(firebaseId);
            MyLog.d(TAG, "Sent password request.");
        }

        appState.setAuthCheckerWorking(false);
    }
}
