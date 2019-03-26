package smartloc.truckPhone.espresso.rodo;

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
import static android.support.test.espresso.assertion.ViewAssertions.doesNotExist;
import static android.support.test.espresso.matcher.ViewMatchers.withText;


//==================================================================================================
/**
 * This class contains method for checking if dialog_window with info about refusing RODO
 * is not displayed.
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-23-01
 */
@RunWith(AndroidJUnit4.class)
public class MainActivitySecondRunWithRodoAccepted_EspressoTest {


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
            editor.putBoolean("rodoAgreement", true);
            editor.commit();
        }
    };


    // TESTS
    //==============================================================================================
    /**
     * This method checks if info about refusing RODO is not displayed.
     */
    @Test
    public void checkIfRodoRefusedDialogIsNotDisplayed() {

        onView(withText(R.string.button_quit_smartloc))
                .check(doesNotExist());
    }
}
