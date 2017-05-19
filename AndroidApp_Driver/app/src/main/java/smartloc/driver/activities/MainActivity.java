package smartloc.driver.activities;

import android.app.AlertDialog;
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
import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.dialogs.NetworkErrorDialog;
import smartloc.driver.dialogs.PhoneNumberDialog;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.tracking.TrackingUtility;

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

        Log.v(LOG_TAG, "MainActivity created.");
    }

    @Override
    protected void onResume() {
        super.onResume();

        final PersistentData data = Main.getInstance().getPersistentData();

        int statusCode = data.getLastNetworkSendStatusCode();


        if (Util.getPhoneNumber() == null) {
            AlertDialog phoneNumberDialog = PhoneNumberDialog.newInstance(this);
            phoneNumberDialog.show();
        }

        if (statusCode != 200) {
            String response = data.getLastNetworkSendResponse();

            AlertDialog networkErrorDialog = NetworkErrorDialog.newInstance(this, statusCode, response);
            networkErrorDialog.show();

            data.setLastNetworkSendStatusCode(200); // Assume now everything will be OK
            data.setLastNetworkSendResponse(null);
        }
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
    }

    private void restartActivity() {
        Intent intent = getIntent();
        finish();
        startActivity(intent);
    }

    private void setLocale(String lang) {
        Util.setLocale(lang);
        restartActivity();
    }

    public void buttonExitOnClick(View view) {
        Log.i(LOG_TAG, "Pressed exit button_menu. Stopping everything.");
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
        TrackingUtility.stopTracking(this);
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
            TrackingUtility.startTracking(this);
        else
            TrackingUtility.stopTracking(this);

        updateTrackingButtonText();
    }

    private void toggleTracking() {
        PersistentData data = Main.getInstance().getPersistentData();

        if (data.trackingEnabled())
            TrackingUtility.stopTracking(this);
        else
            TrackingUtility.startTracking(this);

        updateTrackingButtonText();
    }
}
