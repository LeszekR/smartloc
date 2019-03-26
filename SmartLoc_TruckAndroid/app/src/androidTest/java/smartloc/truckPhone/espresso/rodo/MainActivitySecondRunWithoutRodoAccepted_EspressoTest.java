package smartloc.truckPhone.espresso.rodo;


//==================================================================================================
import android.content.Context;
import android.content.SharedPreferences;
import android.support.test.rule.ActivityTestRule;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import smartloc.truckPhone.R;
import smartloc.truckPhone.activities.MainActivity;

import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.action.ViewActions.click;
import static android.support.test.espresso.action.ViewActions.pressBack;
import static android.support.test.espresso.assertion.ViewAssertions.matches;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withText;

/**
 * This class contains methods that are used for testing behavior of dialog_window showing info
 * about refusing RODO agreement when application is running for the second time.
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-23-01
 */
@RunWith(AndroidJUnit4.class)
public class MainActivitySecondRunWithoutRodoAccepted_EspressoTest {


    // RULES
    //==============================================================================================
    @Rule
    public ActivityTestRule<MainActivity> activityTestRule = new ActivityTestRule<MainActivity>(MainActivity.class, false, true) {

        @Override
        protected void beforeActivityLaunched() {
            super.beforeActivityLaunched();

            SharedPreferences preferences = getInstrumentation().getTargetContext()
                    .getSharedPreferences("smartloc.truckPhone", Context.MODE_PRIVATE);

            SharedPreferences.Editor editor = preferences.edit();

            editor.putBoolean("firstRun", false);
            editor.putBoolean("rodoAgreement", false);
            editor.commit();
        }
    };


    // TESTS
    //==============================================================================================
    /**
     * This method is used for checking if dialog_window with info about refusing RODO is displayed.
     */
    @Test
    public void checkIfRodoRefusedDialogIsDisplayed() {

        onView(withText(R.string.rodo_ok_button_text))
                .perform(click());

        onView(withText(R.string.button_quit_smartloc))
                .check(matches(isDisplayed()));

        onView(withText(R.string.buton_back_to_rodo))
                .perform(pressBack())
                .check(matches(isDisplayed()));
    }
}
