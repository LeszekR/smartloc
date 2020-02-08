package smartloc.truckPhone.espresso_robolectric.rodo;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;
import smartloc.truckPhone.R;
import smartloc.truckPhone.main.view.ActvMain;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;


//==================================================================================================
/**
 * This class contains method for checking if dialog_window with info about refusing RODO
 * is not displayed.
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-23-01
 */
@RunWith(AndroidJUnit4.class)
public class ActvMainSecondRunWithRodoAccepted_EspressoTest {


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
