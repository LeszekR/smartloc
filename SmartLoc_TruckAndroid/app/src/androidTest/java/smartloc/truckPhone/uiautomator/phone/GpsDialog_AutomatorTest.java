package smartloc.truckPhone.uiautomator.phone;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.test.InstrumentationRegistry;
import android.support.test.filters.SdkSuppress;
import android.support.test.rule.GrantPermissionRule;
import android.support.test.runner.AndroidJUnit4;
import android.support.test.uiautomator.By;
import android.support.test.uiautomator.UiDevice;
import android.support.test.uiautomator.UiObject2;
import android.support.test.uiautomator.UiObjectNotFoundException;
import android.support.test.uiautomator.UiScrollable;
import android.support.test.uiautomator.UiSelector;
import android.support.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.TestUtil;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertThat;

/**
 * This class contains methods for testing if GpsDialogFragment works properly.
 * Before test it is necessary to turn off GPS manually, because I haven't found method to do this programmatically yet
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-07-08
 */
@RunWith(AndroidJUnit4.class)
@SdkSuppress(minSdkVersion = 15)
public class GpsDialog_AutomatorTest {

    private static final String PACKAGE_NAME = "smartloc.truckPhone";
    private static final String PREFERENCES_NAME = "smartloc.truckPhone";
    private static final String APP_NAME = "SmartLoc";
    private static final int LAUNCH_TIMEOUT = 5000;

    private UiDevice device;

    @Rule
    public GrantPermissionRule runtimePermissionRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

    @Before
    public void startMainActivityFromHomeScreen() {
        SharedPreferences preferences = InstrumentationRegistry.getInstrumentation().getTargetContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);

        preferences.edit().putBoolean("firstRun", true).apply();
        preferences.edit().putBoolean("rodoAgreement", true).apply();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

        // Start application from Home screen
        device.pressHome();

        // Wait for the launcher
        final String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

        // Launch the application
        Context context = InstrumentationRegistry.getInstrumentation().getContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);

        context.startActivity(intent);

        // Wait for activity to appear
        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), TestUtil.waitTime(LAUNCH_TIMEOUT));
    }

    @Test
    public void shouldShowGpsDialogOnlyOnce() {
        List<UiObject2> objects;

        // Check if GPS dialog is displayed
        objects = device.findObjects(By.text(InstrumentationRegistry.getTargetContext().getString(R.string.gps_ok_button_text)));

        assertThat(objects, hasSize(1));
        objects.clear();

        // Simulate unexpected behavior
        device.pressHome();

        try {
            // Back to application
            TestUtil.returnToApplication(device, APP_NAME, TestUtil.waitTime(LAUNCH_TIMEOUT));
            device.wait(Until.hasObject(By.text("GPS")), TestUtil.waitTime(LAUNCH_TIMEOUT));

            objects = device.findObjects(By.text(InstrumentationRegistry.getTargetContext().getString(R.string.gps_ok_button_text)));
            assertThat(objects, hasSize(1));
            objects.clear();
        }catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void shouldShowDialogIfGpsWasNotEnabledByUserInSettingPane() {
        List<UiObject2> objects;

        objects = device.findObjects(By.text(InstrumentationRegistry.getTargetContext().getString(R.string.gps_ok_button_text)));

        objects.get(0).click();
        device.wait(Until.hasObject(By.pkg("com.android.settings")), TestUtil.waitTime(LAUNCH_TIMEOUT));

        device.pressBack();

        device.wait(Until.hasObject(By.text("GPS")), TestUtil.waitTime(LAUNCH_TIMEOUT));

        objects = device.findObjects(By.text(InstrumentationRegistry.getTargetContext().getString(R.string.gps_ok_button_text)));

        assertThat(objects, hasSize(1));
    }

    @Test
    public void shouldNotShowDialogIfGpsWasEnabledByUserInSettingsPane() {
        List<UiObject2> objects;

        objects = device.findObjects(By.text(InstrumentationRegistry.getTargetContext().getString(R.string.gps_ok_button_text)));

        objects.get(0).click();

        device.wait(Until.hasObject(By.pkg("com.android.settings")), TestUtil.waitTime(LAUNCH_TIMEOUT));

        objects = device.findObjects(By.clazz("android.widget.Switch"));

        if (objects.get(0).getText().equalsIgnoreCase("OFF")) {
            objects.get(0).click();
        }

        // Return to the application
        objects.clear();
        device.pressBack();

        // Check if dialog is not visible
        final String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), TestUtil.waitTime(LAUNCH_TIMEOUT));

        objects = device.findObjects(By.text("GPS"));
        assertThat(objects, hasSize(0));

        objects.clear();

        // Restore GPS to disabled state
        device.pressHome();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

        // Open apps
        objects = device.findObjects(By.desc("All apps"));


        objects.get(0).click();
        device.wait(Until.hasObject(By.clazz("android.widget.TextView")), TestUtil.waitTime(LAUNCH_TIMEOUT));

        try {
            UiScrollable scrollable = new UiScrollable(new UiSelector().scrollable(true));

            scrollable.scrollIntoView(new UiSelector().description("Settings"));

            objects = device.findObjects(By.desc("Settings"));
            objects.get(0).click();

            scrollable = new UiScrollable(new UiSelector().scrollable(true));
            scrollable.scrollIntoView(new UiSelector().text("Location"));

            objects = device.findObjects(By.text("Location"));
            objects.get(0).click();

            objects = device.findObjects(By.clazz("android.widget.Switch"));

            if (objects.get(0).getText().equalsIgnoreCase("ON")) {
                objects.get(0).click();
            }
        } catch(UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }
}
