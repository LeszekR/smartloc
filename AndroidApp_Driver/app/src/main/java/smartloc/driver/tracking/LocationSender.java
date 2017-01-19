package smartloc.driver.tracking;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.support.v4.app.ActivityCompat;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.PersistentData;
import smartloc.driver.protocols.Protocols;
import smartloc.server.ServerValues;

public class LocationSender extends BroadcastReceiver {
    private static final String LOG_TAG = "MyLocationSender";

    public static final String ACTION_PULSE_SERVER_ALARM = "smartloc.driver.ACTION_PULSE_SERVER_ALARM";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(LOG_TAG, "onReceive: Received alarm.");
        sendLocation(context);
    }

    static void sendLocation(Context context) {
        // TODO: Store locations when connection is unavailable.
        Log.d(LOG_TAG, "sendLocation: Sending my location to server.");

        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.d(LOG_TAG, "sendLocation: No permission to view location.");
            return;
        }

        Location location = LocationTrackerImpl.getInstance(context).getPossiblyStaleLocation();
        if (location == null) {
            Log.d(LOG_TAG, "sendLocation: Location is null");
            return;
        }


        Set<Position> positions = getPositions();
        positions.add(new Position(location));

        if (ServerValues.isNetworkConnected(context)) {
            // TODO: Send stacked positions.
            Log.d(LOG_TAG, "sendLocation: lat:" + location.getLatitude() + " lon: " + location.getLongitude());
            Main.getInstance().getProtocols().sendPositions(positions);
            positions.clear();
        } else {
            // TODO: Stack the position (and time?).
            Log.d(LOG_TAG, "sendLocation: Server is unreachable.");
        }
        setPreviousLocations(positions);
    }

    private static Set<Position> getPositions() {
        Gson gson = new Gson();
        Type myLocationSetType = new TypeToken<Set<Position>>() {}.getType();

        PersistentData data = Main.getInstance().getPersistentData();
        String json = data.getPositions();

        Set<Position> positions;
        if (json.isEmpty())
            positions = new HashSet<>();
        else
            positions = gson.fromJson(json, myLocationSetType);

        return positions;
    }

    private static void setPreviousLocations(Set<Position> previousLocations) {
        Gson gson = new Gson();
        Type myLocationSetType = new TypeToken<Set<Position>>() {}.getType();

        PersistentData data = Main.getInstance().getPersistentData();
        String json = gson.toJson(previousLocations, myLocationSetType);
        data.setPositions(json);
    }
}
