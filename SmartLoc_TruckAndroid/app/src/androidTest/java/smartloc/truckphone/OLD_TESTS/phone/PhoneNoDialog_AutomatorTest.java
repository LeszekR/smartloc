//package smartloc.truckphone.OLD_TESTS.phone;
//
//import android.content.Context;
//import android.content.SharedPreferences;
//
//import org.junit.Ignore;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import java.util.List;
//
//import androidx.test.InstrumentationRegistry;
//import androidx.test.ext.junit.runners.AndroidJUnit4;
//import androidx.test.filters.MediumTest;
//import androidx.test.filters.SdkSuppress;
//import androidx.test.uiautomator.By;
//import androidx.test.uiautomator.UiObject;
//import androidx.test.uiautomator.UiObject2;
//import androidx.test.uiautomator.UiObjectNotFoundException;
//import androidx.test.uiautomator.UiScrollable;
//import androidx.test.uiautomator.UiSelector;
//import androidx.test.uiautomator.Until;
//import smartloc.truckphone.R;
//import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto;
//
//import static org.hamcrest.MatcherAssert.assertThat;
//import static org.hamcrest.Matchers.hasSize;
//import static org.hamcrest.text.IsEqualIgnoringCase.equalToIgnoringCase;
//import static smartloc.truckphone.BuildConfig.APPLICATION_ID;
//import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PACKAGE_NAME;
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
//@MediumTest
//// TODO 9: TEST: fix, restore or remove OLD TEST
//public class PhoneNoDialog_AutomatorTest extends InstrTestBase {
//
//    private static final String PHONE_NUMBER = "536171969";
//    private static final String COUNTRY_SYMBOL = "IT";
//    private static final String COUNTRY_CODE_NO = "39";
//
//
//    // TESTS
//    //==============================================================================================
//    @Ignore("Restore or remove when app is fully implemented and MainLoop works")
//    @Test
//    public void phoneDialogShows() {
//        // TODO 3: restore or remove the test once app full functionality is implemented
//
//        List<UiObject2> objectList;
//
//        // After accepting RODO next phone-No dialog should appear
//        // ..........................................................................
//        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/phone_number_title")), waitTimeMs());
//        objectList = device.findObjects(By.res("smartloc.truckphone:id/phone_number_title"));
//        assertThat(objectList, hasSize(1));
//        objectList.clear();
//    }
//
//    @Test
//    public void phoneDialogCountryCodePickerReturnsCorrectCode() throws UiObjectNotFoundException {
//        List<UiObject2> objectList;
//        UiObject countryCode;
//        UiScrollable spinner;
//
//        uiLaunchApp();
//        dialogsSpy.askPhoneNo();
//
//        // Choosing COUNTRY_SYMBOL in country-code spinner should return COUNTRY_SYMBOL
//        // ..........................................................................
//        // Find spinner element withSimple text PL and click
//        spinner = new UiScrollable(new UiSelector().scrollable(true));
//        spinner.clickAndWaitForNewWindow();
//        spinner.scrollIntoView(new UiSelector().text(COUNTRY_SYMBOL));
//
//        countryCode = device.findObject(new UiSelector().text(COUNTRY_SYMBOL));
//
//        // Check if country code equals PL
//        assertThat(COUNTRY_SYMBOL, equalToIgnoringCase(countryCode.getText()));
//
//
//        // After picking contry-code focus should go to phone-No text view
//        // ..........................................................................
//        // Close spinner
//        countryCode.clickAndWaitForNewWindow();
//        // FIXME 1: PICKING COUNTRY CODE does not put it in country code dropbox
//        device.wait(Until.hasObject(By.res(String.valueOf(R.id.phone_number_edit_text))), waitTimeMs());
////            editText = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/phone_number_edit_text"));
////            HOW TO CHECK FOCUS?? assertThat(...);
////            assertThat(editText,hasFocus());
//
//
//        // Picked conutry-code should be COUNTRY_SYMBOL
//        // ..........................................................................
//        objectList = device.findObjects(By.text(COUNTRY_SYMBOL));
//        assertThat(objectList, hasSize(1));
//    }
//
////    @Test
////    public void phoneDialogShouldBeJustOneInstance() {
////        List<UiObject2> objectList;
////        UiObject editText;
////
////        try {
////
////            // After pause in app there should be just one instance of phone-No dialog
////            // ..........................................................................
////            // Set phone number
////            editText = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/phone_number_edit_text"));
////            editText.clickAndWaitForNewWindow();
////            editText.setText(PHONE_NUMBER);
////
////            // Simulate unexpected behavior
////            device.pressHome();
////            uiReturnToApplicationFromRecent(device);
////            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTimeMs());
////
////            // Check if there is only one instance of DlgAskPhoneFrag
////            objectList = device.findObjects(By.res("smartloc.truckphone:id/phone_number_title"));
////            assertThat(objectList, hasSize(1));
//////            objectList.clear();
////
////
////        } catch (UiObjectNotFoundException ex) {
////            System.out.print(ex.getStackTrace());
////        }
////    }
//
//    @Test
//    public void phoneDialogEditedTextIsPreserved() {
//        List<UiObject2> objectList;
//        UiObject editText;
//
//        try {
//            // Check if phone number is preserved
//            // ..........................................................................
//            // Set phone number
//            editText = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/phone_number_edit_text"));
//            editText.clickAndWaitForNewWindow();
//            editText.setText(PHONE_NUMBER);
//
//            // Simulate unexpected behavior
//            device.pressHome();
//            uiReturnToApplicationFromRecent(device);
//            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTimeMs());
//
//            // Check if phone number is preserved
//            editText = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/phone_number_edit_text"));
//            assertThat(PHONE_NUMBER, equalToIgnoringCase(editText.getText()));
//
//        } catch (UiObjectNotFoundException ex) {
//            System.out.print(ex.getStackTrace());
//        }
//    }
//
//    @Test
//    public void phoneDialogClosesAndPhoneIsSaved() {
//        List<UiObject2> objectList;
//        UiObject positiveButton;
//        UiObject editText;
//        UiScrollable spinner;
//        UiObject countryCode;
//
//        try {
//            // After confirming phone No dialog phone-No should dissapear
//            // ..........................................................................
//            // Find spinner element withSimple text PL and click
//            spinner = new UiScrollable(new UiSelector().scrollable(true));
//            spinner.clickAndWaitForNewWindow();
//            spinner.scrollIntoView(new UiSelector().text(COUNTRY_SYMBOL));
//            countryCode = device.findObject(new UiSelector().text(COUNTRY_SYMBOL));
//            countryCode.clickAndWaitForNewWindow();
//
//            // Set phone number
//            editText = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/phone_number_edit_text"));
//            editText.clickAndWaitForNewWindow();
//            editText.setText(PHONE_NUMBER);
//
//            // Find and click Next state_list_button_main
//            positiveButton = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/phone_positive_button"));
//            positiveButton.click();
//
//            // Check that no phone dialog_window is displayed
//            device.wait(Until.hasObject(By.text(COUNTRY_SYMBOL)), waitTimeMs());
//            objectList = device.findObjects(By.res("smartloc.truckphone:id/phone_number_edit_text"));
//            assertThat(objectList, hasSize(0));
//
//
//            // Check if phone number was saved in SharedPreferences correctly
//            // ..........................................................................
//            Context context = InstrumentationRegistry.getTargetContext();
//            SharedPreferences preferences = context.getSharedPreferences(APPLICATION_ID, Context.MODE_PRIVATE);
//            String phoneNumber = preferences.getString("phoneNumber", null);
//            assertThat(phoneNumber, equalToIgnoringCase(COUNTRY_CODE_NO + PHONE_NUMBER));
//
//        } catch (UiObjectNotFoundException ex) {
//            System.out.print(ex.getStackTrace());
//        }
//    }
//}
