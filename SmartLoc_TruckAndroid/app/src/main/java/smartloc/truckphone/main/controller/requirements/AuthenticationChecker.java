package smartloc.truckphone.main.controller.requirements;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawReceiverPush;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.testTools.MyLog;


@Singleton
public class AuthenticationChecker {

    private int msUntilCheckPassword;

    private static final String LOG_TAG = "AuthenticationChecker";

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


    // PUBLIC
    //==============================================================================================
    public void update() {
        msUntilCheckPassword -= config.UPDATE_INTERVAL_MS;

        if (msUntilCheckPassword <= 0) {
            checkPassword();
            msUntilCheckPassword = config.CHECK_PASSWORD_INTERVAL_MS;
        }
    }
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

        // TODO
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

            if (appState.hasSentPasswordRequest())
                return;

            if (!appState.isGoogleOn()) {
                MyLog.e(LOG_TAG, "Can't send Firebase ID because google play services are not available.");
                return;
            }

            if (reqsStorage.getPhoneNo() == null)
                return;

            // TODO 9: why do we keep asking new firebaseId here? How can we detect our id is stale and
            //  only request new one then?

            // TODO 2: show dialog with progress
            //  - czy athentication checker wyświetla / nie wyświetla pasek postępu zależnie
            //  - wyświetlić tylko jesli użytkownik ręcznie uruchomił uzyskanie hasła
            //  - jeśli już ma firebase i hasło - to ma nie wyświetlić progressbaru
            //  - być może dodać dialog że hjasło już jest - zakóńczono - po pobraniu obu - jeśli pzredtem widoczny był progressbar
            //  - wyświetlać za pierwszym otwarciem / po utracie hasła - przy pierwszej próbie authentication checker ? - a przy kolejnych już nie?
            //  - jeśli przyszedł timeout - nie wyświetlać ponownie - rozwiązać to gdy tiemout powoduje że autentykacja jest wywoływana co chwila
            String firebaseId = rawReceiverPush.getCurrentFirebaseInstanceId();

            if (firebaseId == null) {
                MyLog.e(LOG_TAG, "Can't send Firebase ID because it's null.");
                return;
            }

            //Temporary solution for testing purposes
            //Main.getInstance().getScheduler().schedulePasswordRequest(firebaseId);
            MyLog.d(LOG_TAG, "Sent password request.");
        }

        appState.setAuthCheckerWorking(false);
    }
}
