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
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertNotNull;
import static smartloc.truckphone.utils.InstrTestUtils.PACKAGE_NAME;
import static smartloc.truckphone.utils.InstrTestUtils.PREFERENCES_NAME;
import static smartloc.truckphone.utils.InstrTestUtils.waitTime;

@RunWith(AndroidJUnit4.class)
@SdkSuppress(minSdkVersion = 18)
public class FixTrackingOffTest {

    // TODO 9: TEST: fix, restore or remove OLD TEST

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
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), waitTime());

        // Launch the application
        Context context = getInstrumentation().getContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        // Wait for activity to appear
        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), waitTime());
    }

    @Test
    public void openMainActivityIfAppIsNotVisibleTest() {
        UiObject button = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_current_order"));

        try {
            button.click();
            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/curr_order_title")), waitTime());
            device.pressHome();
            device.wait(Until.hasObject(By.pkg(device.getLauncherPackageName()).depth(0)), waitTime());

            problemFixer.fix(EProblem.TRACKING_OFF);
            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());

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
            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/curr_order_title")), waitTime());

            problemFixer.fix(EProblem.TRACKING_OFF);
            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());

            UiObject object = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_tracking"));

            assertNotNull(object);
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }
}
