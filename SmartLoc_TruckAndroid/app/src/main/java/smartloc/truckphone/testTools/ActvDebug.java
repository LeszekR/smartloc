package smartloc.truckphone.testTools;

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
import smartloc.truckphone.R;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.messages.model.TextMessage;
import smartloc.truckphone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckphone.features.orders.model.Order;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.utils.UtilStatic;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForPhoneUser.view.sounds.Sound;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServerUtil;
import smartloc.truckphone.trySome.HttpsTester;


@Singleton
public class ActvDebug extends BaseActivity {

    private static final String TAG = "ActvDebug";

    @Inject protected AppState appState;
    @Inject protected ReqsStorage reqsStorage;
    @Inject protected SendStorage sendStorage;
    @Inject protected OrdersStorage ordersStorage;
    @Inject protected MessagesStorage messagesStorage;
    @Inject protected PacketToServerUtil packetToServerUtil;
    @Inject protected SchedulerMailbox schedulerMailbox;
    @Inject protected LocReceiver locReceiver;
    @Inject protected PositionFactory positionFactory;
    @Inject protected ServerCommandExecutor serverCommandExecutor;
    @Inject protected UtilsTime utilsTime;
    @Inject protected Dialogs dialogs;
    @Inject protected Notifications notifications;
    @Inject protected Sound sound;
    // TODO 9: create Dagger Module providing Lazy<HttpsTester>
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

        // TODO 9: remove this line as soon as Info is actually used in any class - this line
        //  only creates Info for ActvDebug not to crash on dlgLocTrackerStart()
        //  This is due to circular deps between info and several other classes which are only
        //  set in Info constructor - maybe better solution is possible?
        Main.getMainContext().appGraph.info();

        MyLog.v(TAG, "ActvDebug created.");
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


    // SOUND, SERVER
    // ============================================================================================
    public void buttonSoundOnClick(View view) {
        sound.playSound();
    }


    // NOTIFICATIONS
    // ============================================================================================
    private boolean showingNotifAskRequirements;
    private boolean showingNotifAskTracking;
    private boolean showingNotifAskGps;
    private boolean showingNotifAskSwitchToGps;
    private boolean showingNotifAskNetwork;
    private boolean showingNotifAskEnableSending;
    private boolean showingNotifNewMessage;
    private boolean showingNotifNewOrder;

    public void buttonNotifAskRequirements(View view) {
        if (showingNotifAskRequirements)
            notifications.cancelAskReminders();
        else {
            reqsStorage.setReminders(null);
            notifications.showAskReminders();
        }
        showingNotifAskRequirements = !showingNotifAskRequirements;
    }

    public void buttonNotifAskTracking(View view) {
        if (showingNotifAskTracking)
            notifications.cancelAskTracking();
        else
            notifications.showAskTracking();
        showingNotifAskTracking = !showingNotifAskTracking;
    }

    public void buttonNotifAskGps(View view) {
        if (showingNotifAskGps)
            notifications.cancelAskGps();
        else
            notifications.showAskGps();
        showingNotifAskGps = !showingNotifAskGps;
    }

    public void buttonNotifAskSwitchToGps(View view) {
        if (showingNotifAskSwitchToGps)
            notifications.cancelAskSwitchToGps();
        else
            notifications.showAskSwitchToGps();
        showingNotifAskSwitchToGps = !showingNotifAskSwitchToGps;
    }

    public void buttonNotifAskNetwork(View view) {
        if (showingNotifAskNetwork)
            notifications.cancelAskNetwork();
        else
            notifications.showAskNetwork();
        showingNotifAskNetwork = !showingNotifAskNetwork;
    }

    public void buttonNotifNewMessage(View view) {
        if (showingNotifNewMessage)
            notifications.cancelNewMessage();
        else
            notifications.showNewMessage();
        showingNotifNewMessage = !showingNotifNewMessage;
    }

    public void buttonNotifNewOrder(View view) {
        if (showingNotifNewOrder)
            notifications.cancelNewOrder();
        else
            notifications.showNewOrder();
        showingNotifNewOrder = !showingNotifNewOrder;
    }


