package smartloc.driver.activities;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.iid.FirebaseInstanceId;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.DecimalFormat;
import java.util.HashSet;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.communication.Packet;
import smartloc.driver.communication.Sender;
import smartloc.driver.order.Order;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.textMessages.TextMessage;
import smartloc.driver.tracking.LocationSender;

public class DebugActivity extends BaseActivity {
    //Constants
    private static final String LOG_TAG = "DebugActivity";

    @Override
    protected int getLayoutID() {
        return R.layout.activity_debug;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.v(LOG_TAG, "DebugActivity created.");
    }

    public void buttonSendCurrentPositionOnClick(View view) {
        if( !Main.getInstance().getPersistentData().trackingEnabled() ) {
            Toast.makeText(this, "Tracking disabled!", Toast.LENGTH_SHORT).show();
            return;
        }

        LocationSender.sendCurrentLocationNow();
    }

    public void buttonSendFakeRouteOnClick(View view) {
        Sender sender = Main.getInstance().getSender();

        sender.sendPosition(0.0, 0.0, Util.getCurrentTimestamp());
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        sender.sendPosition(30.0, 0.0, Util.getCurrentTimestamp());
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        sender.sendPosition(30.0, 30.0, Util.getCurrentTimestamp());
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        sender.sendPosition(15.0, 30.0, Util.getCurrentTimestamp());
    }

    public void buttonRemoveAllTextMessagesOnClick(View view) {
        PersistentData data = Main.getInstance().getPersistentData();

        Set<TextMessage> messages = data.getTextMessages();
        messages.clear();
        data.setTextMessages(messages);
    }

    public void buttonClearPasswordOnClick(View view) {
        PersistentData persistentData = Main.getInstance().getPersistentData();

        persistentData.setPassword(null);
        persistentData.setNextTextMessageID(-1);
    }

    public void buttonClearOrdersOnClick(View view) {
        Main.getInstance().getPersistentData().setOrders(new HashSet<Order>());
    }

    public void buttonClearTextMessagesOnClick(View view) {
        Main.getInstance().getPersistentData().setTextMessages(new HashSet<TextMessage>());
    }

    public void buttonClearQueuedPacketsToSendOnClick(View view) {
        Main.getInstance().getPersistentData().setPacketsToSend(new HashSet<Packet>());
    }

    public void buttonClearPhoneNumberOnClick(View view) {
        Main.getInstance().getPersistentData().setPhoneNumber(null);
    }

    public void buttonSetNextTextMessageIDTo0OnClick(View view) {
        Main.getInstance().getPersistentData().setNextTextMessageID(0);
    }

    public void buttonShowPasswordOnClick(View view) {
        String password = Main.getInstance().getPersistentData().getPassword();

        if( password == null )
            password = "null";

        Toast.makeText(this, password, Toast.LENGTH_SHORT).show();
    }

    public void buttonShowFirebaseIDOnClick(View view) {
        String firebaseID = FirebaseInstanceId.getInstance().getToken();

        if( firebaseID == null )
            firebaseID = "null";

        Toast.makeText(this, firebaseID, Toast.LENGTH_SHORT).show();
    }

    public void buttonShowNextMessageIDOnClick(View view) {
        int nextMessageID = Main.getInstance().getPersistentData().peekAtNextTextMessageID();

        Toast.makeText(this, String.valueOf(nextMessageID), Toast.LENGTH_SHORT).show();
    }

    public void buttonShowPhoneNumberOnClick(View view) {
        String phoneNumber = Util.getPhoneNumber();

        Toast.makeText(this, phoneNumber, Toast.LENGTH_SHORT).show();
    }

    public void buttonSetPasswordToAbcOnClick(View view) {
        Main.getInstance().getPersistentData().setPassword("abc");
    }

    public void buttonShowLogOnClick(View view) {
        startActivity(new Intent(this, LogActivity.class));
    }

    public void buttonClearLogOnClick(View view) {
        try {
            new ProcessBuilder()
                    .command("logcat", "-c")
                    .redirectErrorStream(true)
                    .start();
        }
        catch( IOException e ) {
            Log.e(LOG_TAG, "Could not clear log.", e);
        }
    }

    public void buttonShowLocationWeCanSendNowOnClick(View view) {
        Location location = LocationSender.getLocationToSend();

        showLocation(location);
    }

    public void buttonShowLocationOnClick(View view) {
        Location location = Main.getInstance().getLocationTracker().getLocation();

        showLocation(location);
    }

    public void buttonShowQueuedPacketsToSendOnClick(View view) {
        Set<Packet> packetsToSend = Main.getInstance().getPersistentData().getPacketsToSend();

        StringBuilder sb = new StringBuilder();
        int index = 0;
        for(Packet packet : packetsToSend) {
            if( sb.length() > 0 )
                sb.append("\n\n");

            sb.append(String.valueOf(index + 1) + ") " + packet.toSendableString());

            index++;
        }

        Toast.makeText(this, sb.toString(), Toast.LENGTH_SHORT).show();
    }

    public void buttonResendTextMessageViewConfirmationsOnClick(View view) {
        PersistentData persistentData = Main.getInstance().getPersistentData();

        Set<TextMessage> messages = persistentData.getTextMessages();
        for (TextMessage message : messages) {
            if (message.isFromServer() )
                message.setViewConfirmationSentToServer(false);
        }

        persistentData.setTextMessages(messages);
    }

    private void showLocation(Location location) {
        String text;
        if( location != null )
            text = new DecimalFormat("0.##").format(location.getLongitude()) + ' ' + new DecimalFormat("0.##").format(location.getLatitude());
        else
            text = "null";

        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
