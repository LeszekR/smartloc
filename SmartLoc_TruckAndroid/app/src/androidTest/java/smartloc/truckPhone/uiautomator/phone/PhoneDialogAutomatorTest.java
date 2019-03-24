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
import static org.junit.Assert.assertThat;
import static org.hamcrest.text.IsEqualIgnoringCase.equalToIgnoringCase;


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
public class PhoneDialogAutomatorTest {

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
        preferences.edit().putString("phoneNumber", null);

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
        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), LAUNCH_TIMEOUT);
    }


    // TESTS
    //==============================================================================================
    @Test
    public void phoneDialogTest() {

        Context context = InstrumentationRegistry.getTargetContext();

        List<UiObject2> objectList;

        UiObject positiveButton;
        UiObject checkBox;
        UiObject editText;
        UiObject countryCode;
        UiScrollable spinner;

        try {

            // Check if RODO activity is displayed
            // ..........................................................................
            objectList = device.findObjects(By.text(context.getString(R.string.rodo_dialog_title)));
            assertThat(objectList, hasSize(1));
            objectList.clear();


            // RODO activity should be displayed after the activity comes back from backgound
            // ..........................................................................
            // Simulate random situation when activity goes into background
            device.pressHome();

            // Start application from Recent Apps
            TestUtil.returnToApplication(device, APP_NAME, LAUNCH_TIMEOUT);
            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), LAUNCH_TIMEOUT);

            // check if there is only one instance of RodoDialog
            objectList = device.findObjects(By.text(context.getString(R.string.rodo_dialog_title)));
            assertThat(objectList, hasSize(1));
            objectList.clear();


            // Check if RodoNotificationDialog is displayed
            // ..........................................................................
            // Find and click RODO next state_list_button_main
            positiveButton = device.findObject(new UiSelector()
                    .text(context.getString(R.string.rodo_ok_button_text))
                    .className("android.widget.Button"));
            positiveButton.click();

            objectList = device.findObjects(By.res("smartloc.truckPhone:id/dialog_text_view"));
            assertThat(objectList, hasSize(1));
            objectList.clear();


            // There should be only one instance of RODO dialog after pause in app
            // ..........................................................................
            // Simulate unexpected situation
            device.pressHome();

            // return to the app
            TestUtil.returnToApplication(device, APP_NAME, LAUNCH_TIMEOUT);
            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), LAUNCH_TIMEOUT);

            // Check if there is only one instance of RodoNotificationDialog class
            objectList = device.findObjects(By.res("smartloc.truckPhone:id/dialog_text_view"));
            assertThat(objectList, hasSize(1));
            objectList.clear();


            // If RODO has not been accepted then "quit or back" dialog should appear
            // ..........................................................................
            // Find RodoNotificationDialog's Back state_list_button_main
            positiveButton = device.findObject(new UiSelector()
                    .resourceId("smartloc.truckPhone:id/dialog_positive_button")
                    .className("android.widget.Button"));
            positiveButton.click();

            // Check if RODO dialog_window is displayed
            objectList = device.findObjects(By.res("smartloc.truckPhone:id/rodo_text_view"));
            assertThat(objectList, hasSize(1));
            objectList.clear();


            // After accepting RODO next phone-No dialog should appear
            // ..........................................................................
            // Click RODO agreement checkbox
            checkBox = device.findObject(new UiSelector()
                    .resourceId("smartloc.truckPhone:id/rodo_check_box")
                    .className("android.widget.CheckBox"));
            checkBox.click();

            // Click Next state_list_button_main
            positiveButton = device.findObject(new UiSelector()
                    .resourceId("smartloc.truckPhone:id/rodo_ok_button")
                    .className("android.widget.Button"));
            positiveButton.click();

            // Wait until phone number dialog_window appears
            device.wait(Until.hasObject(By.res("smartloc.truckPhone:id/phone_number_title")), LAUNCH_TIMEOUT);


            // Choosing "PL" in countr-code spinner should return "PL"
            // ..........................................................................
            // Find spinner element with text PL and click
            spinner = new UiScrollable(new UiSelector().scrollable(true));
            spinner.clickAndWaitForNewWindow();
            spinner.scrollIntoView(new UiSelector().text("PL"));

            countryCode = device.findObject(new UiSelector().text("PL"));

            // Check if country code equals PL
            assertThat("PL", equalToIgnoringCase(countryCode.getText()));


            // After picking contry-code focus should go to phone-No text view
            // ..........................................................................
            // Close spinner
            countryCode.clickAndWaitForNewWindow();
            device.wait(Until.hasObject(By.res("phone_number_edit_text")), LAUNCH_TIMEOUT);


            // After pause in app there should be just one instance of phone-No dialog
            // ..........................................................................
            // Set phone number
            editText = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/phone_number_edit_text"));
            editText.clickAndWaitForNewWindow();
            editText.setText(PHONE_NUMBER);

            // Simulate unexpected behavior
            device.pressHome();
            TestUtil.returnToApplication(device, APP_NAME, LAUNCH_TIMEOUT);
            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), LAUNCH_TIMEOUT);

            // Check if there is only one instance of PhoneDialogFragment
            objectList = device.findObjects(By.res("smartloc.truckPhone:id/phone_number_title"));
            assertThat(objectList, hasSize(1));
            objectList.clear();


            // Picked conuty-code should be "PL"
            // ..........................................................................
            // Check if selected country code is PL
            objectList = device.findObjects(By.text("PL"));
            assertThat(objectList, hasSize(1));


            // Check if phone number is preserved
            // ..........................................................................
            editText = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/phone_number_edit_text"));
            assertThat(PHONE_NUMBER, equalToIgnoringCase(editText.getText()));


            // After confirming phone No dialog phone-No should dissapear
            // ..........................................................................
            // Find and click Next state_list_button_main
            positiveButton = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/phone_positive_button"));
            positiveButton.click();

            device.wait(Until.hasObject(By.text("PL")), LAUNCH_TIMEOUT);

            // Check if no phone dialog_window is displayed
            objectList = device.findObjects(By.res("smartloc.truckPhone:id/phone_number_edit_text"));
            assertThat(objectList, hasSize(0));


            // Check if phone number was saved in SharedPreferences correctly
            // ..........................................................................
            SharedPreferences preferences = context.getSharedPreferences("smartloc.truckPhone", Context.MODE_PRIVATE);
            String phoneNumber = preferences.getString("phoneNumber", null);
            assertThat(phoneNumber, equalToIgnoringCase("+48" + PHONE_NUMBER));

        }
        catch (RemoteException ex) {
            System.out.print(ex.getStackTrace());
        }
        catch (UiObjectNotFoundException ex) {
            System.out.print(ex.getStackTrace());
        }
    }
}
