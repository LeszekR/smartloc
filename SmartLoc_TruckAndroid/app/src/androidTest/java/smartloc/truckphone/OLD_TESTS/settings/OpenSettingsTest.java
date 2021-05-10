package smartloc.truckphone.OLD_TESTS.settings;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.SdkSuppress;
import androidx.test.rule.GrantPermissionRule;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.globals.utils.EPhoneSettings;
import smartloc.truckphone.globals.utils.Util;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertNotNull;

/**
 * This class contains methods that test opening various device settings
 *
 * @author Dominik Kreński
 * @since 06/02/2020
 */
@RunWith(AndroidJUnit4.class)
@SdkSuppress(minSdkVersion = 18)
public class OpenSettingsTest {

    // TODO TEST: fix, restore or remove OLD TEST

    private static final String PACKAGE_NAME = "smartloc.truckphone";
    private static final String PREFERENCES_NAME = "smartloc.truckphone";
    private static final int LAUNCH_TIMEOUT = 5000;

    private UiDevice device;

    Context context = getInstrumentation().getContext();
//    AppState appState = ((Main) context).appGraph.appState();
    Util util = ((Main) context).appGraph.util();

    @Rule
    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

    @Before
    public void startMainActivityFromHomeScreen() {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);

        preferences.edit().putBoolean("firstRun", false).apply();
        preferences.edit().putBoolean("rodoAgreement", true).apply();
        preferences.edit().putString("phoneNumber", "536969171").apply();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(getInstrumentation());
        device.pressHome();

        // Wait for the launcher
        final String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

        // Launch the application
        Context context = getInstrumentation().getContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

    }

    @Test
    public void wifiSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.WIFI);
        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), LAUNCH_TIMEOUT);

        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));

        assertNotNull(button);
    }

    @Test
    public void mobileSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.MOBILE_DATA);
        device.wait(Until.hasObject(By.res("com.android.settings:id/icon")), LAUNCH_TIMEOUT);

        UiObject icon = device.findObject(new UiSelector().resourceId("com.android.settings:id/icon"));

        assertNotNull(icon);
    }

    @Test
    public void roamingSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.ROAMING);
        device.wait(Until.hasObject(By.res("android:id/checkbox")), LAUNCH_TIMEOUT);

        UiObject checkbox = device.findObject(new UiSelector().resourceId("android:id/checkbox"));

        assertNotNull(checkbox);
    }

    @Test
    public void locationSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.LOCATION);
        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), LAUNCH_TIMEOUT);

        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));

        assertNotNull(button);
    }

    @Test
    public void appPermissionsSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.PERMISSIONS);
        device.wait(Until.hasObject(By.text("SmartLoc")), LAUNCH_TIMEOUT);

        UiObject text = device.findObject(new UiSelector().text("SmartLoc"));

        assertNotNull(text);
    }

    @Test
    public void appNotificationsSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.NOTIFICATIONS);
        device.wait(Until.hasObject(By.text("SmartLoc")), LAUNCH_TIMEOUT);

        UiObject text = device.findObject(new UiSelector().text("SmartLoc"));

        assertNotNull(text);
    }
}
