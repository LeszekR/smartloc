package smartloc.driver.activities;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import smartloc.driver.LanguageCodes;
import smartloc.driver.Main;
import smartloc.driver.Permissions;
import smartloc.driver.PersistentData;
import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.tracking.LocationSender;
import smartloc.driver.tracking.MonitorService;

public class MainActivity
        extends AppCompatActivity
        implements ActivityCompat.OnRequestPermissionsResultCallback {
    //Constants
    private static final String LOG_TAG = "MyMainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Main.getInstance().checkLateInit(this);

        assureTracking();
        updateTrackingButtonText();

        Log.v(LOG_TAG, "MainActivity created.");
    }

    public void setLocale(String lang) {
        Util.setLocale(lang);
        recreate();
    }

    public void buttonPLOnClick(View view) {
        setLocale(LanguageCodes.POLISH);
    }

    public void buttonEnOnClick(View view) {
        setLocale(LanguageCodes.ENGLISH);
    }

    public void buttonFrOnClick(View view) {
        setLocale(LanguageCodes.FRENCH);
    }

    public void buttonDeOnClick(View view) {
        setLocale(LanguageCodes.GERMAN);
    }

    public void buttonCurrentOrderOnClick(View view) {
        startActivity(new Intent(this, CurrentOrderActivity.class));
    }

    public void buttonAllOrdersOnClick(View view) {
        startActivity(new Intent(this, AllOrdersActivity.class));
    }

    public void buttonDrivingStyleOnClick(View view) {
        startActivity(new Intent(this, DrivingStyleActivity.class));
    }

    public void buttonTrackingOnClick(View view) {
        toggleTracking();
        updateTrackingButtonText();
    }

    private void stopTracking() {
        PersistentData data = Main.getInstance().getPersistentData();

        Log.i(LOG_TAG, "Stopping tracking.");
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent intent = new Intent(LocationSender.ACTION_PULSE_SERVER_ALARM);
        PendingIntent alarmIntent = PendingIntent.getBroadcast(this, 0, intent, 0);
        alarmManager.cancel(alarmIntent);
        Intent intentService = new Intent(this, MonitorService.class);
        stopService(intentService);

        // remove status bar icon
        ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).cancel(1);
    }

    private void startTracking() {
        PersistentData data = Main.getInstance().getPersistentData();

        Log.i(LOG_TAG, "Starting tracking.");
        Intent intentService = new Intent(this, MonitorService.class);
        startService(intentService);

        // add status bar icon
        Notification notification = new Notification(android.R.drawable.stat_notify_sync_noanim,
                Util.translate(R.string.app_name),
                System.currentTimeMillis());
        notification.flags |= Notification.FLAG_NO_CLEAR | Notification.FLAG_ONGOING_EVENT;
        NotificationManager notifier = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        notifier.notify(1, notification);
    }

    public void buttonExitOnClick(View view) {
        Log.i(LOG_TAG, "Pressed exit button. Stopping everything.");
        exit();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String permissions[], @NonNull int[] grantResults) {
        if (!Permissions.onRequestPermissionsResult(requestCode, permissions, grantResults)) {
            Log.i(LOG_TAG, "Required permissions not granted. Stopping everything.");
            exit();
        }
    }

    private void exit() {
        stopTracking();
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(1);
    }

    private void updateTrackingButtonText() {
        final Button trackingButton = (Button) findViewById(R.id.button_tracking);

        if (Main.getInstance().getPersistentData().trackingEnabled())
            trackingButton.setText(R.string.button_tracking_disable);
        else
            trackingButton.setText(R.string.button_tracking_enable);
    }

    private void assureTracking() {
        PersistentData data = Main.getInstance().getPersistentData();
        if (data.trackingEnabled())
            startTracking();
        else
            stopTracking();
    }

    private void toggleTracking() {
        PersistentData data = Main.getInstance().getPersistentData();

        if (data.trackingEnabled()) {
            stopTracking();
            data.setTrackingEnabled(false);
        } else {
            startTracking();
            data.setTrackingEnabled(true);
        }
    }
}
