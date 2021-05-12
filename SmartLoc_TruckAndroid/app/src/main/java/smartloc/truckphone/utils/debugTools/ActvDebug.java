package smartloc.truckphone.utils.debugTools;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.iid.FirebaseInstanceId;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.Nullable;
import dagger.Lazy;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.messages.model.TextMessage;
import smartloc.truckphone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckphone.features.orders.model.Order;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.globals.components.problemList.ProblemArr;
import smartloc.truckphone.globals.utils.UtilStatic;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerUtil;
import smartloc.truckphone.R;
import smartloc.truckphone.trySome.HttpsTester;

import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.HTTP_CONN_TIMEOUT;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.HTTP_SERV_NOT_FOUND;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.ORDER_ON_TRACKING_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PASSWORD_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_LOC_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_NET_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_SMS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PHONE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.RODO_DENIED;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_ACTIVATE_WINDOW_EXPIRED;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_INTERNAL_ERR;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_PASSWORD_REJECT;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_PHONE_UNKNOWN_TO_SERVER;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SIGNAL_LOST;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SWITCH_TO_GPS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.TRACKING_OFF;


@Singleton
public class ActvDebug extends BaseActivity {

    private static final String LOG_TAG = "ActvDebug";

    @Inject protected AppState appState;
    @Inject protected ReqsStorage reqsStorage;
    @Inject protected SendStorage sendStorage;
    @Inject protected OrdersStorage ordersStorage;
    @Inject protected MessagesStorage messagesStorage;
    @Inject protected PacketToServerUtil packetToServerUtil;
    @Inject protected SchedulerMailbox schedulerMailbox;
    @Inject protected LocTracker locTracker;
    @Inject protected PositionFactory positionFactory;
    @Inject protected ServerCommandExecutor serverCommandExecutor;
    @Inject protected UtilsTime utilsTime;
    @Inject protected Dialogs dialogs;
    // TODO create Dagger Module providing Lazy<HttpsTester>
    @Inject Lazy<HttpsTester> httpsTesterLazy;


