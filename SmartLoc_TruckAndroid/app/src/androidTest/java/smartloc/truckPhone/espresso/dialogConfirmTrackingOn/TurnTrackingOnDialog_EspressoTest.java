package smartloc.truckPhone.espresso.dialogConfirmTrackingOn;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.support.test.rule.ActivityTestRule;
import android.support.test.rule.GrantPermissionRule;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import smartloc.truckPhone.R;
import smartloc.truckPhone.activities.MainActivity;

import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.assertion.ViewAssertions.doesNotExist;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;


//==================================================================================================
/**
 * This class contains methods that are used for testing user interaction with PhoneDialogFragment
 *
 * @author Leszek Rudnicki
 * @version 1.0
 * @since 2019-04-02
 */
@RunWith(AndroidJUnit4.class)
public class TurnTrackingOnDialog_EspressoTest {

    private static final Long trackingDelay = System.currentTimeMillis() + 1000 * 60 * 300;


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

            editor.putBoolean("rodoAgreement", true);
            editor.putString("phoneNumber", "111222333");

            editor.putLong("trackingAutoActivatorDate", trackingDelay);
            editor.putBoolean("tracking", false);
            editor.apply();

            onView(withId(R.id.button_tracking)).perform(click());
        }
    };


    // TESTS
    //==============================================================================================
    @Test public void shouldShowConfirmTrackingOnDialog() {
        onView(withId(R.id.dialog_positive_button))
                .check(matches(isDisplayed()));
    }
    //----------------------------------------------------------------------------------------------
    @Test public void shouldOnCancelCloseDialog() {
        onView(withId(R.id.dialog_negative_button))
                .perform(click())
                .check(doesNotExist());
    }
    //----------------------------------------------------------------------------------------------
//    @Test public void shouldLeaveAutoActivateTimeUnchanged() {
//        onView(withId(R.id.dialog_negative_button))
//                .perform(click());
//        //TODO finish tests of the dialog
//
//    }

    // TODO - tests
    //    With
    //-	tracking is off
    //-	click turn tracking on
    //-	sharedPreferences time to turn tracking back onset to 5 hours 15 min
    //-	click No
    //    Should
    //-	dismiss dialog
    //-	tracking should stay off
    //-	sharedPreferences time to turn tracking back should be over 5 hours
    //-	MainActivity.trackingButton should remaing red
    //-	MainActivity.trackingButton.text should remain "Turn on tracking"
    //
    //    With
    //-	tracking is off
    //-	click turn tracking on
    //-	click Yes
    //    Should
    //-	dismiss dialog
    //-	tracking should be turned on
    //-	MainActivity.trackingButton should turn green
    //-	MainActivity.trackingButton.text should change to "Turn off tracking"
}
