package smartloc.truckPhone.uiautomator.phone;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.RemoteException;
import android.support.test.InstrumentationRegistry;
import android.support.test.filters.MediumTest;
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
import android.view.View;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import smartloc.truckPhone.utils.TestUtil;

import static android.support.test.espresso.matcher.ViewMatchers.hasFocus;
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
@MediumTest
public class PhoneNoDialog_AutomatorTest {

    private static final String PACKAGE_NAME = "smartloc.truckPhone";
    private static final String PREFERENCES_NAME = "smartloc.truckPhone";
    private static final String APP_NAME = "SmartLoc";
    private static final String PHONE_NUMBER = "536171969";
    private static final String COUNTRY_SYMBOL = "IT";
    private static final String COUNTRY_CODE_NO = "39";
    private static final int LAUNCH_TIMEOUT = 3000;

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
        preferences.edit().putBoolean("rodoAgreement", true).apply();
        preferences.edit().putString("phoneNumber", null).apply();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.pressHome();

        // Wait for the launcher
        final String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

        // Launch the application
        Context context = InstrumentationRegistry.getInstrumentation().getContext();
        Intent intent = context
                .getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        // Wait for activity to appear
        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), TestUtil.waitTime(LAUNCH_TIMEOUT));
    }


    // TESTS
    //==============================================================================================
    @Test
    public void phoneDialogShows() {

        List<UiObject2> objectList;

        // After accepting RODO next phone-No dialog should appear
        // ..........................................................................
        device.wait(Until.hasObject(By.res("smartloc.truckPhone:id/phone_number_title")), TestUtil.waitTime(LAUNCH_TIMEOUT));
        objectList = device.findObjects(By.res("smartloc.truckPhone:id/phone_number_title"));
        assertThat(objectList, hasSize(1));
        objectList.clear();
    }

    //----------------------------------------------------------------------------------------------
    @Test
    public void phoneDialogCountryCodePickerReturnsCorrectCode() {
        List<UiObject2> objectList;
        UiObject countryCode;
        UiScrollable spinner;

        try {

            // Choosing COUNTRY_SYMBOL in country-code spinner should return COUNTRY_SYMBOL
            // ..........................................................................
            // Find spinner element with text PL and click
            spinner = new UiScrollable(new UiSelector().scrollable(true));
            spinner.clickAndWaitForNewWindow();
            spinner.scrollIntoView(new UiSelector().text(COUNTRY_SYMBOL));

            countryCode = device.findObject(new UiSelector().text(COUNTRY_SYMBOL));

            // Check if country code equals PL
            assertThat(COUNTRY_SYMBOL, equalToIgnoringCase(countryCode.getText()));


            // After picking contry-code focus should go to phone-No text view
            // ..........................................................................
            // Close spinner
            countryCode.clickAndWaitForNewWindow();
            device.wait(Until.hasObject(By.res("phone_number_edit_text")), TestUtil.waitTime(LAUNCH_TIMEOUT));
//            editText = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/phone_number_edit_text"));
//            HOW TO CHECK FOCUS?? assertThat(...);
//            assertThat(editText,hasFocus());


            // Picked conutry-code should be COUNTRY_SYMBOL
            // ..........................................................................
            objectList = device.findObjects(By.text(COUNTRY_SYMBOL));
            assertThat(objectList, hasSize(1));

        } catch (UiObjectNotFoundException ex) {
            System.out.print(ex.getStackTrace());
        }
    }

    //----------------------------------------------------------------------------------------------
    @Test
    public void phoneDialogShouldBeJustOneInstance() {
        List<UiObject2> objectList;
        UiObject editText;

        try {

            // After pause in app there should be just one instance of phone-No dialog
            // ..........................................................................
            // Set phone number
            editText = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/phone_number_edit_text"));
            editText.clickAndWaitForNewWindow();
            editText.setText(PHONE_NUMBER);

            // Simulate unexpected behavior
            device.pressHome();
            TestUtil.returnToApplication(device, APP_NAME, TestUtil.waitTime(LAUNCH_TIMEOUT));
            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), TestUtil.waitTime(LAUNCH_TIMEOUT));

            // Check if there is only one instance of PhoneDialogFragment
            objectList = device.findObjects(By.res("smartloc.truckPhone:id/phone_number_title"));
            assertThat(objectList, hasSize(1));
//            objectList.clear();


        } catch (RemoteException ex) {
            System.out.print(ex.getStackTrace());
        } catch (UiObjectNotFoundException ex) {
            System.out.print(ex.getStackTrace());
        }
    }

    //----------------------------------------------------------------------------------------------
    @Test
    public void phoneDialogEditedTextIsPreserved() {
        List<UiObject2> objectList;
        UiObject editText;

        try {
            // Check if phone number is preserved
            // ..........................................................................
            // Set phone number
            editText = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/phone_number_edit_text"));
            editText.clickAndWaitForNewWindow();
            editText.setText(PHONE_NUMBER);

            // Simulate unexpected behavior
            device.pressHome();
            TestUtil.returnToApplication(device, APP_NAME, TestUtil.waitTime(LAUNCH_TIMEOUT));
            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), TestUtil.waitTime(LAUNCH_TIMEOUT));

            // Check if phone number is preserved
            editText = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/phone_number_edit_text"));
            assertThat(PHONE_NUMBER, equalToIgnoringCase(editText.getText()));

        } catch (RemoteException ex) {
            System.out.print(ex.getStackTrace());
        } catch (UiObjectNotFoundException ex) {
            System.out.print(ex.getStackTrace());
        }
    }

    //----------------------------------------------------------------------------------------------
    @Test
    public void phoneDialogClosesAndPhoneIsSaved() {
        List<UiObject2> objectList;
        UiObject positiveButton;
        UiObject editText;
        UiScrollable spinner;
        UiObject countryCode;

        try {
            // After confirming phone No dialog phone-No should dissapear
            // ..........................................................................
            // Find spinner element with text PL and click
            spinner = new UiScrollable(new UiSelector().scrollable(true));
            spinner.clickAndWaitForNewWindow();
            spinner.scrollIntoView(new UiSelector().text(COUNTRY_SYMBOL));
            countryCode = device.findObject(new UiSelector().text(COUNTRY_SYMBOL));
            countryCode.clickAndWaitForNewWindow();

            // Set phone number
            editText = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/phone_number_edit_text"));
            editText.clickAndWaitForNewWindow();
            editText.setText(PHONE_NUMBER);

            // Find and click Next state_list_button_main
            positiveButton = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/phone_positive_button"));
            positiveButton.click();

            // Check that no phone dialog_window is displayed
            device.wait(Until.hasObject(By.text(COUNTRY_SYMBOL)), TestUtil.waitTime(LAUNCH_TIMEOUT));
            objectList = device.findObjects(By.res("smartloc.truckPhone:id/phone_number_edit_text"));
            assertThat(objectList, hasSize(0));


            // Check if phone number was saved in SharedPreferences correctly
            // ..........................................................................
            Context context = InstrumentationRegistry.getTargetContext();
            SharedPreferences preferences = context.getSharedPreferences("smartloc.truckPhone", Context.MODE_PRIVATE);
            String phoneNumber = preferences.getString("phoneNumber", null);
            assertThat(phoneNumber, equalToIgnoringCase(COUNTRY_CODE_NO + PHONE_NUMBER));

        } catch (UiObjectNotFoundException ex) {
            System.out.print(ex.getStackTrace());
        }
    }
}