    // DIALOGS
    // ============================================================================================
    public void buttonNoShowAfterAppKill(View view) {

        // INSTRUCTION
        // After showing of each dialog test its behaviour after its cause has been fixed / ended
        // ===> when the dialog is on screen
        // ===> push the app to background
        // ===> kill the app with red button in AndroidStudio Logcat
        // ===> the dialog should not show (its cause has been removed after call to schedule the dialog)

        reqsStorage.setRodoAccepted(false);
        DebugSettings.DEBUG_SESSION = true;
        DebugSettings.NO_PROBLEMS = false;

        // At this point DebugSettings.NO_PROBLEMS == false
        // This line will make the app read DebugSettings.NO_PROBLEMS=true on restore from being
        // killed; immediately after the read DebugSettings will call
        // reqsStorage.setNoProblems(false).
        reqsStorage.setNoProblems(true);

        // PROBLEM MULTI-FIX
        dialogs.askReminders();
        dialogs.dlgAskEnableGallery();

        // PROBLEM SINGLE-FIX
        dialogs.askInstallGoogle();
        dialogs.askTurnOnGoogle();
        dialogs.dlgAskPermissionsAll();

        // OTHER
        dialogs.dlgShowAuthProgres();
    }

    public void buttonRestoreAfterKill(View view) {
        DebugSettings.DEBUG_SESSION = true;

        // SCHEDULED AT QUEUE FRONT
        // first dialog when dialogQueue empty - is always shown immediately
        /* 1 */
        dialogs.askPhoneNo();
        // ---------------------------
        /* 9 */
        dialogs.dlgLocTrackerStart();
        /* 8 */
        dialogs.dlgCantCopyFromUnreadOrd();
        /* 7 */
        dialogs.infoZeroCurrOrders();
        /* 6 */
        dialogs.dlgAskDoExit();
        /* 5 */
        dialogs.dlgAskDoNotExit();
        /* 4 */
        dialogs.dlgLocTrackerStop();
        /* 3 */
        dialogs.askEnableTracking(true, R.string.dialog_enable_tracking_startNow_butHasOtherProblems, R.string.dialog_enable_tracking_now_fixed);
        /* 2 */
        dialogs.askRodo();

        // SCHEDULED AT QUEUE END
        /* 100 */
        dialogs.askInstallGoogle();
        /* 100 */
        dialogs.askTurnOnGoogle();
        /* 100 */
        dialogs.dlgAskPermissionsAll();
        /* 100 */
        dialogs.dlgShowAuthProgres();
        /* 100 */
        dialogs.infoServerStatus();
        /* 100 */
        dialogs.dlgAskEnableNetwork();
        /* 100 */
        dialogs.askEnableSending();
        /* 100 */
        dialogs.dlgAskEnableCamera();
        /* 100 */
        dialogs.dlgAskEnableGallery();
        /* 100 */
        dialogs.dlgAskEnableAuth();
        /* 100 */
        dialogs.askEnableTracking(false, R.string.dialog_enable_tracking_enableLater, R.string.dialog_enable_tracking_now_fixed);
    }

    public void buttonAskReminders(View view) {
        dialogs.askReminders();
    }

    public void buttonAskDoNotExitClick(View view) {
        dialogs.dlgAskDoNotExit();
    }

    public void buttonEnableCameraClick(View view) {
        dialogs.dlgAskEnableCamera(
        );
    }

    public void buttonEnableAuthClickHasFireb(View view) {
        dialogs.dlgAskEnableAuth(
        );
    }

    public void buttonEnableAuthClickNoFireb(View view) {
        dialogs.dlgAskEnableAuth(
        );
    }

    public void buttonAskEnableGallery(View view) {
        dialogs.dlgAskEnableGallery(
        );
    }

    public void buttonAskEnableNetworkClick(View view) {
        dialogs.dlgAskEnableNetwork(
        );
    }

    public void buttonAskEnableSendingClick(View view) {
        dialogs.askEnableSending(
        );
    }

