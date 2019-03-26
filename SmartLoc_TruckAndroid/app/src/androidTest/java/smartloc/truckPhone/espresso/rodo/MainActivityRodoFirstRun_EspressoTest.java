package smartloc.truckPhone.espresso.rodo;

import android.content.Context;
import android.content.SharedPreferences;
import android.support.test.rule.ActivityTestRule;
import android.support.test.runner.AndroidJUnit4;

import static android.support.test.espresso.Espresso.onView;
import static android.support.test.espresso.matcher.ViewMatchers.isDisplayed;
import static android.support.test.espresso.matcher.ViewMatchers.withId;
import static android.support.test.espresso.assertion.ViewAssertions.matches;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import smartloc.truckPhone.R;
import smartloc.truckPhone.activities.MainActivity;

import static android.support.test.InstrumentationRegistry.getInstrumentation;

/**
 * This class contains method that is used for testing if RodoActivity is displayed on the screen
 * when application is running for the first time.
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-01-23
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityRodoFirstRun_EspressoTest {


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

            editor.putBoolean("firstRun", true);
            editor.putBoolean("rodoAgreement", false);
            editor.commit();
        }
    };


    // TESTS
    //==============================================================================================
    /**
     * This method is used for checking if RodoActivity is displayed properly when application
     * is running for the firs time.
     */
    @Test
    public void checkIfRodoNotificationDialogIsDisplayedAtFirstApplicationRun() {

        onView(withId(R.id.rodo_text_view))
                .check(matches(isDisplayed()));
    }
}
