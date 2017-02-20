package smartloc.driver.communication;

import android.content.Context;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.communication.raw.RawSender;
import smartloc.driver.tracking.Position;

public class Sender {
    //Data
    private RawSender rawSender = new RawSender();
    private SenderScheduler scheduler = new SenderScheduler();

    //Constants
    private static final String LOG_TAG = "Sender";

    //Getters
    public RawSender getRawSender() {
        return rawSender;
    }

    public void update() {
        scheduler.update();
    }

    public boolean isNetworkConnected() {
        ConnectivityManager connMan = (ConnectivityManager)Main.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connMan.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }

    public boolean canSendSmsNow() {
        TelephonyManager manager = (TelephonyManager)Main.getInstance().getSystemService(Context.TELEPHONY_SERVICE);

        // can't send sms ever
        if ( manager.getPhoneType() == TelephonyManager.PHONE_TYPE_NONE )
            return false;

        int simState = manager.getSimState();

        // sim not ready
        if( simState != TelephonyManager.SIM_STATE_READY )
            return false;

        return true;
    }

    public void sendPosition(double longitude, double latitude) {
        Packet packet = new Packet(PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(currentTimestamp()),
                String.valueOf(longitude),
                String.valueOf(latitude));

        scheduler.schedule(packet, true);
    }

    public void sendPositions(Set<Position> positions) {
        List<String> vars = new ArrayList<>();

        for (Position position : positions) {
            vars.add(String.valueOf(millisToSeconds(position.getTime())));
            vars.add(String.valueOf(position.getLongitude()));
            vars.add(String.valueOf(position.getLatitude()));
        }

        Packet packet = new Packet(PacketTypeToServer.REPORT_POSITION,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                vars);

        scheduler.schedule(packet, true);
    }

    public int sendTextMessage(String text) {
        String longitude;
        String latitude;

        Location location = Main.getInstance().getLocationTracker().getPossiblyStaleLocation();
        if (location != null) {
            longitude = String.valueOf(location.getLongitude());
            latitude = String.valueOf(location.getLatitude());
        } else {
            longitude = "";
            latitude = "";
        }

        int textMessageID = Main.getInstance().getPersistentData().takeNextTextMessageID();

        Packet packet = new Packet(PacketTypeToServer.TEXT_MESSAGE,
                Main.getInstance().getPersistentData().takeNextInternalPacketID(),
                String.valueOf(textMessageID),
                String.valueOf(currentTimestamp()),
                longitude,
                latitude,
                text);

        scheduler.schedule(packet, true);

        return textMessageID;
    }

    private long millisToSeconds(long millis) {
        return millis / 1000;
    }

    private long currentTimestamp() {
        return millisToSeconds(System.currentTimeMillis());
    }
}
