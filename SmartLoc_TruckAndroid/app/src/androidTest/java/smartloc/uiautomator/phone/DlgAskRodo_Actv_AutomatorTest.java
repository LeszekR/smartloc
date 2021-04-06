//package smartloc.uiautomator.phone;
//
//import android.Manifest;
//import android.content.Context;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.os.RemoteException;
//
//import org.junit.Before;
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
//import androidx.test.uiautomator.UiObject;
//import androidx.test.uiautomator.UiObject2;
//import androidx.test.uiautomator.UiObjectNotFoundException;
//import androidx.test.uiautomator.UiSelector;
//import androidx.test.uiautomator.Until;
//import smartloc.truckPhone.R;
//import smartloc.utils.InstrTestUtils;
//
//import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
//import static org.hamcrest.Matchers.comparesEqualTo;
//import static org.hamcrest.Matchers.hasSize;
//import static org.junit.Assert.assertThat;
//
//
///**
// * This class contains method that is used for testing if DlgAskPhoneFrag is displayed properly
// * on the screen and that it stores phone number in SharedPreferences
// *
// * @author Dominik Kreński
// * @version 1.0
// * @since 2019-02-20
// */
//@RunWith(AndroidJUnit4.class)
//@SdkSuppress(minSdkVersion = 18)
//public class DlgAskRodo_Actv_AutomatorTest {
//
//    private static final String PACKAGE_NAME = "smartloc.truckPhone";
//    private static final String PREFERENCES_NAME = "smartloc.truckPhone";
//    private static final String APP_NAME = "SmartLoc";
//    private static final int LAUNCH_TIMEOUT = 5000;
//
//    private UiDevice device;
//
//    Context context = getInstrumentation().getContext();
//
//
//    // RULES
//    //==============================================================================================
//    @Rule
//    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
//            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
//            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
//            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
//            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);
//
//
//    // SET APP STATE
//    //==============================================================================================
//    @Before
//    public void startMainActivityFromHomeScreen() {
//        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
//
//        preferences.edit().putBoolean("firstRun", true).apply();
//        preferences.edit().putBoolean("rodoAgreement", false).apply();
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
//        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME)
//                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
//        context.startActivity(intent);
//
//        // Wait for activity to appear
//        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), InstrTestUtils.waitTime(LAUNCH_TIMEOUT));
//    }
//
//
//    // TESTS
//    //==============================================================================================
//    @Test
//    public void shouldShowRodoActivity() {
//
//        Context context = InstrumentationRegistry.getTargetContext();
//        List<UiObject2> objectList;
//
//        // Check if RODO ACTIVITY is displayed
//        // ..........................................................................
//        objectList = device.findObjects(By.text(context.getString(R.string.rodo_dialog_title)));
//        assertThat(objectList, hasSize(1));
//        objectList.clear();
//    }
//
//    @Test
//    public void shouldInstantiateOnlyOneRodoActivityFromRecent() {
//
//        Context context = InstrumentationRegistry.getTargetContext();
//
//        List<UiObject2> objectList;
//
//        try {
//            // With app started from Recent Apps => there should be only one instance of RodoDialog
//            // ..........................................................................
//            device.pressRecentApps();
//            device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), LAUNCH_TIMEOUT);
//            InstrTestUtils.findAppInRecentApps(device, APP_NAME).click();
//            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), LAUNCH_TIMEOUT);
//
//            // Check if there is only one instance of DlgAskRodoActv class
//            objectList = device.findObjects(By.text(context.getString(R.string.rodo_dialog_message)));
//            assertThat(objectList, hasSize(1));
//
//        } catch (RemoteException ex) {
//            System.out.print(ex.getStackTrace());
//        } catch (UiObjectNotFoundException ex) {
//            System.out.print(ex.getStackTrace());
//        }
//    }
//
//    @Test
//    public void shouldInstantiateOnlyOneRodoActivityFromHome() {
//
//        Context context = InstrumentationRegistry.getTargetContext();
//
//        List<UiObject2> objectList;
//
//        try {
//            // RODO ACTIVITY should be displayed after the app comes back from backgound
//            // ..........................................................................
//            // Simulate random situation when activity goes into background
//            device.pressHome();
//
//            // Start application from Recent Apps
//            InstrTestUtils.returnToApplication(device, APP_NAME, InstrTestUtils.waitTime(LAUNCH_TIMEOUT));
//            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), InstrTestUtils.waitTime(LAUNCH_TIMEOUT));
//            UiObject rodoTextView = device.findObject(new UiSelector().resourceId("com.android.systemui:id/rodo_text_view"));
//            rodoTextView.waitForExists(LAUNCH_TIMEOUT);
//
//            // check if there is only one instance of RodoDialog
////            objectList = device.findObjects(By.text(context.getString(R.string.rodo_dialog_title)));
//            objectList = device.findObjects(By.res("com.android.systemui:id/rodo_text_view"));
//            assertThat(objectList, hasSize(1));
//            objectList.clear();
//
//        } catch (RemoteException ex) {
//            System.out.print(ex.getStackTrace());
//        } catch (UiObjectNotFoundException ex) {
//            System.out.print(ex.getStackTrace());
//        }
//    }
//
//    @Test
//    public void shouldSaveRodoAccepted() {
//        Context context = InstrumentationRegistry.getTargetContext();
//
//        try {
//            // Accept RODO
////            device.findObject(new UiSelector()
////                    .text(context.getString(R.string.rodo_check_box_text))
////                    .className("android.widget.CheckBox"))
////                    .click();
//            device.findObject(new UiSelector()
//                    .text(context.getString(R.string.rodo_accept_button_text))
//                    .className("android.widget.Button"))
//                    .click();
//            device.wait(Until.hasObject(By.res("com.android.packageinstaller:id/permission_message")), LAUNCH_TIMEOUT);
//
//            // Check if RODO is accepted in shared preferences
//            SharedPreferences preferences = context.getSharedPreferences("smartloc.truckPhone", Context.MODE_PRIVATE);
//            Boolean rodoAccepted = preferences.getBoolean("rodoAgreement", false);
//            assertThat(rodoAccepted, comparesEqualTo(true));
//
//        } catch (UiObjectNotFoundException ex) {
//            System.out.print(ex.getStackTrace());
//        }
//    }
//}