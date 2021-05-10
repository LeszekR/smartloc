//package smartloc.truckphone.infoForPhoneUser.dialogs.rodo;
//
//import android.content.Context;
//import android.content.SharedPreferences;
//
//import org.junit.Rule;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import androidx.test.rule.ActivityTestRule;
//import androidx.test.ext.junit.runners.AndroidJUnit4;
//import smartloc.truckphone.R;
//import smartloc.truckphone.main.view.ActvMain;
//
//import static androidx.test.espresso.Espresso.onView;
//import static androidx.test.espresso.assertion.ViewAssertions.matches;
//import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
//import static androidx.test.espresso.matcher.ViewMatchers.withId;
//import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
//
//
///**
// * This class contains method that is used for testing if DlgAskRodoActv is displayed on the screen
// * when application is running for the first time.
// *
// * @author Dominik Kreński
// * @version 1.0
// * @since 2019-01-23
// */
//@RunWith(AndroidJUnit4.class)
//public class ActvMainRodoFirstRun_EspressoTest {
//
//
//    // RULES
//    //==============================================================================================
//    @Rule
//    public ActivityTestRule<ActvMain> activityTestRule = new ActivityTestRule<ActvMain>(ActvMain.class, false, true) {
//
//        @Override
//        protected void beforeActivityLaunched() {
//            super.beforeActivityLaunched();
//
//            SharedPreferences preferences = getInstrumentation().getTargetContext()
//                    .getSharedPreferences("smartloc.truckphone", Context.MODE_PRIVATE);
//
//            SharedPreferences.Editor editor = preferences.edit();
//
//            editor.putBoolean("firstRun", true);
//            editor.putBoolean("rodoAgreement", false);
//            editor.commit();
//        }
//    };
//
//
//    // TESTS
//    //==============================================================================================
//    /**
//     * This method is used for checking if DlgAskRodoActv is displayed properly when application
//     * is running for the firs time.
//     */
//    @Test
//    public void checkIfRodoNotificationDialogIsDisplayedAtFirstApplicationRun() {
//
//        onView(withId(R.id.rodo_text_view))
//                .check(matches(isDisplayed()));
//    }
//}