    // BASE ACTIVITY
    //==============================================================================================
    @Override
    protected int getLayoutID() {
        return R.layout.dbg_debug_activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main) getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstanceState);

        // TODO remove this line as soon as Info is actually used in any class - this line
        //  only creates Info for ActvDebug not to crash on locTrackerStart()
        //  This is due to circular deps between info and several other classes which are only
        //  set in Info constructor - possibly better solution is possibles?
        Main.getMainContext().appGraph.info();

        MyLog.v(LOG_TAG, "ActvDebug created.");
    }


    // PUBLIC
    //==============================================================================================
    public void buttonClearRodoOnClick(View view) {
        reqsStorage.setRodoAccepted(false);
    }

    public void buttonHttpsTestOnClick(View view) {
        Toast.makeText(this, "Testuję HTTPS", Toast.LENGTH_SHORT).show();
        httpsTesterLazy.get().execute();
    }


    // DIALOGS
    // ============================================================================================
    public void buttonRestoreAfterKill(View view) {
        dialogs.askPhoneNo();
        dialogs.locTrackerStart();
        dialogs.cantCopyFromUnreadOrd();
        dialogs.infoZeroCurrOrders();
    }

    public void buttonAskReminders(View view) {
        dialogs.askReminders(makeProblemArr(
                RODO_DENIED,
                PHONE_MISSING,
                PASSWORD_MISSING,
                SIGNAL_LOST,
                SERV_PHONE_UNKNOWN_TO_SERVER,
                SERV_ACTIVATE_WINDOW_EXPIRED,
                SERV_PASSWORD_REJECT,
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                HTTP_CONN_TIMEOUT,
                HTTP_SERV_NOT_FOUND,
                SERV_INTERNAL_ERR,
                GOOGLE_MISSING,
                GOOGLE_OFF,
                PERMISSION_SMS_OFF
        ));
    }

        public void buttonAskDoNotExitClick(View view) {
        dialogs.askDoNotExit();
    }

    public void buttonEnableCameraClick(View view) {
        dialogs.askEnableCamera(makeProblemArr(
                EProblem.PERMISSION_CAMERA_OFF,
                EProblem.PERMISSION_FILES_OFF)
        );
    }

    public void buttonEnableAuthClickHasFireb(View view) {
        dialogs.askEnableAuth(makeProblemArr(
                EProblem.PASSWORD_MISSING)
        );
    }

    public void buttonEnableAuthClickNoFireb(View view) {
        dialogs.askEnableAuth(makeProblemArr(
                EProblem.FIREBASE_MISSING,
                EProblem.PASSWORD_MISSING)
        );
    }

    public void buttonAskEnableGallery(View view) {
        dialogs.askEnableGallery(makeProblemArr(
                EProblem.PERMISSION_FILES_OFF)
        );
    }

    public void buttonAskEnableNetworkClick(View view) {
        dialogs.askEnableNetwork(makeProblemArr(
                EProblem.PERMISSION_NET_OFF,
                EProblem.NETWORK_OFF)
        );
    }

    public void buttonEnableTrackingClick(View view) {
        DebugSettings.NO_PROBLEMS = true;
        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_you_have_order,
                R.string.dialog_enable_tracking_all_fixed,
                null);
        DebugSettings.NO_PROBLEMS = false;

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_you_have_order,
                R.string.dialog_enable_tracking_all_fixed,
                makeProblemArr(
                        PERMISSION_LOC_OFF,
                        RODO_DENIED,
                        NETWORK_OFF,
                        SIGNAL_LOST,
                        ORDER_ON_TRACKING_OFF,
                        TRACKING_OFF,
                        GPS_OFF,
                        SWITCH_TO_GPS
                ));

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_wont_start_until_fix,
                R.string.dialog_enable_tracking_all_fixed,
                makeProblemArr(
                        PERMISSION_LOC_OFF,
                        RODO_DENIED,
                        ORDER_ON_TRACKING_OFF,
                        TRACKING_OFF,
                        GPS_OFF
                ));

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_smartloc_needs_location,
                R.string.dialog_enable_tracking_all_fixed,
                makeProblemArr(
                        PERMISSION_LOC_OFF,
                        RODO_DENIED,
                        NETWORK_OFF,
                        SWITCH_TO_GPS
                ));

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_on_but_doesnt_work,
                R.string.dialog_enable_tracking_all_fixed,
                makeProblemArr(
                        TRACKING_OFF,
                        GPS_OFF,
                        SWITCH_TO_GPS
                ));
    }

    public void buttonEnableTrackingHasStopClick(View view) {

        dialogs.askEnableTracking(
                false,
                R.string.dialog_enable_tracking_you_have_order,
                R.string.dialog_enable_tracking_all_fixed,
                makeProblemArr(
//                        PERMISSION_LOC_OFF,
//                        RODO_DENIED,
//                        NETWORK_OFF,
                        SIGNAL_LOST,
//                        ORDER_ON_TRACKING_OFF,
                        TRACKING_OFF //,
//                        GPS_OFF,
//                        SWITCH_TO_GPS
                ));

        dialogs.askEnableTracking(
                false,
                R.string.dialog_enable_tracking_wont_start_until_fix,
                R.string.dialog_enable_tracking_all_fixed,
                makeProblemArr(
                        PERMISSION_LOC_OFF,
                        RODO_DENIED,
                        ORDER_ON_TRACKING_OFF,
                        TRACKING_OFF,
                        GPS_OFF
                ));

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_smartloc_needs_location,
                R.string.dialog_enable_tracking_all_fixed,
                makeProblemArr(
                        PERMISSION_LOC_OFF,
                        RODO_DENIED,
                        NETWORK_OFF,
                        SWITCH_TO_GPS
                ));

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_on_but_doesnt_work,
                R.string.dialog_enable_tracking_all_fixed,
                makeProblemArr(
                        TRACKING_OFF,
                        GPS_OFF,
                        SWITCH_TO_GPS
                ));

        // should show as second dialog because of attr: showFirst=true
        DebugSettings.NO_PROBLEMS = true;
        dialogs.askEnableTracking(
                true, R.string.dialog_enable_tracking_you_have_order,
                R.string.dialog_enable_tracking_all_fixed,
                null);
        DebugSettings.NO_PROBLEMS = false;
    }


    public void buttonAskPermissionClick(View view) {
        UtilStatic.showToast(this, "Method not implemented");
    }

    public void buttonAskPermissionsAllClick(View view) {
        dialogs.askPermissionsAll();
    }

    public void buttonAskPhoneNoClick(View view) {
        dialogs.askPhoneNo();
    }

    public void buttonAskRodoOnClick(View view) {
        dialogs.askRodo();
    }

    public void buttonAskMultiProblems(View view) {
        dialogs.askEnableNetwork(makeProblemArr(
                EProblem.PERMISSION_NET_OFF,
                EProblem.NETWORK_OFF,
                EProblem.PERMISSION_FILES_OFF,
                EProblem.PERMISSION_CAMERA_OFF,
                EProblem.PERMISSION_FILES_OFF,
                EProblem.FIREBASE_MISSING,
                EProblem.PASSWORD_MISSING,
                EProblem.HTTP_CONN_TIMEOUT,
                EProblem.HTTP_SERV_NOT_FOUND,
                EProblem.ORDER_ON_TRACKING_OFF
        ));
    }

    public void buttonGetGoogleMissingClick(View view) {
        dialogs.askInstallGoogle();
    }

    public void buttonGetGoogleOffClick(View view) {
        dialogs.askTurnOnGoogle();
    }

    public void buttonCantCopyFromUnreadClick(View view) {
        dialogs.cantCopyFromUnreadOrd();
    }

    public void buttonInfoZeroCurrOrdersClick(View view) {
        dialogs.infoZeroCurrOrders();
    }

    public void buttonShowAuthProgres(View view) {
        DebugSettings.DEBUG_SESSION = true;
        dialogs.showAuthProgres();
    }

    public void buttonInfoServerStatusOk(View view) {
        DebugSettings.NO_PROBLEMS = true;
        DebugSettings.SERVER_LONG_OUT = 0;
        dialogs.infoServerStatus(null);
    }

    public void buttonInfoServerStatusOut(View view) {
        DebugSettings.NO_PROBLEMS = false;
        DebugSettings.SERVER_LONG_OUT = 0;
        dialogs.infoServerStatus(makeProblemArr(
                RODO_DENIED,
                PHONE_MISSING,
                PASSWORD_MISSING,
                SIGNAL_LOST,
                SERV_PHONE_UNKNOWN_TO_SERVER,
                SERV_ACTIVATE_WINDOW_EXPIRED,
                SERV_PASSWORD_REJECT,
                PERMISSION_NET_OFF,
                PERMISSION_SMS_OFF,
                NETWORK_OFF,
                HTTP_CONN_TIMEOUT,
                HTTP_SERV_NOT_FOUND,
                SERV_INTERNAL_ERR,
                GOOGLE_MISSING,
                GOOGLE_OFF
        ));
    }

    public void buttonInfoServerStatusLongOut(View view) {
        DebugSettings.NO_PROBLEMS = false;
        DebugSettings.SERVER_LONG_OUT = 236280;
        dialogs.infoServerStatus(makeProblemArr(
                SIGNAL_LOST,
                PERMISSION_NET_OFF,
                NETWORK_OFF,
                GOOGLE_MISSING,
                GOOGLE_OFF,
                PERMISSION_SMS_OFF
        ));
    }

    public void buttonLocTrackerStartOnClick(View view) {
        dialogs.locTrackerStart();
    }

    public void buttonLocTrackerStopOnClick(View view) {
        dialogs.locTrackerStop();
    }

