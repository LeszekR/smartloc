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
import smartloc.truckPhone.features.messages.model.StorageMsgs;
import smartloc.truckPhone.features.messages.model.TextMessage;
import smartloc.truckPhone.features.orders.model.Order;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.StorageReqs;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerOutbox;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.trySome.HttpsTester;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
public class ActvDebug extends BaseActivity {

    private static final String LOG_TAG = "ActvDebug";

    @Inject  @Setter
    private SchedulerMailbox schedulerMailbox;
    @Inject  @Setter
    private LocReadSave locReadSave;

    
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
        Main.getInstance().getStorageReqs().setRodoAccepted(false);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonHttpsTestOnClick(View view) {
        Toast.makeText(this, "Testuję HTTPS", Toast.LENGTH_SHORT).show();
        new HttpsTester(this).execute();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSendCurrentPositionOnClick(View view) {
        if( !Main.getInstance().getAppState().isTrackingOn() ) {
            Toast.makeText(this, "Tracking disabled!", Toast.LENGTH_SHORT).show();
            return;
        }

        locReadSave.saveCurrentLocation();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSendFakeRouteOnClick(View view) {
        SchedulerOutbox schedulerOutbox = Main.getInstance().getScheduler();

        Location location = new Location("debug_loc");

        location.setTime(Util.getCurrentTimestamp());
        location.setLongitude(18);
        location.setLatitude(54);
        schedulerMailbox.savePosition(new Position(location, false));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(Util.getCurrentTimestamp());
        location.setLongitude(19);
        location.setLatitude(53);
        schedulerMailbox.savePosition(new Position(location, false));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(Util.getCurrentTimestamp());
        location.setLongitude(21);
        location.setLatitude(50);
        schedulerMailbox.savePosition(new Position(location, false));
        try { Thread.sleep(100); } catch(InterruptedException e) { }

        location.setTime(Util.getCurrentTimestamp());
        location.setLongitude(12);
        location.setLatitude(59);
        schedulerMailbox.savePosition(new Position(location, false));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonRemoveAllTextMessagesOnClick(View view) {
        StorageMsgs storageMsgs = Main.getInstance().getStorageMsgs();

        Set<TextMessage> messages = storageMsgs.getTextMessages();
        messages.clear();
        storageMsgs.setTextMessages(messages);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearPasswordOnClick(View view) {
        StorageMsgs storageMsgs = Main.getInstance().getStorageMsgs();
        StorageReqs storageReqs = Main.getInstance().getStorageReqs();

        storageReqs.setPassword(null);
        storageMsgs.setNextTextMessageID(-1);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearOrdersOnClick(View view) {
        Main.getInstance().getStorageOrders().setOrders(new HashSet<Order>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearTextMessagesOnClick(View view) {
        Main.getInstance().getStorageMsgs().setTextMessages(new HashSet<TextMessage>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearQueuedPacketsToSendOnClick(View view) {
        Main.getInstance().getStorageSend().setPacketsToSend(new HashSet<Packet>());
    }

    //----------------------------------------------------------------------------------------------
    public void buttonClearPhoneNumberOnClick(View view) {
        Main.getInstance().getStorageReqs().setPhoneNo(null);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSetNextTextMessageIDTo0OnClick(View view) {
        Main.getInstance().getStorageMsgs().setNextTextMessageID(0);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowPasswordOnClick(View view) {
        String password = Main.getInstance().getStorageReqs().getPassword();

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
        int nextMessageID = Main.getInstance().getStorageMsgs().peekAtNextTextMessageID();

        Toast.makeText(this, String.valueOf(nextMessageID), Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonShowPhoneNumberOnClick(View view) {
        String phoneNumber = Util.getPhoneNumber();

        Toast.makeText(this, phoneNumber, Toast.LENGTH_SHORT).show();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonSetPasswordToAbcOnClick(View view) {
        Main.getInstance().getStorageReqs().setPassword("abc");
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
        Set<Packet> packetsToSend = Main.getInstance().getStorageSend().getPacketsToSend();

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
        StorageMsgs storageMsgs = Main.getInstance().getStorageMsgs();

        Set<TextMessage> messages = storageMsgs.getTextMessages();
        for (TextMessage message : messages) {
            if (message.isFromServer() )
                message.setViewConfirmationSentToServer(false);
        }

        storageMsgs.setTextMessages(messages);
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
