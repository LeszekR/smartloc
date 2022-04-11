//package smartloc.truckphone.OLD_TESTS.phone;
//
//import android.Manifest;
//import android.content.Context;
//import android.content.SharedPreferences;
//
//import org.junit.Before;
//import org.junit.Ignore;
//import org.junit.Rule;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import java.util.List;
//
//import androidx.test.InstrumentationRegistry;
//import androidx.test.ext.junit.runners.AndroidJUnit4;
//import androidx.test.filters.SdkSuppress;
//import androidx.test.rule.GrantPermissionRule;
//import androidx.test.uiautomator.By;
//import androidx.test.uiautomator.UiDevice;
//import androidx.test.uiautomator.UiObject2;
//import androidx.test.uiautomator.UiObjectNotFoundException;
//import androidx.test.uiautomator.UiScrollable;
//import androidx.test.uiautomator.UiSelector;
//import androidx.test.uiautomator.Until;
//import smartloc.truckphone.R;
//import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto;
//
//import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
//import static org.hamcrest.Matchers.hasSize;
//import static org.junit.Assert.assertThat;
//import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PREFERENCES_NAME;
//import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTimeMs;
//
///**
// * This class contains methods for testing if GpsDialogFragment works properly.
// * Before test it is necessary to turn off GPS manually, because I haven't found method to do this programmatically yet
// *
// * @author Dominik Kreński
// * @version 1.0
// * @since 2019-07-08
// */
//@RunWith(AndroidJUnit4.class)
//@SdkSuppress(minSdkVersion = 18)
//public class GpsDialog_AutomatorTest extends InstrTestBase {
//
//    private UiDevice device;
//
//    Context context = getInstrumentation().getContext();
//
//    @Rule
//    public GrantPermissionRule runtimePermissionRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
//            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
//            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
//            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
//            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);
//
//    @Before
//    public void startMainActivityFromHomeScreen() {
//        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
//
//        preferences.edit().putBoolean("firstRun", true).apply();
//        preferences.edit().putBoolean("rodoAgreement", true).apply();
//
////        // Initialize UiDevice instance
////        device = UiDevice.getInstance(getInstrumentation());
////
////        // Start application from Home screen
////        device.pressHome();
////
////        // Wait for the launcher
////        final String launcherPackage = device.getLauncherPackageName();
////        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), waitTimeMs());
////
////        // Launch the application
////        Context context = getInstrumentation().getContext();
////        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME)
////                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
////
////        context.startActivity(intent);
////
////        // Wait for activity to appear
////        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), waitTimeMs());
//    }
//
//    @Ignore("Restore or remove when app is fully implemented and MainLoop works")
//    @Test
//    public void shouldShowGpsDialogOnlyOnce() {
//        // TODO 3: restore or remove the test once app full functionality is implemented
//        List<UiObject2> objects;
//
//        // Check if GPS dialog is displayed
//        objects = device.findObjects(By.text(InstrumentationRegistry.getTargetContext().getString(R.string.gps_ok_button_text)));
//
//        assertThat(objects, hasSize(1));
//        objects.clear();
//
//        // Simulate unexpected behavior
//        device.pressHome();
//
//        try {
//            // Back to application
//            uiReturnToApplicationFromRecent(device);
//            device.wait(Until.hasObject(By.text("GPS")), waitTimeMs());
//
//            objects = device.findObjects(By.text(InstrumentationRegistry.getTargetContext().getString(R.string.gps_ok_button_text)));
//            assertThat(objects, hasSize(1));
//            objects.clear();
//        } catch (Exception ex) {
//            System.out.println(ex.getMessage());
//        }
//    }
//
//    @Ignore("Restore or remove when app is fully implemented and MainLoop works")
//    @Test
//    public void shouldShowDialogIfGpsWasNotEnabledByUserInSettingPane() {
//        // TODO 3: restore the test once app full functionality is implemented
//        List<UiObject2> objects;
//
//        objects = device.findObjects(By.text(InstrumentationRegistry.getTargetContext().getString(R.string.gps_ok_button_text)));
//
//        objects.get(0).click();
//        device.wait(Until.hasObject(By.pkg("com.android.settings")), waitTimeMs());
//
//        device.pressBack();
//
//        device.wait(Until.hasObject(By.text("GPS")), waitTimeMs());
//
//        objects = device.findObjects(By.text(InstrumentationRegistry.getTargetContext().getString(R.string.gps_ok_button_text)));
//
//        assertThat(objects, hasSize(1));
//    }
//
//    @Ignore("Restore or remove when app is fully implemented and MainLoop works")
//    @Test
//    public void shouldNotShowDialogIfGpsWasEnabledByUserInSettingsPane() throws UiObjectNotFoundException {
//        // TODO 3: restore the test once app full functionality is implemented
//        List<UiObject2> objects;
//
//        objects = device.findObjects(By.text(InstrumentationRegistry.getTargetContext().getString(R.string.gps_ok_button_text)));
//
//        objects.get(0).click();
//
//        device.wait(Until.hasObject(By.pkg("com.android.settings")), waitTimeMs());
//
//        objects = device.findObjects(By.clazz("android.widget.Switch"));
//
//        if (objects.get(0).getText().equalsIgnoreCase("OFF"))
//            objects.get(0).click();
//
//        // Return to the application
//        objects.clear();
//        device.pressBack();
//
//        // Check if dialog is not visible
//        final String launcherPackage = device.getLauncherPackageName();
//        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), waitTimeMs());
//
//        objects = device.findObjects(By.text("GPS"));
//        assertThat(objects, hasSize(0));
//
//        objects.clear();
//
//        // Restore GPS to disabled state
//        device.pressHome();
//        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), waitTimeMs());
//
//        // Open apps
//        objects = device.findObjects(By.desc("All apps"));
//        objects.get(0).click();
//        device.wait(Until.hasObject(By.clazz("android.widget.TextView")), waitTimeMs());
//
//        UiScrollable scrollable = new UiScrollable(new UiSelector().scrollable(true));
//        scrollable.scrollIntoView(new UiSelector().description("Settings"));
//
//        objects = device.findObjects(By.desc("Settings"));
//        objects.get(0).click();
//
//        scrollable = new UiScrollable(new UiSelector().scrollable(true));
//        scrollable.scrollIntoView(new UiSelector().text("Location"));
//
//        objects = device.findObjects(By.text("Location"));
//        objects.get(0).click();
//
//        objects = device.findObjects(By.clazz("android.widget.Switch"));
//
//        if (objects.get(0).getText().equalsIgnoreCase("ON"))
//            objects.get(0).click();
//    }
//}
