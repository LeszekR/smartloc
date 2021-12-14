package smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;
import android.provider.Settings;

import org.jetbrains.annotations.NotNull;
import org.junit.Before;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.filters.SdkSuppress;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.BySelector;
import androidx.test.uiautomator.SearchCondition;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMain;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.SwitchState;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestAppState;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestDialogs;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;
import smartloc.truckphone.utilsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestProblemFixer;
import smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.reset;
import static smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils.PACKAGE_NAME;
import static smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils.returnToApplicationFromRecent;
import static smartloc.truckphone.utilsForInstrTests.instrTestTools.InstrTestUtils.waitTime;


@SdkSuppress(minSdkVersion = 18)
public class InstrTestBaseUiAuto {

    protected final String TAG = getClass().getSimpleName();

    protected UiDevice device;
    protected Context context;
    protected AppGraph appGraph;
    protected InstrTestMain mainSpy;
    protected MainLoopEngine mainLoopEngineSpy;
    protected InstrTestMainLoop mainLoopSpy;
    protected InstrTestAppState appStateSpy;
    protected InstrTestProblemFixer problemFixerSpy;
    protected InstrTestDialogs dialogsSpy;
    protected Reminders reminders;

    protected Notifications notifications;

//    @Rule
//    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(
//            Manifest.permission.INTERNET,
//            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
//            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
//            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
//            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

    @Before
    public void setUp() {
        InstrTestUtils.disableAnimationsOnEmulator();

        grantPermissions(
                Manifest.permission.INTERNET,
                Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
                Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        context = ApplicationProvider.getApplicationContext();
        appGraph = ((Main) context).appGraph;

        // Mocks, Spies
        mainSpy = (InstrTestMain) appGraph.main();
        mainLoopSpy = (InstrTestMainLoop) appGraph.mainLoop();
        mainLoopEngineSpy = appGraph.mainLoopEngine();
        appStateSpy = (InstrTestAppState) appGraph.appState();
        problemFixerSpy = (InstrTestProblemFixer) appGraph.problemFixer();
        dialogsSpy = (InstrTestDialogs) appGraph.dialogs();
        reset(mainSpy, mainLoopSpy, appStateSpy, problemFixerSpy, dialogsSpy);

        // real objects
        notifications = appGraph.notifications();
        reminders = appGraph.reminders();

        // Initialize UiDevice instance
        mainLoopSpy.stopTaskLoop();
        appGraph.debugSettings().doDebugInit();
        cancelAllNotifications();
        device = UiDevice.getInstance(getInstrumentation());
        device.pressHome();
    }


    protected void launchApp() {
        // Wait for the launcher
        final String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), InstrTestUtils.waitTime());

        // Launch the application
        Intent intent = Objects
                .requireNonNull(context.getPackageManager().getLaunchIntentForPackage(InstrTestUtils.PACKAGE_NAME))
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        // Wait for activity to appear
        waitForApp();
    }

    protected void waitForApp() {
        assertTrue(device.wait(
                Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)),
                waitTime()));
