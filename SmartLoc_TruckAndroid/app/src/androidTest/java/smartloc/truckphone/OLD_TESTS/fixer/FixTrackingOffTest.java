package smartloc.truckphone.OLD_TESTS.fixer;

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
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.utils.InstrTestUtils;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertNotNull;

@RunWith(AndroidJUnit4.class)
@SdkSuppress(minSdkVersion = 18)
public class FixTrackingOffTest {

    // TODO TEST: fix, restore or remove OLD TEST

    private static final String PACKAGE_NAME = "smartloc.truckphone";
    private static final String PREFERENCES_NAME = "smartloc.truckphone";
    private static final String APP_NAME = "SmartLoc";
    private static final int LAUNCH_TIMEOUT = 5000;

    private UiDevice device;

    Context context = getInstrumentation().getContext();
    AppState appState = ((Main) context).appGraph.appState();
    ProblemFixer  problemFixer = ((Main) context).appGraph.problemFixer();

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

        // Wait for activity to appear
        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), InstrTestUtils.waitTime());
    }

    @Test
    public void openMainActivityIfAppIsNotVisibleTest() {
        UiObject button = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_current_order"));

        try {
            button.click();
            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/curr_order_title")), LAUNCH_TIMEOUT);
            device.pressHome();
            device.wait(Until.hasObject(By.pkg(device.getLauncherPackageName()).depth(0)), LAUNCH_TIMEOUT);

            problemFixer.fix(EProblem.TRACKING_OFF);
            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), LAUNCH_TIMEOUT);

            UiObject object = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_tracking"));

            assertNotNull(object);

        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void openMainActivityIfAppIsVisibleTest() {
        UiObject button = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_current_order"));

        try {
            button.click();
            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/curr_order_title")), LAUNCH_TIMEOUT);

            problemFixer.fix(EProblem.TRACKING_OFF);
            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), LAUNCH_TIMEOUT);

            UiObject object = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_tracking"));

            assertNotNull(object);
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }
}
