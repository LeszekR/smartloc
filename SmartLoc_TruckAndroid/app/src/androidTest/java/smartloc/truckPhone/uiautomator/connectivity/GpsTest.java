package smartloc.truckPhone.uiautomator.connectivity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.support.test.InstrumentationRegistry;
import android.support.test.rule.GrantPermissionRule;
import android.support.test.runner.AndroidJUnit4;
import android.support.test.uiautomator.By;
import android.support.test.uiautomator.UiDevice;
import android.support.test.uiautomator.UiObject;
import android.support.test.uiautomator.UiObjectNotFoundException;
import android.support.test.uiautomator.UiSelector;
import android.support.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.AppState;

/**
 * This class contains methods for checking GPS state
 *
 * @author Dominik Kreński
 * @since 05/02/2020
 */
@RunWith(AndroidJUnit4.class)
public class GpsTest {
    private static final String PACKAGE_NAME = "smartloc.truckPhone";
    private static final String PREFERENCES_NAME = "smartloc.truckPhone";
    private static final int LAUNCH_TIMEOUT = 5000;

    private UiDevice device;

    @Rule
    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

    @Before
    public void startMainActivityFromHomeScreen() {
        SharedPreferences preferences = InstrumentationRegistry.getInstrumentation().getTargetContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);

        preferences.edit().putBoolean("firstRun", false).apply();
        preferences.edit().putBoolean("rodoAgreement", true).apply();
        preferences.edit().putString("phoneNumber", "536969171").apply();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.pressHome();

        // Wait for the launcher
        final String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

        // Launch the application
        Context context = InstrumentationRegistry.getInstrumentation().getContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

    }

    @Test
    public void gpsOnTest () {
        try {
            gpsSwitch(State.ON);
            assertTrue(AppState.isGpsOn(Main.getInstance()));
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void gpsOffTest() {
        try {
            gpsSwitch(State.OFF);
            assertFalse(AppState.isGpsOn(Main.getInstance()));
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void gpsSwitch(State state) throws UiObjectNotFoundException {
        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Main.getInstance().startActivity(intent);

        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), LAUNCH_TIMEOUT);
        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));

        switch (state) {
            case ON:
                if (button.getText().equals("OFF"))
                    button.click();
                break;
            case OFF:
                if (button.getText().equals("ON"))
                    button.click();
        }

        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckPhone:id/button_current_order")), LAUNCH_TIMEOUT);
    }
}
