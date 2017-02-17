package smartloc.driver.activities;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Locale;

import smartloc.driver.LanguageCodes;
import smartloc.driver.Main;
import smartloc.driver.Permissions;
import smartloc.driver.PersistentData;
import smartloc.driver.R;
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

        Permissions.checkPermissions(this);

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        if (googleApiAvailability.isGooglePlayServicesAvailable(this) != ConnectionResult.SUCCESS)
            googleApiAvailability.makeGooglePlayServicesAvailable(this);

        FirebaseMessaging.getInstance().subscribeToTopic("deliveries");
        Intent intent = new Intent(this, MonitorService.class);
        startService(intent);

        final Button trackingButton = (Button) findViewById(R.id.button_tracking);
        if (Main.getInstance().getPersistentData().trackingEnabled())
            trackingButton.setText(R.string.button_tracking_disable);
        else
            trackingButton.setText(R.string.button_tracking_enable);

        Log.v(LOG_TAG, "MainActivity created.");
    }

    @Override
    protected void onResume() {
        super.onResume();

        PersistentData data = Main.getInstance().getPersistentData();

        if (data.isFirstRun()) {
            // todo: create dialog

            data.setFirstRun(false);
        }
    }

    public void setLocale(String lang) {
        Locale newLocale = new Locale(lang);
        Resources res = getResources();
        DisplayMetrics dm = res.getDisplayMetrics();
        Configuration conf = res.getConfiguration();
        conf.locale = newLocale;
        res.updateConfiguration(conf, dm);
        Intent refresh = getIntent();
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
        final Button button = (Button) findViewById(R.id.button_tracking);
        PersistentData data = Main.getInstance().getPersistentData();
        if (data.trackingEnabled()) {
            stopTracking();
            data.setTrackingEnabled(false);
            button.setText(R.string.button_tracking_enable);
        } else {
            startTracking();
            data.setTrackingEnabled(true);
            button.setText(R.string.button_tracking_disable);
        }
    }

    private void stopTracking() {
        Log.i(LOG_TAG, "Stopping tracking.");
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent intent = new Intent(LocationSender.ACTION_PULSE_SERVER_ALARM);
        PendingIntent alarmIntent = PendingIntent.getBroadcast(this, 0, intent, 0);
        alarmManager.cancel(alarmIntent);
        Intent intentService = new Intent(this, MonitorService.class);
        stopService(intentService);
    }

    private void startTracking() {
        Log.i(LOG_TAG, "Starting tracking.");
        Intent intentService = new Intent(this, MonitorService.class);
        startService(intentService);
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
}
