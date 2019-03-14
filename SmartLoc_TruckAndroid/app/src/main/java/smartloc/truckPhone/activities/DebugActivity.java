package smartloc.truckPhone.activities;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.iid.FirebaseInstanceId;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import smartloc.truckPhone.tracking.Position;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.trySome.HttpsTester;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.communication.sendReceive.sendReceive.Scheduler;
import smartloc.truckPhone.communication.packet.Packet;
import smartloc.truckPhone.order.Order;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.textMessages.TextMessage;
import smartloc.truckPhone.tracking.LocationReadSave;


//==================================================================================================
public class DebugActivity extends BaseActivity {

    //Constants
    private static final String LOG_TAG = "DebugActivity";


    // BASE ACTIVITY
    //==============================================================================================
    @Override
    protected int getLayoutID() {
        return R.layout.dbg_debug_buttons;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MyLog.v(LOG_TAG, "DebugActivity created.");
    }


    // PUBLIC
    //==============================================================================================
    public void buttonClearRodoOnClick(View view) {
        Main.getInstance().getPersistentData().setRodoAccepted(false);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonHttpsTestOnClick(View view) {
        Toast.makeText(this, "Testuję HTTPS", Toast.LENGTH_SHORT).show();
        new HttpsTester(this).execute();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSendCurrentPositionOnClick(View view) {
        if( !Main.getInstance().getPersistentData().isTrackingEnabled() ) {
            Toast.makeText(this, "Tracking disabled!", Toast.LENGTH_SHORT).show();
            return;
        }

        LocationReadSave.saveCurrentLocation();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSendFakeRouteOnClick(View view) {
        Scheduler scheduler = Main.getInstance().getScheduler();

        Location location = new Location("debug_loc");

        location.setTime(Util.getCurrentTimestamp());
        location.setLongitude(18);
        location.setLatitude(54);
        scheduler.savePosition(new Position(location, false));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(Util.getCurrentTimestamp());
        location.setLongitude(19);
        location.setLatitude(53);
        scheduler.savePosition(new Position(location, false));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(Util.getCurrentTimestamp());
        location.setLongitude(21);
        location.setLatitude(50);
        scheduler.savePosition(new Position(location, false));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(Util.getCurrentTimestamp());
        location.setLongitude(12);
        location.setLatitude(59);
        scheduler.savePosition(new Position(location, false));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonRemoveAllTextMessagesOnClick(View view) {
        PersistentData data = Main.getInstance().getPersistentData();

        Set<TextMessage> messages = data.getTextMessages();
        messages.clear();
        data.setTextMessages(messages);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearPasswordOnClick(View view) {
        PersistentData persistentData = Main.getInstance().getPersistentData();

        persistentData.setPassword(null);
        persistentData.setNextTextMessageID(-1);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearOrdersOnClick(View view) {
        Main.getInstance().getPersistentData().setOrders(new HashSet<Order>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearTextMessagesOnClick(View view) {
        Main.getInstance().getPersistentData().setTextMessages(new HashSet<TextMessage>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearQueuedPacketsToSendOnClick(View view) {
        Main.getInstance().getPersistentData().setPacketsToSend(new HashSet<Packet>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearPhoneNumberOnClick(View view) {
        Main.getInstance().getPersistentData().setPhoneNumber(null);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSetNextTextMessageIDTo0OnClick(View view) {
        Main.getInstance().getPersistentData().setNextTextMessageID(0);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowPasswordOnClick(View view) {
        String password = Main.getInstance().getPersistentData().getPassword();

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
        int nextMessageID = Main.getInstance().getPersistentData().peekAtNextTextMessageID();

        Toast.makeText(this, String.valueOf(nextMessageID), Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowPhoneNumberOnClick(View view) {
        String phoneNumber = Util.getPhoneNumber();

        Toast.makeText(this, phoneNumber, Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSetPasswordToAbcOnClick(View view) {
        Main.getInstance().getPersistentData().setPassword("abc");
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowLogOnClick(View view) {
        startActivity(new Intent(this, LogActivity.class));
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
        Position position = LocationReadSave.getLocationForMessage();
        showLocation(position);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowLocationOnClick(View view) {
        Position position = LocationReadSave.getLocationForMessage();
        showLocation(position);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowQueuedPacketsToSendOnClick(View view) {
        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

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
        PersistentData persistentData = Main.getInstance().getPersistentData();

        Set<TextMessage> messages = persistentData.getTextMessages();
        for (TextMessage message : messages) {
            if (message.isFromServer() )
                message.setViewConfirmationSentToServer(false);
        }

        persistentData.setTextMessages(messages);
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
