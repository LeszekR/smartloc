package smartloc.truckPhone.espresso_robolectric.rodo;


//==================================================================================================
import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import androidx.test.rule.ActivityTestRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import smartloc.truckPhone.R;
import smartloc.truckPhone.main.view.ActvMain;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.pressBack;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;


/**
 * This class contains methods that are used for testing behavior of dialog_window showing info
 * about refusing RODO agreement when application is running for the second time.
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-23-01
 */
@RunWith(AndroidJUnit4.class)
public class ActvMainSecondRunWithoutRodoAccepted_EspressoTest {


    // RULES
    //==============================================================================================
    @Rule
    public ActivityTestRule<ActvMain> activityTestRule = new ActivityTestRule<ActvMain>(ActvMain.class, false, true) {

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
