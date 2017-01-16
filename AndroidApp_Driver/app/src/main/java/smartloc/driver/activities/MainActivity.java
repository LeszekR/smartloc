package smartloc.driver.activities;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Locale;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.tracking.LocationSender;
import smartloc.driver.tracking.MonitorService;

public class MainActivity extends AppCompatActivity {
    //Constants
    private static final String LogTag = "MyMainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        if (googleApiAvailability.isGooglePlayServicesAvailable(this) != ConnectionResult.SUCCESS)
            googleApiAvailability.makeGooglePlayServicesAvailable(this);

        FirebaseMessaging.getInstance().subscribeToTopic("deliveries");
        Intent intent = new Intent(this, MonitorService.class);
        startService(intent);

        Log.v(LogTag, "MainActivity created.");
    }

    @Override
    protected void onResume() {
        super.onResume();

        SharedPreferences prefs = Main.getInstance().getSharedPreferences();

        if (prefs.getBoolean("firstRun", true)) {
            // todo: create dialog

            prefs.edit().putBoolean("firstRun", false).apply();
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
        setLocale("pl");
    }

    public void buttonEnOnClick(View view) {
        setLocale("en");
    }

    public void buttonFrOnClick(View view) {
        setLocale("fr");
    }

    public void buttonDeOnClick(View view) {
        setLocale("de");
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

    public void buttonGPSOnClick(View view) {
    }

    public void buttonExitOnClick(View view) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent intent = new Intent(LocationSender.ACTION_PULSE_SERVER_ALARM);
        PendingIntent alarmIntent = PendingIntent.getBroadcast(this, 0, intent, 0);
        alarmManager.cancel(alarmIntent);
        Intent intentService = new Intent(this, MonitorService.class);
        stopService(intentService);

        Log.d(LogTag, "Pressed exit button. Stopping everything.");

        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(1);
    }
}
