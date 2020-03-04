package smartloc.truckPhone.utils.debugTools;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.iid.FirebaseInstanceId;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.Nullable;
import dagger.Lazy;
import smartloc.truckPhone.R;
import smartloc.truckPhone.globals.components.activityComponents.BaseActivity;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.features.messages.model.TextMessage;
import smartloc.truckPhone.features.miscServerRequests.controller.ServerCommandExecutor;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.orders.model.OrdersStorage;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.features.tracking.model.PositionFactory;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;
import smartloc.truckPhone.trySome.HttpsTester;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
@Singleton
public class ActvDebug extends BaseActivity {

    private static final String LOG_TAG = "ActvDebug";

    @Inject protected AppState appState;
    @Inject protected ReqsStorage reqsStorage;
    @Inject protected SendStorage sendStorage;
    @Inject protected OrdersStorage ordersStorage;
    @Inject protected MessagesStorage messagesStorage;
    @Inject protected PacketUtil packetUtil;
    @Inject protected SchedulerMailbox schedulerMailbox;
    @Inject protected LocTracker locTracker;
    @Inject protected PositionFactory positionFactory;
    @Inject protected ServerCommandExecutor serverCommandExecutor;
    @Inject protected Util util;
    // TODO create Dagger Module providing Lazy<HttpsTester>
    @Inject Lazy<HttpsTester> httpsTesterLazy;


    // BASE ACTIVITY
    //==============================================================================================
    @Override
    protected int getLayoutID() {
        return R.layout.dbg_debug_buttons;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main) getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstanceState);

        MyLog.v(LOG_TAG, "ActvDebug created.");
    }


    // PUBLIC
    //==============================================================================================
    public void buttonClearRodoOnClick(View view) {
        reqsStorage.setRodoAccepted(false);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonHttpsTestOnClick(View view) {
        Toast.makeText(this, "Testuję HTTPS", Toast.LENGTH_SHORT).show();
        httpsTesterLazy.get().execute();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSendCurrentPositionOnClick(View view) {
        if( !appState.isTrackingOn() ) {
            Toast.makeText(this, "Tracking disabled!", Toast.LENGTH_SHORT).show();
            return;
        }
        serverCommandExecutor.singlePositionRequest();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSendFakeRouteOnClick(View view) {
        Location location = new Location("debug_loc");

        location.setTime(util.getCurrentTimestamp());
        location.setLongitude(18);
        location.setLatitude(54);
        schedulerMailbox.savePosition(positionFactory.getShort(location));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(util.getCurrentTimestamp());
        location.setLongitude(19);
        location.setLatitude(53);
        schedulerMailbox.savePosition(positionFactory.getShort(location));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(util.getCurrentTimestamp());
        location.setLongitude(21);
        location.setLatitude(50);
        schedulerMailbox.savePosition(positionFactory.getShort(location));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(util.getCurrentTimestamp());
        location.setLongitude(12);
        location.setLatitude(59);
        schedulerMailbox.savePosition(positionFactory.getShort(location));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonRemoveAllTextMessagesOnClick(View view) {
        Set<TextMessage> messages = messagesStorage.getMessagesSet();
        messages.clear();
        messagesStorage.setMessageSet(messages);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearPasswordOnClick(View view) {
        reqsStorage.setPassword(null);
        messagesStorage.setNextMessageID(-1);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearOrdersOnClick(View view) {
        ordersStorage.setOrders(new HashSet<Order>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearTextMessagesOnClick(View view) {
        messagesStorage.setMessageSet(new HashSet<TextMessage>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearQueuedPacketsToSendOnClick(View view) {
        sendStorage.setPacketsToSend(new HashSet<Packet>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearPhoneNumberOnClick(View view) {
        reqsStorage.setPhoneNo(null);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSetNextTextMessageIDTo0OnClick(View view) {
        messagesStorage.setNextMessageID(0);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowPasswordOnClick(View view) {
        String password = reqsStorage.getPassword();

        if( password == null )
            password = "null";

        Toast.makeText(this, password, Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowFirebaseIDOnClick(View view) {
        String firebaseID = FirebaseInstanceId.getInstance().getToken();

        if( firebaseID == null )
            firebaseID = "null";

        Toast.makeText(this, firebaseID, Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowNextMessageIDOnClick(View view) {
        int nextMessageID = messagesStorage.peekNextMessageID();

        Toast.makeText(this, String.valueOf(nextMessageID), Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowPhoneNumberOnClick(View view) {
        String phoneNumber = reqsStorage.getPhoneNo();

        Toast.makeText(this, phoneNumber, Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSetPasswordToAbcOnClick(View view) {
        reqsStorage.setPassword("abc");
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowLogOnClick(View view) {
        startActivity(new Intent(this, ActvLog.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearLogOnClick(View view) {
        try {
            new ProcessBuilder()
                    .command("logcat", "-c")
                    .redirectErrorStream(true)
                    .start();
        }
        catch( IOException e ) {
            MyLog.e(LOG_TAG, "Could not clear log.", e);
        }
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowLocationWeCanSendNowOnClick(View view) {
        Position position = positionFactory.getShort(locTracker.getLastLocation());
        showLocation(position);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowLocationOnClick(View view) {
        Position position = positionFactory.getFull(locTracker.getLastLocation());
        showLocation(position);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowQueuedPacketsToSendOnClick(View view) {
        Set<Packet> packetsToSend = sendStorage.getPacketsToSend();

        StringBuilder sb = new StringBuilder();
        int index = 0;
        for(Packet packet : packetsToSend) {
            if( sb.length() > 0 )
                sb.append("\n\n");

            sb.append(String.valueOf(index + 1));
            sb.append(") ");
            sb.append(packetUtil.toSendableString(packet));

            index++;
        }

        Toast.makeText(this, sb.toString(), Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonResendTextMessageViewConfirmationsOnClick(View view) {
        Set<TextMessage> messages = messagesStorage.getMessagesSet();
        for (TextMessage message : messages) {
            if (message.isFromServer() )
                message.setViewConfirmationSentToServer(false);
        }

        messagesStorage.setMessageSet(messages);
    }


    // PRIVATE
    //==============================================================================================
    private void showLocation(@Nullable Position position) {
        String text;
        if( position != null )
            text = position.getLongitude() + ' ' + position.getLatitude();
        else
            text = "null";

        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
