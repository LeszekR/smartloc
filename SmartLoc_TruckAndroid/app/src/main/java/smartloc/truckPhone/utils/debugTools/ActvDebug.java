package smartloc.truckPhone.utils.debugTools;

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

import smartloc.truckPhone.components.activities.BaseActivity;
import smartloc.truckPhone.main.model.storage.Storage;
import smartloc.truckPhone.features.tracking.LocReadSave;
import smartloc.truckPhone.features.tracking.Position;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.trySome.HttpsTester;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.netGsmComm.sendReceive.sendReceive.Scheduler;
import smartloc.truckPhone.netGsmComm.packet.Packet;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.messages.model.TextMessage;


//==================================================================================================
public class ActvDebug extends BaseActivity {

    //Constants
    private static final String LOG_TAG = "ActvDebug";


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

        MyLog.v(LOG_TAG, "ActvDebug created.");
    }


    // PUBLIC
    //==============================================================================================
    public void buttonClearRodoOnClick(View view) {
        Main.getInstance().getStorage().setRodoAccepted(false);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonHttpsTestOnClick(View view) {
        Toast.makeText(this, "Testuję HTTPS", Toast.LENGTH_SHORT).show();
        new HttpsTester(this).execute();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSendCurrentPositionOnClick(View view) {
        if( !Main.getInstance().getStorage().isTrackingEnabled() ) {
            Toast.makeText(this, "Tracking disabled!", Toast.LENGTH_SHORT).show();
            return;
        }

        LocReadSave.saveCurrentLocation();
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
        Storage data = Main.getInstance().getStorage();

        Set<TextMessage> messages = data.getTextMessages();
        messages.clear();
        data.setTextMessages(messages);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearPasswordOnClick(View view) {
        Storage storage = Main.getInstance().getStorage();

        storage.setPassword(null);
        storage.setNextTextMessageID(-1);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearOrdersOnClick(View view) {
        Main.getInstance().getStorage().setOrders(new HashSet<Order>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearTextMessagesOnClick(View view) {
        Main.getInstance().getStorage().setTextMessages(new HashSet<TextMessage>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearQueuedPacketsToSendOnClick(View view) {
        Main.getInstance().getStorage().setPacketsToSend(new HashSet<Packet>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearPhoneNumberOnClick(View view) {
        Main.getInstance().getStorage().setPhoneNumber(null);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSetNextTextMessageIDTo0OnClick(View view) {
        Main.getInstance().getStorage().setNextTextMessageID(0);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowPasswordOnClick(View view) {
        String password = Main.getInstance().getStorage().getPassword();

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
        int nextMessageID = Main.getInstance().getStorage().peekAtNextTextMessageID();

        Toast.makeText(this, String.valueOf(nextMessageID), Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowPhoneNumberOnClick(View view) {
        String phoneNumber = Util.getPhoneNumber();

        Toast.makeText(this, phoneNumber, Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSetPasswordToAbcOnClick(View view) {
        Main.getInstance().getStorage().setPassword("abc");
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
        Position position = LocReadSave.getLocationForMessage();
        showLocation(position);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowLocationOnClick(View view) {
        Position position = LocReadSave.getLocationForMessage();
        showLocation(position);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowQueuedPacketsToSendOnClick(View view) {
        Set<Packet> packetsToSend = Main.getInstance().getStorage().getPacketsToSend();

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
        Storage storage = Main.getInstance().getStorage();

        Set<TextMessage> messages = storage.getTextMessages();
        for (TextMessage message : messages) {
            if (message.isFromServer() )
                message.setViewConfirmationSentToServer(false);
        }

        storage.setTextMessages(messages);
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
