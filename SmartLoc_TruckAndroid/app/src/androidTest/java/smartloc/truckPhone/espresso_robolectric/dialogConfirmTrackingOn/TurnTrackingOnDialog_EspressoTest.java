package smartloc.truckPhone.espresso_robolectric.dialogConfirmTrackingOn;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;
import androidx.test.rule.GrantPermissionRule;
import smartloc.truckPhone.R;
import smartloc.truckPhone.main.view.ActvMain;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;


//==================================================================================================

/**
 * This class contains methods that are used for testing user interaction with DlgAskPhoneFrag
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
    public ActivityTestRule<ActvMain> activityTestRule = new ActivityTestRule<ActvMain>(ActvMain.class, false, true) {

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
        }
    };

    @Before
    public void setUp() {
        onView(withId(R.id.button_tracking)).perform(click());
    }


    // TESTS
    //==============================================================================================
    @Test
    public void shouldShowConfirmTrackingOnDialog() {
        onView(withId(R.id.dialog_positive_button))
                .check(matches(isDisplayed()));
    }

    //----------------------------------------------------------------------------------------------
    @Test
    public void shouldOnCancelCloseDialog() {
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
    //-	ActvMain.trackingButton should remaing red
    //-	ActvMain.trackingButton.text should remain "Turn on tracking"
    //
    //    With
    //-	tracking is off
    //-	click turn tracking on
    //-	click Yes
    //    Should
    //-	dismiss dialog
    //-	tracking should be turned on
    //-	ActvMain.trackingButton should turn green
    //-	ActvMain.trackingButton.text should change to "Turn off tracking"
}