//        assertTrue(device.wait(
//                Until.hasObject(By.pkg(device.getLauncherPackageName()).depth(0)),
//                waitTime()));
    }

    protected void waitForTextId(int textid) {
        assertTrue(device.wait(Until.hasObject(byTextId(textid)), waitTime()));
    }

    protected void waitForTextContains(@NotNull String text) {
        assertTrue(device.wait(Until.hasObject(By.textContains(text)), waitTime()));
    }

    protected BySelector byTextId(Integer textId) {
        assert textId != null;
        return byText(stringRes(textId));
    }

    protected UiSelector uiTextId(Integer textId) {
        assert textId != null;
        return new UiSelector().text(stringRes(textId));
    }

    protected BySelector byText(@NotNull String textStr) {
        return By.text(textStr);
    }

    @NotNull
    protected SearchCondition<Boolean> untilGoneByTextContainsId(int textId) {
        return Until.gone(getByTextIdContains(textId));
    }

    @NotNull
    protected SearchCondition<Boolean> untilGoneByTextContains(@NotNull String text) {
        return Until.gone(getByTextContains(text));
    }

    @NotNull
    protected SearchCondition<Boolean> untilHasByTextContainsId(int textId) {
        return Until.hasObject(getByTextIdContains(textId));
    }

    @NotNull
    protected SearchCondition<Boolean> untilHasByTextContains(@NotNull String text) {
        return Until.hasObject(getByTextContains(text));
    }

    protected BySelector getByTextIdContains(int textId) {
        return getByTextContains(stringRes(textId));
    }

    protected BySelector getByTextContains(@NotNull String text) {
        return By.textContains(text);
    }

    protected void click_textIdContains(int textId) {
        assertTrue(device.wait(untilHasByTextContainsId(textId), waitTime()));
        device.findObject(getByTextIdContains(textId)).click();
    }

    protected boolean click_byText(@NotNull String text, boolean mustFindIt, boolean waitTillGone) {
        boolean hasIt = device.wait(Until.hasObject(By.text(text)), waitTime());
        if (mustFindIt)
            assertTrue(hasIt);
        if (hasIt)
            device.findObject(By.text(text)).click();
        if (waitTillGone)
            device.wait(Until.gone(By.text(text)), waitTime());
        return hasIt;
    }

    protected String stringRes(int stringInt) {
        return context.getString(stringInt);
    }

    protected void goToBackground_AndBackToTop() throws UiObjectNotFoundException, RemoteException {
        device.pressHome();
        returnToApplicationFromRecent(device);
        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
    }

    protected void goToBackground_Kill_AndBackToTop() throws UiObjectNotFoundException, RemoteException, IOException {
        device.pressHome();
        InstrTestUtils.killApp();
        returnToApplicationFromRecent(device);
        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
        int i = 0;
    }

    protected void permissionGrant(@NotNull String permission) {
        InstrTestUtils.adbExec("pm", "grant", PACKAGE_NAME, permission);
    }

    protected void permissionRevoke(@NotNull String permission) {
        InstrTestUtils.adbExec("pm", "revoke", PACKAGE_NAME, permission);
    }

    private void grantPermissions(@NotNull String... permissions) {
        for (String permission : permissions)
            permissionGrant(permission);
    }


    // =============================================================================================
    protected void cancelAllNotifications() {
        notifications.cancelAskReminders();
        notifications.cancelAskGps();
        notifications.cancelAskSwitchToGps();
        notifications.cancelAskTracking();
        notifications.cancelNewMessage();
        notifications.cancelNewOrder();
    }

    protected void checkTapNotifAndDialog(int notifTextId, int buttonTextId, boolean closeDialog) {
        checkTapNotifAndDialog(notifTextId, context.getString(buttonTextId), closeDialog);
    }

    protected void checkTapNotifAndDialog(int notifTextId, @NotNull String buttonText, boolean closeDialog) {
        device.openNotification();

        assertTrue(device.wait(untilHasByTextContainsId(notifTextId), waitTime()));
        device.findObject(getByTextIdContains(notifTextId)).click();

        assertTrue(device.wait(untilHasByTextContains(buttonText), waitTime()));

        if (closeDialog) {
            device.findObject(getByTextContains(buttonText)).click();
            assertTrue(device.wait(untilGoneByTextContains(buttonText), waitTime()));
        }
    }

    protected void checkShowCancelNotification(int textId,
                                               @NotNull Runnable showNotif,
                                               @NotNull Runnable cancelNotif) {
        device.openNotification();

        showNotif.run();
        assertTrue(device.wait(untilHasByTextContainsId(textId), waitTime()));

        cancelNotif.run();
        assertTrue(device.wait(untilGoneByTextContainsId(textId), waitTime()));
    }

    protected void checkTapNotification(@NotNull Runnable showNotif,
                                        int notifTextId,
                                        int resultTextId) {
        checkTapNotification(showNotif, notifTextId, stringRes(resultTextId));
    }

    protected void checkTapNotification(@NotNull Runnable showNotif,
                                        int notifTextId,
                                        @NotNull String resultText) {
        showNotif.run();
        clickNotification(notifTextId);
        assertTrue(device.wait(Until.hasObject(By.textContains(resultText)), waitTime()));
    }

    protected void clickNotification(int notifTextId) {
        device.openNotification();
        assertTrue(device.wait(untilHasByTextContainsId(notifTextId), waitTime()));
        device.findObject(getByTextIdContains(notifTextId)).click();
    }

    protected void gpsSwitch(SwitchState switchState) {
        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), waitTime());
        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));

        try {
            switch (switchState) {
                case ON:
                    if (button.getText().equals("OFF"))
                        button.click();
                    break;
                case OFF:
                    if (button.getText().equals("ON"))
                        button.click();
            }
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
        }

        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
    }

    protected void wifiSwitch(SwitchState switchState) {
        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), waitTime());
        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));

        try {
            switch (switchState) {
                case ON:
                    if (button.getText().equals("OFF"))
                        button.click();
                    break;
                case OFF:
                    if (button.getText().equals("ON"))
                        button.click();
                    break;
            }
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
        }

        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
    }

    protected void gsmDataSwitch(SwitchState switchState) {
        Intent intent = new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        boolean hasMenu = click_byText("Data usage", false, true);

        device.wait(Until.hasObject(By.res("com.android.settings:id/switchWidget")), waitTime());
        List<UiObject2> switchList;
        switchList = device.findObjects(By.clazz("android.widget.Switch"));
        if (switchList.size() == 0)
            switchList = device.findObjects(By.res("com.android.settings:id/switchWidget"));

        UiObject2 switchWidg = switchList.get(0);

        switch (switchState) {
            case ON:
                if (switchWidg.getText().equals("OFF") || !switchWidg.isChecked())
                    switchWidg.click();
                break;
            case OFF:
                if (switchWidg.getText().equals("ON") || switchWidg.isChecked())
                    switchWidg.click();
                break;
        }

        click_byText("OK", false, true);

        device.pressBack();
        if (hasMenu) device.pressBack();

        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
    }
}