    public void buttonEnableTrackingClick(View view) {
        DebugSettings.NO_PROBLEMS = true;
        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_during_order,
                R.string.dialog_enable_tracking_now_fixed
        );
        DebugSettings.NO_PROBLEMS = false;

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_during_order,
                R.string.dialog_enable_tracking_now_fixed
        );

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_enableLater,
                R.string.dialog_enable_tracking_now_fixed
        );

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_from_notification_or_server_command,
                R.string.dialog_enable_tracking_now_fixed
        );

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_startNow_butHasOtherProblems,
                R.string.dialog_enable_tracking_now_fixed
        );
    }

    public void buttonEnableTrackingHasStopClick(View view) {

        dialogs.askEnableTracking(
                false,
                R.string.dialog_enable_tracking_during_order,
                R.string.dialog_enable_tracking_now_fixed
        );

        dialogs.askEnableTracking(
                false,
                R.string.dialog_enable_tracking_enableLater,
                R.string.dialog_enable_tracking_now_fixed
        );

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_from_notification_or_server_command,
                R.string.dialog_enable_tracking_now_fixed
        );

        dialogs.askEnableTracking(
                false, R.string.dialog_enable_tracking_startNow_butHasOtherProblems,
                R.string.dialog_enable_tracking_now_fixed
        );

        // should show as second dialog because of attr: showFirst=true
        DebugSettings.NO_PROBLEMS = true;
        dialogs.askEnableTracking(
                true, R.string.dialog_enable_tracking_during_order,
                R.string.dialog_enable_tracking_now_fixed
        );
        DebugSettings.NO_PROBLEMS = false;
    }


    public void buttonAskPermissionClick(View view) {
        UtilStatic.showToast(this, "Method not implemented");
    }

    public void buttonAskPermissionsAllClick(View view) {
        dialogs.dlgAskPermissionsAll();
    }

    public void buttonAskPhoneNoClick(View view) {
        dialogs.askPhoneNo();
    }

    public void buttonAskRodoOnClick(View view) {
        dialogs.askRodo();
    }

    public void buttonAskMultiProblems(View view) {
        dialogs.dlgAskEnableNetwork();
    }

    public void buttonGetGoogleMissingClick(View view) {
        dialogs.askInstallGoogle();
    }

    public void buttonGetGoogleOffClick(View view) {
        dialogs.askTurnOnGoogle();
    }

    public void buttonCantCopyFromUnreadClick(View view) {
        dialogs.dlgCantCopyFromUnreadOrd();
    }

    public void buttonInfoZeroCurrOrdersClick(View view) {
        dialogs.infoZeroCurrOrders();
    }

    public void buttonShowAuthProgres(View view) {
        DebugSettings.DEBUG_SESSION = true;
        dialogs.dlgShowAuthProgres();
    }

    public void buttonInfoServerStatusOk(View view) {
        DebugSettings.NO_PROBLEMS = true;
        DebugSettings.SERVER_LONG_OUT = 0;
        dialogs.infoServerStatus();
    }

    public void buttonInfoServerStatusOut(View view) {
        DebugSettings.NO_PROBLEMS = false;
        DebugSettings.SERVER_LONG_OUT = 0;
        dialogs.infoServerStatus();
    }

    public void buttonInfoServerStatusLongOut(View view) {
        DebugSettings.NO_PROBLEMS = false;
        DebugSettings.SERVER_LONG_OUT = 236280;
        dialogs.infoServerStatus();
    }

    public void buttonLocTrackerStartOnClick(View view) {
        dialogs.dlgLocTrackerStart();
    }

    public void buttonLocTrackerStopOnClick(View view) {
        dialogs.dlgLocTrackerStop();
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
        schedulerMailbox.savePosition(positionFactory.getWithShortTimestamp(location));
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
        }

        location.setTime(utilsTime.currentTimestamp());
        location.setLongitude(19);
        location.setLatitude(53);
        schedulerMailbox.savePosition(positionFactory.getWithShortTimestamp(location));
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
        }

        location.setTime(utilsTime.currentTimestamp());
        location.setLongitude(21);
        location.setLatitude(50);
        schedulerMailbox.savePosition(positionFactory.getWithShortTimestamp(location));
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
        }

        location.setTime(utilsTime.currentTimestamp());
        location.setLongitude(12);
        location.setLatitude(59);
        schedulerMailbox.savePosition(positionFactory.getWithShortTimestamp(location));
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
            MyLog.e(TAG, "Could not clear log.", e);
        }
    }

    public void buttonShowLocationWeCanSendNowOnClick(View view) {
        Position position = positionFactory.getWithShortTimestamp(locReceiver.getLastGoodLocation());
        showLocation(position);
    }

    public void buttonShowLocationOnClick(View view) {
        Position position = positionFactory.getWithShortTimestamp(locReceiver.getLastGoodLocation());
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
