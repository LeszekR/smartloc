//package smartloc.uiautomator.connectivity;
//
//import android.Manifest;
//import android.content.Context;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.provider.Settings;
//
//import org.junit.Before;
//import org.junit.Rule;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import java.util.List;
//
//import androidx.test.core.app.ApplicationProvider;
//import androidx.test.ext.junit.runners.AndroidJUnit4;
//import androidx.test.filters.SdkSuppress;
//import androidx.test.rule.GrantPermissionRule;
//import androidx.test.uiautomator.By;
//import androidx.test.uiautomator.UiDevice;
//import androidx.test.uiautomator.UiObject2;
//import androidx.test.uiautomator.UiObjectNotFoundException;
//import androidx.test.uiautomator.Until;
//import smartloc.main.controller.main.Main;
//import smartloc.main.controller.main.AppState;
//import smartloc.utils.InstrTestUtils;
//
//import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
//import static org.junit.Assert.assertFalse;
//import static org.junit.Assert.assertTrue;
//
//@RunWith(AndroidJUnit4.class)
//@SdkSuppress(minSdkVersion = 18)
//public class GsmTest {
//
//    private static final String PACKAGE_NAME = "smartloc.truckPhone";
//    private static final String PREFERENCES_NAME = "smartloc.truckPhone";
//    private static final int LAUNCH_TIMEOUT = 5000;
//
//    private UiDevice device;
//
//    private Context context;
//    private AppState appState;
//
//    @Rule
//    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
//            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
//            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
//            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
//            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);
//
//    @Before
//    public void startMainActivityFromHomeScreen() {
//        context = ApplicationProvider.getApplicationContext();
//        appState = ((Main)context).appGraph.appState();
//
//        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
//        preferences.edit().putBoolean("firstRun", false).apply();
//        preferences.edit().putBoolean("rodoAgreement", true).apply();
//        preferences.edit().putString("phoneNumber", "536969171").apply();
//
//        // Initialize UiDevice instance
//        device = UiDevice.getInstance(getInstrumentation());
//        device.pressHome();
//
//        // Wait for the launcher
//        final String launcherPackage = device.getLauncherPackageName();
//        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
//
//        // Launch the application
//        Context context = getInstrumentation().getContext();
//        Intent intent = context
//                .getPackageManager()
//                .getLaunchIntentForPackage(PACKAGE_NAME)
//                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
//        context.startActivity(intent);
//
//        // Wait for activity to appear
//        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), InstrTestUtils.waitTime(LAUNCH_TIMEOUT));
//    }
//
//    @Test
//    public void gsmOffTest() {
//        try {
//            gsmSwitch(SwitchState.OFF);
//            assertFalse(appState.isGpsOn());
//        } catch (UiObjectNotFoundException ex) {
//            System.out.println(ex.getMessage());
//        }
//    }
//
//    @Test
//    public void gsmOnTest() {
//        try {
//            gsmSwitch(SwitchState.ON);
//            assertTrue(appState.isGpsOn());
//        } catch (UiObjectNotFoundException ex) {
//            System.out.println(ex.getMessage());
//        }
//    }
//
//    private void gsmSwitch(SwitchState state) throws UiObjectNotFoundException {
//        Intent intent = new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        context.startActivity(intent);
//        device.wait(Until.hasObject(By.res("com.android.settings:id/switchWidget")), LAUNCH_TIMEOUT);
//        List<UiObject2> listSwitch = device.findObjects(By.res("com.android.settings:id/switchWidget"));
//
//        switch (state) {
//            case ON:
//                if (listSwitch.get(3).getText().equals("OFF"))
//                    listSwitch.get(3).click();
//                break;
//            case OFF:
//                if (listSwitch.get(3).getText().equals("ON"))
//                    listSwitch.get(3).click();
//                break;
//        }
//
//        device.pressBack();
//        device.wait(Until.hasObject(By.res("smartloc.truckPhone:id/button_current_order")), LAUNCH_TIMEOUT);
//    }
//}
//
//enum SwitchState {
//    ON, OFF
//}
