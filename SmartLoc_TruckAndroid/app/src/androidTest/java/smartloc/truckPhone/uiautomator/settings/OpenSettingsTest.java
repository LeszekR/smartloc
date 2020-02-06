package smartloc.truckPhone.uiautomator.settings;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.test.InstrumentationRegistry;
import android.support.test.rule.GrantPermissionRule;
import android.support.test.runner.AndroidJUnit4;
import android.support.test.uiautomator.By;
import android.support.test.uiautomator.UiDevice;
import android.support.test.uiautomator.UiObject;
import android.support.test.uiautomator.UiSelector;
import android.support.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertNotNull;

import smartloc.truckPhone.utils.PhoneSettings;
import smartloc.truckPhone.utils.Util;

/**
 * This class contains methods that test opening various device settings
 *
 * @author Dominik Kreński
 * @since 06/02/2020
 */
@RunWith(AndroidJUnit4.class)
public class OpenSettingsTest {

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
    public void wifiSettingsTest() {
        Util.openPhoneSettings(PhoneSettings.WIFI);
        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), LAUNCH_TIMEOUT);

        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));

        assertNotNull(button);
    }

    @Test
    public void mobileSettingsTest() {
        Util.openPhoneSettings(PhoneSettings.MOBILE_DATA);
        device.wait(Until.hasObject(By.res("com.android.settings:id/icon")), LAUNCH_TIMEOUT);

        UiObject icon = device.findObject(new UiSelector().resourceId("com.android.settings:id/icon"));

        assertNotNull(icon);
    }

    @Test
    public void roamingSettingsTest() {
        Util.openPhoneSettings(PhoneSettings.ROAMING);
        device.wait(Until.hasObject(By.res("android:id/checkbox")), LAUNCH_TIMEOUT);

        UiObject checkbox = device.findObject(new UiSelector().resourceId("android:id/checkbox"));

        assertNotNull(checkbox);
    }

    @Test
    public void locationSettingsTest() {
        Util.openPhoneSettings(PhoneSettings.LOCATION);
        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), LAUNCH_TIMEOUT);

        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));

        assertNotNull(button);
    }

    @Test
    public void appPermissionsSettingsTest() {
        Util.openPhoneSettings(PhoneSettings.PERMISSIONS);
        device.wait(Until.hasObject(By.text("SmartLoc")), LAUNCH_TIMEOUT);

        UiObject text = device.findObject(new UiSelector().text("SmartLoc"));

        assertNotNull(text);
    }

    @Test
    public void appNotificationsSettingsTest() {
        Util.openPhoneSettings(PhoneSettings.NOTIFICATIONS);
        device.wait(Until.hasObject(By.text("SmartLoc")), LAUNCH_TIMEOUT);

        UiObject text = device.findObject(new UiSelector().text("SmartLoc"));

        assertNotNull(text);
    }
}
