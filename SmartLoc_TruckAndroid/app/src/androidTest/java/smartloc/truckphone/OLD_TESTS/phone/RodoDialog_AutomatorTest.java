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
//import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto;
//
//import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
//import static org.hamcrest.Matchers.hasSize;
//import static org.junit.Assert.assertThat;
//import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PACKAGE_NAME;
//import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PREFERENCES_NAME;
//import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTimeMs;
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
//@Ignore("Restore or remove when app is fully implemented and MainLoop works")
//// TODO 9: TEST: fix, restore or remove OLD TEST
//public class RodoDialog_AutomatorTest extends InstrTestBase {
//
//    private static final String PHONE_NUMBER = "536171969";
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
////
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
////        context.startActivity(intent);
////
////        // Wait for activity to appear
////        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), waitTimeMs());
//
//        // Find and click RODO next state_list_button_main
//        try {
//            UiObject positiveButton;
//            positiveButton = device.findObject(new UiSelector()
//                    .resourceId("smartloc.truckphone:id/rodo_ok_button")
//                    .className("android.widget.Button"));
//            positiveButton.click();
//        } catch (UiObjectNotFoundException ex) {
//            System.out.print(ex.getStackTrace());
//        }
//    }
//
//
//    // TESTS
//    //==============================================================================================
//    @Test
//    public void shouldShowRodoMustBeGrantedDialog() {
//        // TODO 3: restore or remove the test once app full functionality is implemented
//        List<UiObject2> objectList;
//
//        // Check if RODO DIALOG is displayed
//        // ..........................................................................
//        objectList = device.findObjects(By.res("smartloc.truckphone:id/dialog_text_view"));
//        assertThat(objectList, hasSize(1));
//        objectList.clear();
//    }
//
//    @Test
//    public void shouldInstantiateOnlyOneRodoMustBeDialog() {
//        // TODO 3: restore or remove the test once app full functionality is implemented
//
//        List<UiObject2> objectList;
//
//        // After pause in app => there should be only one instance of RODO DIALOG
//        // ..........................................................................
//        // Simulate unexpected situation
//        device.pressHome();
//
//        // return to the app
//        uiReturnToApplicationFromRecent(device);
//        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTimeMs());
//
//        // Check if there is only one instance of RodoNotificationDialog class
//        objectList = device.findObjects(By.res("smartloc.truckphone:id/dialog_text_view"));
//        assertThat(objectList, hasSize(1));
//        objectList.clear();
//    }
//
//    //    // ###################################################################################
////    // This seems impossible to test since this action kills the app - UIAutomator cannot
////    // cope withSimple this situation.
////    //
////    @Test
////    public void shouldExitOnRodoMustBeDialogQuitButton() {
////
////        List<UiObject2> objectList;
////
////        try {
////            // With "Quit SmartLoc" button clicked => the app should exit
////            // ..........................................................................
////            // Find RodoNotificationDialog's Back state_list_button_main
////            device.findObject(new UiSelector()
////                    .resourceId("smartloc.truckphone:id/dialog_positive_button"))
////                    .click();
////
////            // Check if RODO dialog_window is displayed
////            objectList = device.findObjects(By.res("smartloc.truckphone:id/rodo_text_view"));
////            assertThat(objectList, hasSize(0));
////            objectList.clear();
////
////        } catch (UiObjectNotFoundException ex) {
////            System.out.print(ex.getStackTrace());
////        }
////    }
////    // ###################################################################################
//}
