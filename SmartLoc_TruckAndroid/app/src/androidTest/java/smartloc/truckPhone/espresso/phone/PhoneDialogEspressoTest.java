package smartloc.truckPhone.espresso.phone;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.support.test.InstrumentationRegistry;
import android.support.test.espresso.Espresso;
import android.support.test.rule.ActivityTestRule;
import android.support.test.rule.GrantPermissionRule;
import android.support.test.runner.AndroidJUnit4;
import android.support.test.uiautomator.UiDevice;

import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.clearText;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.action.ViewActions.typeText;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.isEnabled;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.assertion.ViewAssertions.matches;

import static org.hamcrest.Matchers.not;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import smartloc.truckPhone.R;
import smartloc.truckPhone.activities.MainActivity;


//==================================================================================================
/**
 * This class contains methods that are used for testing user interaction with PhoneDialogFragment
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-02-20
 */
@RunWith(AndroidJUnit4.class)
public class PhoneDialogEspressoTest {

    private static final String PARTIAL_NUMBER = "2345";
    private static final String WRONG_NUMBER = "123(456+34";
    private static final String CORRECT_NUMBER  = "123456789";


    // RULES
    //==============================================================================================
    @Rule
    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

    //----------------------------------------------------------------------------------------------
    @Rule
    public ActivityTestRule<MainActivity> activityTestRule = new ActivityTestRule<MainActivity>(MainActivity.class, false, true) {

        @Override
        protected void beforeActivityLaunched() {
            super.beforeActivityLaunched();

            SharedPreferences preferences = getInstrumentation().getTargetContext().getSharedPreferences("smartloc.truckPhone", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();

            editor.putBoolean("firstRun", false);
            editor.putBoolean("rodoAgreement", true);
            editor.putString("phoneNumber", null);
            editor.apply();
        }
    };


    // TESTS
    //==============================================================================================
    @Test
    public void checkIfPhoneDialogIsDisplayed() {

        onView(withId(R.id.phone_number_title))
                .check(matches(isDisplayed()));
    }

    //----------------------------------------------------------------------------------------------
    @Test
    public void checkIfButtonIsDisabledWhenTooShortNumberWasTyped() {

        onView(withId(R.id.phone_number_edit_text))
                .perform(click())
                .perform(clearText(),typeText(PARTIAL_NUMBER));

//        // on small screens keyboard obscures our window - close it
//        UiDevice mDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
//        mDevice.pressBack();

        onView(withId(R.id.phone_positive_button))
                .check(matches(not(isEnabled())));
    }

    //----------------------------------------------------------------------------------------------
    @Test
    public void checkIfButtonIsDisabledWhenNumberWithWrongCharactersWasTyped() {

        onView(withId(R.id.phone_number_edit_text))
                .perform(click())
                .perform(clearText(), typeText(WRONG_NUMBER));

//        // on small screens keyboard obscures our window - close it
//        Espresso.pressBack();

        onView(withId(R.id.phone_positive_button))
                .check(matches(not(isEnabled())));
    }

    //----------------------------------------------------------------------------------------------
    @Test
    public void checkIfButtonIsEnabledWhenCorrectNumberWasTyped() {

        onView(withId(R.id.phone_number_edit_text))
                .perform(click())
                .perform(clearText(), typeText(CORRECT_NUMBER));

//        // on small screens keyboard obscures our window - close it
//        Espresso.pressBack();

        onView(withId(R.id.phone_positive_button))
                .check(matches(isEnabled()));
    }
}
