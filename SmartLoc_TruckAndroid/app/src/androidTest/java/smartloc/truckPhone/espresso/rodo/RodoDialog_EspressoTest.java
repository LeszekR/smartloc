package smartloc.truckPhone.espresso.rodo;

import android.content.Context;
import android.content.SharedPreferences;
import android.support.test.rule.ActivityTestRule;
import android.support.test.runner.AndroidJUnit4;

import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.action.ViewActions.pressBack;
import static android.support.test.espresso.assertion.ViewAssertions.doesNotExist;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.isNotChecked;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.withText;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertTrue;

import smartloc.truckPhone.R;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgAskRodoActv;


//==================================================================================================
/**
 * This class contains methods that are used for testing user interaction with DlgAskRodoActv.
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-01-23
 */
@RunWith(AndroidJUnit4.class)
public class RodoDialog_EspressoTest {


    // RULES
    //==============================================================================================
    @Rule
    public ActivityTestRule<DlgAskRodoActv> activityTestRule = new ActivityTestRule<DlgAskRodoActv>(DlgAskRodoActv.class, false, true) {

        @Override
        protected void beforeActivityLaunched() {
            super.beforeActivityLaunched();

            SharedPreferences preferences = getInstrumentation().getTargetContext().getSharedPreferences("smartloc.truckPhone", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();

            editor.putBoolean("firstRun", false);
            editor.putBoolean("rodoAgreement", false);
            editor.commit();
        }
    };


    // TESTS
    //==============================================================================================
    /**
     * This method is used for checking if DlgAskRodoActv is displayed on the screen
     * and that checkbox is not checked.
     */
    @Test
    public void checkIfRodoDialogIsDisplayedAndCheckboxIsNotChecked() {

        onView(withId(R.id.rodo_text_view))
                .check(matches(isDisplayed()));

        onView(withId(R.id.rodo_check_box))
                .check(matches(isNotChecked()));
    }

    //----------------------------------------------------------------------------------------------
    /**
     * This method is used for checking if DlgNotificationFragment instance is displayed
     * on the screen when "Next" state_list_button_main is clicked and checkbox is not checked.
     */
    @Test
    public void checkIfCautionDialogIsDisplayedWhenCheckboxIsNotChecked() {

        onView(withId(R.id.rodo_ok_button))
                .perform(click());

        onView(withId(R.id.dialog_text_view))
                .check(matches(isDisplayed()));
    }

    //----------------------------------------------------------------------------------------------
    /**
     * This method is used for checking if DlgNotificationFragment instance disappears
     * when "Back" state_list_button_main is clicked.
     */
    @Test
    public void checkIfCautionDialogDisappearsAfterBackButtonIsClicked() {

        onView(withId(R.id.rodo_ok_button))
                .perform(click());

        onView(withText(R.string.buton_back_to_rodo))
                .perform(click());

        onView(withId(R.id.dialog_text_view))
               .check(doesNotExist());
    }

    //----------------------------------------------------------------------------------------------
    /**
     * This method is used for checking if NotificationDialogInstance is destroyed
     * when "Quit" state_list_button_main is clicked.
     */
    @Test
    public void checkIfMainActivityIsClosedAfterQuitButtonIsClicked() {

        onView(withId(R.id.rodo_ok_button))
                .perform(click());

        onView(withText(R.string.button_quit_smartloc))
                .perform(click());

        assertTrue(activityTestRule.getActivity().isDestroyed());
    }

    //----------------------------------------------------------------------------------------------
    /**
     * This method is used for checking if DlgAskRodoActv is destroyed when checkbox is checked
     * and "Next" state_list_button_main is clicked.
     */
    @Test
    public void checkIfRodoDialogDisappearsAfterCheckboxIsCheckedAndNextButtonIsClicked() {

        onView(withId(R.id.rodo_check_box))
                .perform(click());

        onView(withId(R.id.rodo_ok_button))
                .perform(click());

        assertTrue(activityTestRule.getActivity().isDestroyed());
    }

    //----------------------------------------------------------------------------------------------
    /**
     * This method is used for checking if DlgAskRodoActv is destroyed when system back state_list_button_main
     * is pressed.
     */
    @Test
    public void checkIfRodoDialogDoesNotDisappearAfterSystemBackButtonIsPressed() {

        onView(withId(R.id.rodo_text_view))
                .perform(pressBack())
                .check(matches(isDisplayed()));
    }
}
