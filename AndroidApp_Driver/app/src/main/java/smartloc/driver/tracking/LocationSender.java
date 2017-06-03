package smartloc.driver.tracking;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.util.Log;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.Util;
import smartloc.driver.persistentData.PersistentData;

public class LocationSender extends BroadcastReceiver {
    public static final String ACTION_PULSE_SERVER_ALARM = "smartloc.driver.ACTION_PULSE_SERVER_ALARM";
    private static final String LOG_TAG = "MyLocationSender";

    public static Location getLocationToSend() {
        Main main = Main.getInstance();

        // null if disabled, even if we could get the position
        if( !main.getPersistentData().trackingEnabled() )
            return null;

        return main.getLocationTracker().getPossiblyStaleLocation();
    }

    public static void sendLocationIfCan(Context context) {
        Log.d(LOG_TAG, "sendLocation: Sending my location to server (if can).");

//        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
//                && ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            Log.d(LOG_TAG, "sendLocation: No permission to view location.");
//            return;
//        }

//        Location location = Main.getInstance().getLocationTracker().getPossiblyStaleLocation();
        Location location = getLocationToSend();
        if (location == null) {
            Log.d(LOG_TAG, "sendLocation: Location is null");
            return;
        }


        Set<Position> positions = getPositions();
        positions.add(new Position(location));

        if (Util.isNetworkConnected()) {
            Log.d(LOG_TAG, "sendLocation: lat: " + location.getLatitude() + " lon: " + location.getLongitude());
            Main.getInstance().getSender().sendPositions(positions);
            positions.clear();
        } else {
            Log.d(LOG_TAG, "sendLocation: Server is unreachable.");
        }
        setPreviousLocations(positions);
    }

    public static void sendCurrentLocationNow() {
        Location location = getLocationToSend();

        if( location != null ) {
            Main.getInstance().getSender().sendPosition(location.getLongitude(),
                    location.getLatitude(),
                    location.getTime() / 1000);
        }
    }

    private static Set<Position> getPositions() {
        PersistentData data = Main.getInstance().getPersistentData();

        return data.getPositions();
    }

    private static void setPreviousLocations(Set<Position> previousLocations) {
        PersistentData data = Main.getInstance().getPersistentData();
        data.setPositions(previousLocations);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(LOG_TAG, "onReceive: Received alarm.");
        sendLocationIfCan(context);
    }
}
