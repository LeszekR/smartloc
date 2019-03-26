package smartloc.truckPhone.uiautomator.phone;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.RemoteException;
import android.support.test.InstrumentationRegistry;
import android.support.test.filters.SdkSuppress;
import android.support.test.rule.GrantPermissionRule;
import android.support.test.runner.AndroidJUnit4;
import android.support.test.uiautomator.By;
import android.support.test.uiautomator.UiDevice;
import android.support.test.uiautomator.UiObject;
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
import static org.hamcrest.text.IsEqualIgnoringCase.equalToIgnoringCase;
import static org.junit.Assert.assertThat;


//==================================================================================================

/**
 * This class contains method that is used for testing if PhoneDialogFragment is displayed properly
 * on the screen and that it stores phone number in SharedPreferences
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-02-20
 */
@RunWith(AndroidJUnit4.class)
@SdkSuppress(minSdkVersion = 15)
public class RodoDialog_AutomatorTest {

    private static final String PACKAGE_NAME = "smartloc.truckPhone";
    private static final String PREFERENCES_NAME = "smartloc.truckPhone";
    private static final String APP_NAME = "SmartLoc";
    private static final String PHONE_NUMBER = "536171969";
    private static final int LAUNCH_TIMEOUT = 5000;

    private UiDevice device;


    // RULES
    //==============================================================================================
    @Rule
    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);


    // SET APP STATE
    //==============================================================================================
    @Before
    public void startMainActivityFromHomeScreen() {
        SharedPreferences preferences = InstrumentationRegistry.getInstrumentation().getTargetContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);

        preferences.edit().putBoolean("firstRun", true).apply();
        preferences.edit().putBoolean("rodoAgreement", false).apply();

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

        // Find and click RODO next state_list_button_main
        try {
            UiObject positiveButton;
            positiveButton = device.findObject(new UiSelector()
                    .resourceId("smartloc.truckPhone:id/rodo_ok_button")
                    .className("android.widget.Button"));
            positiveButton.click();
        } catch (UiObjectNotFoundException ex) {
            System.out.print(ex.getStackTrace());
        }
    }


    // TESTS
    //==============================================================================================
    @Test
    public void shouldShowRodoMustBeGrantedDialog() {
        List<UiObject2> objectList;

        // Check if RODO DIALOG is displayed
        // ..........................................................................
        objectList = device.findObjects(By.res("smartloc.truckPhone:id/dialog_text_view"));
        assertThat(objectList, hasSize(1));
        objectList.clear();
    }

    //----------------------------------------------------------------------------------------------
    @Test
    public void shouldInstantiateOnlyOneRodoMustBeDialog() {

        List<UiObject2> objectList;

        try {
            // After pause in app => there should be only one instance of RODO DIALOG
            // ..........................................................................
            // Simulate unexpected situation
            device.pressHome();

            // return to the app
            TestUtil.returnToApplication(device, APP_NAME, TestUtil.waitTime(LAUNCH_TIMEOUT));
            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), TestUtil.waitTime(LAUNCH_TIMEOUT));

            // Check if there is only one instance of RodoNotificationDialog class
            objectList = device.findObjects(By.res("smartloc.truckPhone:id/dialog_text_view"));
            assertThat(objectList, hasSize(1));
            objectList.clear();

        } catch (RemoteException ex) {
            System.out.print(ex.getStackTrace());
        } catch (UiObjectNotFoundException ex) {
            System.out.print(ex.getStackTrace());
        }
    }

    //----------------------------------------------------------------------------------------------
//    // ###################################################################################
//    // This seems impossible to test since this action kills the app - UIAutomator cannot
//    // cope with this situation.
//    //
//    @Test
//    public void shouldExitOnRodoMustBeDialogQuitButton() {
//
//        List<UiObject2> objectList;
//
//        try {
//            // With "Quit SmartLoc" button clicked => the app should exit
//            // ..........................................................................
//            // Find RodoNotificationDialog's Back state_list_button_main
//            device.findObject(new UiSelector()
//                    .resourceId("smartloc.truckPhone:id/dialog_positive_button"))
//                    .click();
//
//            // Check if RODO dialog_window is displayed
//            objectList = device.findObjects(By.res("smartloc.truckPhone:id/rodo_text_view"));
//            assertThat(objectList, hasSize(0));
//            objectList.clear();
//
//        } catch (UiObjectNotFoundException ex) {
//            System.out.print(ex.getStackTrace());
//        }
//    }
//    // ###################################################################################
}