//    public void button-Click(View view) {
//        dialogs.();
//    }


    public void buttonSendCurrentPositionOnClick(View view) {
        if (!appState.isTrackingOn()) {
            Toast.makeText(this, "Tracking disabled!", Toast.LENGTH_SHORT).show();
            return;
        }
        serverCommandExecutor.singlePositionRequest();
    }

    public void buttonSendFakeRouteOnClick(View view) {
        Location location = new Location("debug_loc");

        location.setTime(utilsTime.currentTimestamp());
        location.setLongitude(18);
        location.setLatitude(54);
        schedulerMailbox.savePosition(positionFactory.getShort(location));
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
        }

        location.setTime(utilsTime.currentTimestamp());
        location.setLongitude(19);
        location.setLatitude(53);
        schedulerMailbox.savePosition(positionFactory.getShort(location));
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
        }

        location.setTime(utilsTime.currentTimestamp());
        location.setLongitude(21);
        location.setLatitude(50);
        schedulerMailbox.savePosition(positionFactory.getShort(location));
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
        }

        location.setTime(utilsTime.currentTimestamp());
        location.setLongitude(12);
        location.setLatitude(59);
        schedulerMailbox.savePosition(positionFactory.getShort(location));
    }

    public void buttonRemoveAllTextMessagesOnClick(View view) {
        Set<TextMessage> messages = messagesStorage.getMessagesSet();
        messages.clear();
        messagesStorage.setMessageSet(messages);
    }

    public void buttonClearPasswordOnClick(View view) {
        reqsStorage.setPassword(null);
        messagesStorage.setNextMessageID(-1);
    }

    public void buttonClearOrdersOnClick(View view) {
        ordersStorage.setOrders(new HashSet<Order>());
    }

    public void buttonClearTextMessagesOnClick(View view) {
        messagesStorage.setMessageSet(new HashSet<TextMessage>());
    }

    public void buttonClearQueuedPacketsToSendOnClick(View view) {
        sendStorage.setPacketsToSend(new HashSet<PacketToServer>());
    }

    public void buttonClearPhoneNumberOnClick(View view) {
        reqsStorage.setPhoneNo(null);
    }

    public void buttonSetNextTextMessageIDTo0OnClick(View view) {
        messagesStorage.setNextMessageID(0);
    }

    public void buttonShowPasswordOnClick(View view) {
        String password = reqsStorage.getPassword();

        if (password == null)
            password = "null";

        Toast.makeText(this, password, Toast.LENGTH_SHORT).show();
    }

    public void buttonShowFirebaseIDOnClick(View view) {
        String firebaseID = FirebaseInstanceId.getInstance().getToken();

        if (firebaseID == null)
            firebaseID = "null";

        Toast.makeText(this, firebaseID, Toast.LENGTH_SHORT).show();
    }

    public void buttonShowNextMessageIDOnClick(View view) {
        int nextMessageID = messagesStorage.peekNextMessageID();

        Toast.makeText(this, String.valueOf(nextMessageID), Toast.LENGTH_SHORT).show();
    }

    public void buttonShowPhoneNumberOnClick(View view) {
        String phoneNumber = reqsStorage.getPhoneNo();

        Toast.makeText(this, phoneNumber, Toast.LENGTH_SHORT).show();
    }

    public void buttonSetPasswordToAbcOnClick(View view) {
        reqsStorage.setPassword("abc");
    }

    public void buttonShowLogOnClick(View view) {
        startActivity(new Intent(this, ActvLog.class));
    }

    public void buttonClearLogOnClick(View view) {
        try {
            new ProcessBuilder()
                    .command("logcat", "-c")
                    .redirectErrorStream(true)
                    .start();
        } catch (IOException e) {
            MyLog.e(LOG_TAG, "Could not clear log.", e);
        }
    }

    public void buttonShowLocationWeCanSendNowOnClick(View view) {
        Position position = positionFactory.getShort(locTracker.getLastLocation());
        showLocation(position);
    }

    public void buttonShowLocationOnClick(View view) {
        Position position = positionFactory.getFull(locTracker.getLastLocation());
        showLocation(position);
    }

    public void buttonShowQueuedPacketsToSendOnClick(View view) {
        Set<PacketToServer> packetsToSend = sendStorage.getPacketsToSend();

        StringBuilder sb = new StringBuilder();
        int index = 0;
        for (PacketToServer packet : packetsToSend) {
            if (sb.length() > 0)
                sb.append("\n\n");

            sb.append(String.valueOf(index + 1));
            sb.append(") ");
            sb.append(packetToServerUtil.toSendableString(packet));

            index++;
        }

        Toast.makeText(this, sb.toString(), Toast.LENGTH_SHORT).show();
    }

    public void buttonResendTextMessageViewConfirmationsOnClick(View view) {
        Set<TextMessage> messages = messagesStorage.getMessagesSet();
        for (TextMessage message : messages) {
            if (message.isFromServer())
                message.setViewConfirmationSentToServer(false);
        }

        messagesStorage.setMessageSet(messages);
    }


    // PRIVATE
    //==============================================================================================
    private void showLocation(@Nullable Position position) {
        String text;
        if (position != null)
            text = position.getLongitude() + ' ' + position.getLatitude();
        else
            text = "null";

        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private ProblemArr makeProblemArr(@Nullable EProblem... problems) {
        ProblemArr problemArr = new ProblemArr();
        if (problems != null)
            problemArr.addAll(Arrays.asList(problems));
        return problemArr;
    }
}
