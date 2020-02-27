package smartloc.truckPhone.uiautomator.fixer;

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
import android.support.test.uiautomator.UiObjectNotFoundException;
import android.support.test.uiautomator.UiSelector;
import android.support.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertNotNull;

import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.Problems;
import smartloc.truckPhone.utils.TestUtil;

@RunWith(AndroidJUnit4.class)
public class FixTrackingOffTest {

    private static final String PACKAGE_NAME = "smartloc.truckPhone";
    private static final String PREFERENCES_NAME = "smartloc.truckPhone";
    private static final String APP_NAME = "SmartLoc";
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

        // Wait for activity to appear
        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), TestUtil.waitTime(LAUNCH_TIMEOUT));
    }

    @Test
    public void openMainActivityIfAppIsNotVisibleTest() {
        UiObject button = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/button_current_order"));

        try {
            button.click();
            device.wait(Until.hasObject(By.res("smartloc.truckPhone:id/curr_order_title")), LAUNCH_TIMEOUT);
            device.pressHome();
            device.wait(Until.hasObject(By.pkg(device.getLauncherPackageName()).depth(0)), LAUNCH_TIMEOUT);

            ProblemFixer.fix(Problems.TRACKING_OFF);
            device.wait(Until.hasObject(By.res("smartloc.truckPhone:id/button_current_order")), LAUNCH_TIMEOUT);

            UiObject object = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/button_tracking"));

            assertNotNull(object);

        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void openMainActivityIfAppIsVisibleTest() {
        UiObject button = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/button_current_order"));

        try {
            button.click();
            device.wait(Until.hasObject(By.res("smartloc.truckPhone:id/curr_order_title")), LAUNCH_TIMEOUT);

            ProblemFixer.fix(Problems.TRACKING_OFF);
            device.wait(Until.hasObject(By.res("smartloc.truckPhone:id/button_current_order")), LAUNCH_TIMEOUT);

            UiObject object = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/button_tracking"));

            assertNotNull(object);
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }
}
