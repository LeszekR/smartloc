package smartloc.info.infoForPhoneUser.view.dialogs;

import org.junit.Test;

import smartloc.exceptions.MException;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.testToolsInstrumented.instrumentedTestTools.DialogsTestBase;
import smartloc.testToolsInstrumented.instrumentedTestTools.EInstrTestException;
import smartloc.truckPhone.R;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class DialogsTest_AllDialogs extends DialogsTestBase {

    @Test
    public void a03_androidDaggerMocking() {
        doNothing().when(problemFixer).fix(EProblem.GOOGLE_MISSING);

        when(appState.isRodoAccepted()).thenReturn(true);
        assertTrue(appState.isRodoAccepted());

        when(appState.isRodoAccepted()).thenReturn(false);
        assertFalse(appState.isRodoAccepted());

        problemFixer.fix((EProblem.GOOGLE_MISSING));
    }

    @Test
    public void cantCopyFromUnreadOrd() {
        String message = main.getString(R.string.dialog_info_cant_copy_unread_order);
        String buttonText = main.getString(R.string.button_ok);

        dialogs.cantCopyFromUnreadOrd();

        onView(withText(message)).check(matches(isDisplayed()));
        onView(withText(buttonText)).check(matches(isDisplayed())).perform(click());
        onView(withText(message)).check(doesNotExist());
    }

    @Test
    public void infoZeroCurrOrders() {
        String message = main.getString(R.string.dialog_info_zero_curr_orders);
        String buttonText = main.getString(R.string.button_ok);

        dialogs.infoZeroCurrOrders();

        onView(withText(message)).check(matches(isDisplayed()));
        onView(withText(buttonText)).check(matches(isDisplayed())).perform(click());
        onView(withText(message)).check(doesNotExist());
    }

    @Test
    public void showAuthProgres() {
        when(appState.isAuthCheckerWorking()).thenReturn(true);

        String message = main.getString(R.string.dialog_info_auth_in_progres);
        String buttonText = main.getString(R.string.button_auth_close_window_smartloc_continues);

        dialogs.showAuthProgres();

        onView(withId(R.string.dialog_info_auth_in_progres)).check(matches(isDisplayed()));
//        onView(withText(message)).check(matches(isDisplayed()));
        onView(withText(R.string.dialog_auth_firebase_id)).check(matches(isDisplayed()));
        onView(withText(R.string.dialog_auth_password)).check(matches(isDisplayed()));

        // TODO adjust when icons and progressbars get bound with actual state of auth
        onView(withId(R.id.auth_firebase_icon)).check(matches(isDisplayed()));
        onView(withId(R.id.auth_password_progressbar)).check(matches(isDisplayed()));

        onView(withText(buttonText)).check(matches(isDisplayed())).perform(click());
        onView(withId(R.layout.dialog_auth_progres)).check(doesNotExist());
    }

    @Test
    public void infoServerStatus() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void repeatInfoServerStatus() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void locTrackerStart() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void locTrackerStop() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askEnableTracking() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void repeatAskEnableTracking() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askEnableNetwork() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void repeatAskEnableNetwork() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askEnableCamera() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void repeatAskEnableCamera() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askEnableGallery() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void repeatAskEnableGallery() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askEnableAuth() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void repeatAskEnableAuth() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askRodo() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askPhoneNo() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askInstallGoogle() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askTurnOnGoogle() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askPermissionsAll() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askDoExit() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void askDoNotExit() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }
}