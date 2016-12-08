package smartloc.driver.tracking;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.AsyncTask;
import android.support.v4.app.ActivityCompat;
import android.util.Log;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;

import smartloc.driver.tracking.GPSTracker;

public class LocationSender extends BroadcastReceiver {
    private static final String TAG = "MyLocationSender";

    public static final String ACTION_PULSE_SERVER_ALARM =
            "smartloc.driver.ACTION_PULSE_SERVER_ALARM";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "onReceive: Received alarm.");
        sendLocation(context);
    }

    static void sendLocation(Context context) {
        // TODO: Store locations when connection is unavailable.
        Log.d(TAG, "sendLocation: Sending my location to server.");

        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "sendLocation: No permission to view location.");
            return;
        }
        Location location = new GPSTracker(context).getLocation();
        if (location != null) {
            Log.d(TAG, "sendLocation: lat:" + location.getLatitude() + " lon: " + location.getLongitude());
            new HttpsRequestTask().execute(location.getLatitude(), location.getLongitude());
        } else
            Log.d(TAG, "sendLocation: location is null");
    }

    private static class HttpsRequestTask extends AsyncTask<Double, Void, Void> {
        @Override
        protected Void doInBackground(Double... doubles) {
            if (doubles.length < 2)
                return null;
            double latitude = doubles[0];
            double longitude = doubles[1];

            try {
                Log.d(TAG, "postData: Sending POST.");
                URL url = new URL("https://posttestserver.com/post.php"); // TODO: Change to global
                HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                String parameters = "lat=" + latitude + "&lon=" + longitude;

                DataOutputStream stream = new DataOutputStream(connection.getOutputStream());
                stream.writeBytes(parameters);
                stream.flush();
                stream.close();

                int responseCode = connection.getResponseCode();
                Log.d(TAG, "postData: Response code " + responseCode + ".");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return null;
        }
    }
}
