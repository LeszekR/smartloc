package smartloc.driver.tracking;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.SystemClock;
import android.support.annotation.Nullable;
import android.util.Log;

import smartloc.driver.Main;


//==================================================================================================
public class MonitorService extends Service {

    public static final String LOG_TAG = "MyMonitorService";
    private static final int ALARM_PERIOD_IN_MINUTES = 1; // TODO: Change to global
    private AlarmManager alarmManager;
    private PendingIntent alarmIntent;


    // PUBLIC
    //==============================================================================================
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }


    //----------------------------------------------------------------------------------------------
    @Override
    public void onCreate() {
        Log.d(LOG_TAG, "onCreate: Created monitor.");
        super.onCreate();
        alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent intent = new Intent(LocationSender.ACTION_PULSE_SERVER_ALARM);
        alarmIntent = PendingIntent.getBroadcast(this, 0, intent, 0);
    }


    //----------------------------------------------------------------------------------------------
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (Main.getInstance().getPersistentData().trackingEnabled()) {
            Log.d(LOG_TAG, "onStartCommand: Started monitor.");
            super.onStartCommand(intent, flags, startId);
            setAlarm();
        }
        else
            Log.d(LOG_TAG, "onStartCommand: Monitoring disabled.");

        return START_STICKY;
    }


    // PRIVATE
    //==============================================================================================
    private void setAlarm() {
        Log.d(LOG_TAG, "setAlarm: Alarm set.");
        alarmManager.setInexactRepeating(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + 5000,
                60000 * ALARM_PERIOD_IN_MINUTES,
                alarmIntent
        );
    }
}
