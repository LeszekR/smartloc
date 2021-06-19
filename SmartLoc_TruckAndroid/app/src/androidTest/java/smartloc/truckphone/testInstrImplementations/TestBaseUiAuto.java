package smartloc.truckphone.testInstrImplementations;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;

import org.jetbrains.annotations.NotNull;
import org.junit.After;
import org.junit.Before;

import java.io.IOException;
import java.util.Objects;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.filters.SdkSuppress;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.BySelector;
import androidx.test.uiautomator.SearchCondition;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;
import smartloc.truckphone.utils.InstrTestUtils;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.reset;
import static smartloc.truckphone.utils.InstrTestUtils.PACKAGE_NAME;
import static smartloc.truckphone.utils.InstrTestUtils.returnToApplicationFromRecent;
import static smartloc.truckphone.utils.InstrTestUtils.waitTime;


@SdkSuppress(minSdkVersion = 18)
public class TestBaseUiAuto {

    protected final String TAG = getClass().getSimpleName();

    protected UiDevice device;
    protected Context context;
    protected AppGraph appGraph;
    protected MockMain mockMain;
    protected MainLoopEngine mainLoopEngineSpy;
    protected SpyMainLoop mainLoopSpy;
    protected SpyAppState appStateSpy;
    protected SpyProblemFixer problemFixerSpy;
    protected SpyDialogs dialogsSpy;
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
        grantPermissions(
                Manifest.permission.INTERNET,
                Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
                Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        context = ApplicationProvider.getApplicationContext();
        appGraph = ((Main) context).appGraph;

        // Mocks, Spies
        mockMain = (MockMain) appGraph.main();
        mainLoopSpy = (SpyMainLoop) appGraph.mainLoop();
        mainLoopEngineSpy = appGraph.mainLoopEngine();
        appStateSpy = (SpyAppState) appGraph.appState();
        problemFixerSpy = (SpyProblemFixer) appGraph.problemFixer();
        dialogsSpy = (SpyDialogs) appGraph.dialogs();
        reset(mockMain, mainLoopSpy, appStateSpy, problemFixerSpy, dialogsSpy);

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

    @After
    public void tearDown() throws Exception {
//        cancelAllNotifications();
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
                Until.hasObject(By.pkg(device.getLauncherPackageName()).depth(0)),
                waitTime()));
    }

    protected void waitForTextId(int textid) {
        assertTrue(device.wait(Until.hasObject(byTextId(textid)), waitTime()));
    }

    protected BySelector byTextId(Integer textId) {
        assert textId != null;
        return byText(stringRes(textId));
    }

    protected UiSelector uiTextId(Integer textId) {
        assert textId != null;
        return new UiSelector().text(stringRes(textId));
    }

    //    protected UiSelector byText(@NotNull String textStr) {
    protected BySelector byText(@NotNull String textStr) {
//        return new UiSelector().text(text);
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
        for (String permission : permissions) {
            permissionGrant(permission);
        }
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
}
