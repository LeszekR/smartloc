package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.junit.Ignore;
import org.junit.Test;

import smartloc.truckphone.R;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto_AppLaunched;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.EInstrTestException;

import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.isShowing;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.killApp;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.returnToApplicationFromRecent;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.viewWithTextId;

@Ignore("Can't kill app in mid-test - test framework crashes then")
public class DialogsTest_KillAppAndReturn extends InstrTestBaseUiAuto_AppLaunched {

    // ALL TESTS HERE ARE REPLACED WITH ActvDebug - button: restoreDialogsAfterAppKilled
    // there you can manually test killing the app and restoring dialogs
    // UNTIL a way is found of testing kill-restore the app (so far the framework crashes then)


    // APP RETURNING FROM OS OR RECENTS KILL SHOWS LAST AND ALL SCHEDULED DIALOGS
    @Ignore("Can't kill app in mid-test - test framework crashes then")
    @Test
    public void withAnyDialogOnTop__whenAppBackKilledReturns__showsLastDialog() {
        viewWithTextId(R.string.button_main_all_orders).check(isShowing());
        device.pressHome();
        killApp();
        returnToApplicationFromRecent(device);
        viewWithTextId(R.string.button_main_all_orders).check(isShowing());
    }

    @Ignore("Can't kill app in mid-test - test framework crashes then")
    @Test
    public void withDialogOnTop_andFullQueue__whenAppBackKilledReturns__showsLastDialog_thenAllFromQueue() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Ignore("Can't kill app in mid-test - test framework crashes then")
    @Test
    public void withNoDialogOnTop_andFullQueue__whenAppBackKilledReturns__showsAllDialogsFromQueue() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    // APP RETURNING FROM OS OR RECENTS KILL WITH NO DIALOGS SHOWS NO DIALOGS
    @Ignore("Can't kill app in mid-test - test framework crashes then")
    @Test
    public void withNoDialogOnTop_andEmptyQueue__whenAppBackKilledReturns__showsNoDialog_norThrows() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Ignore("Can't kill app in mid-test - test framework crashes then")
    @Test
    public void withNoDialogOnTop_andFullQueue__whenAppBackKilledReturns__showsDialogsFromQueue() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }


    // APP QUIT REMOVES ALL DIALOGS
    @Ignore("Can't kill app in mid-test - test framework crashes then")
    @Test
    public void withDialogOnTop_whenUserQuitsAndOpensApp__showsNoDialog() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Ignore("Can't kill app in mid-test - test framework crashes then")
    @Test
    public void withDialogInQueue_whenUserQuitsAndOpensApp__showsNoDialog() {
        throw MException.get(EInstrTestException.UNIMPLEMENTED_TEST, TAG);
    }

}