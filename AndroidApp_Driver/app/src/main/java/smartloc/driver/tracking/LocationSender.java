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


//==================================================================================================
public class LocationSender extends BroadcastReceiver {

    public static final String ACTION_PULSE_SERVER_ALARM = "smartloc.driver.ACTION_PULSE_SERVER_ALARM";
    private static final String LOG_TAG = "MyLocationSender";

    //----------------------------------------------------------------------------------------------
    public static Location getLocationToSend() {
        Main main = Main.getInstance();

        // null if disabled, even if we could get the position
        if( !main.getPersistentData().trackingEnabled() )
            return null;

        return main.getLocationTracker().getLocation();
    }

    //----------------------------------------------------------------------------------------------
    //TODO utworzyć tu metodę, która zamiast wysyłania zapisze pozycję do SharedPreferences


    //----------------------------------------------------------------------------------------------
    public static void sendCurrentLocationNow() {
        Location location = getLocationToSend();
        if( location != null )
            Main.getInstance().getSender().sendPosition(location);
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(LOG_TAG, "onReceive: Received alarm.");
        sendCurrentLocationNow();
    }
}
