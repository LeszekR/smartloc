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

import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckPhone.R;
import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.features.messages.model.TextMessage;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.orders.model.OrdersStorage;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.trySome.HttpsTester;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
public class ActvDebug extends BaseActivity {

    private static final String LOG_TAG = "ActvDebug";

    @Inject  @Setter protected AppState appState;
    @Inject  @Setter protected Util util;
    @Inject  @Setter protected SchedulerMailbox schedulerMailbox;
    @Inject  @Setter protected LocReadSave locReadSave;
    @Inject  @Setter protected ReqsStorage reqsStorage;
    @Inject  @Setter protected MessagesStorage messagesStorage;
    @Inject  @Setter protected SendStorage sendStorage;
    @Inject  @Setter protected OrdersStorage ordersStorage;
    @Inject  @Setter protected SchedulerOutbox schedulerOutbox;



    // BASE ACTIVITY
    //==============================================================================================
    @Override
    protected int getLayoutID() {
        return R.layout.dbg_debug_buttons;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main) getApplicationContext()).getAppGraph().inject(this);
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
        new HttpsTester(this).execute();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSendCurrentPositionOnClick(View view) {
        if( !appState.isTrackingOn() ) {
            Toast.makeText(this, "Tracking disabled!", Toast.LENGTH_SHORT).show();
            return;
        }

        locReadSave.saveCurrentLocation();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSendFakeRouteOnClick(View view) {
        Location location = new Location("debug_loc");

        location.setTime(util.getCurrentTimestamp());
        location.setLongitude(18);
        location.setLatitude(54);
        schedulerMailbox.savePosition(new Position(location, false));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(util.getCurrentTimestamp());
        location.setLongitude(19);
        location.setLatitude(53);
        schedulerMailbox.savePosition(new Position(location, false));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(util.getCurrentTimestamp());
        location.setLongitude(21);
        location.setLatitude(50);
        schedulerMailbox.savePosition(new Position(location, false));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(util.getCurrentTimestamp());
        location.setLongitude(12);
        location.setLatitude(59);
        schedulerMailbox.savePosition(new Position(location, false));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonRemoveAllTextMessagesOnClick(View view) {
        Set<TextMessage> messages = messagesStorage.getTextMessages();
        messages.clear();
        messagesStorage.setTextMessages(messages);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearPasswordOnClick(View view) {
        reqsStorage.setPassword(null);
        messagesStorage.setNextTextMessageID(-1);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearOrdersOnClick(View view) {
        ordersStorage.setOrders(new HashSet<Order>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearTextMessagesOnClick(View view) {
        messagesStorage.setTextMessages(new HashSet<TextMessage>());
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
        messagesStorage.setNextTextMessageID(0);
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
        int nextMessageID = messagesStorage.peekAtNextTextMessageID();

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
        Position position = locReadSave.getLocationForMessage();
        showLocation(position);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowLocationOnClick(View view) {
        Position position = locReadSave.getLocationForMessage();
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
            sb.append(packet.toSendableString());

            index++;
        }

        Toast.makeText(this, sb.toString(), Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonResendTextMessageViewConfirmationsOnClick(View view) {
        Set<TextMessage> messages = messagesStorage.getTextMessages();
        for (TextMessage message : messages) {
            if (message.isFromServer() )
                message.setViewConfirmationSentToServer(false);
        }

        messagesStorage.setTextMessages(messages);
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
