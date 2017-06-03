package smartloc.driver.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import smartloc.driver.DebugSettings;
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
        extends BaseActivity
        implements ActivityCompat.OnRequestPermissionsResultCallback {
    //Constants
    private static final String LOG_TAG = "MyMainActivity";

    @Override
    protected int getLayoutID() {
        return R.layout.activity_main;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        addDebugButton();
        assureTracking();

        Log.v(LOG_TAG, "MainActivity created.");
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

    private void setLocale(String lang) {
        Util.setLocale(lang);
        Util.refreshActivity(this, R.id.main_content, R.layout.activity_main);
    }

    public void buttonExitOnClick(View view) {
        Log.i(LOG_TAG, "Pressed exit button_menu. Stopping everything.");
        Util.exit();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String permissions[], @NonNull int[] grantResults) {
        if (!Permissions.onRequestPermissionsResult(requestCode, permissions, grantResults)) {
            Log.i(LOG_TAG, "Required permissions not granted. Stopping everything.");
            Util.exit();
        }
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
            TrackingUtility.startTracking();
        else
            TrackingUtility.stopTracking();

        updateTrackingButtonText();
    }

    private void toggleTracking() {
        PersistentData data = Main.getInstance().getPersistentData();

        if (data.trackingEnabled())
            TrackingUtility.stopTracking();
        else
            TrackingUtility.startTracking();

        updateTrackingButtonText();
    }

    private void addDebugButton() {
        if( !DebugSettings.ADD_DEBUG_BUTTON )
            return;

        final MainActivity activity = this;

        Button button = (Button)findViewById(R.id.button_exit);
        button.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                startActivity(new Intent(activity, DebugActivity.class));
                return false;
            }}
        );
    }
}
