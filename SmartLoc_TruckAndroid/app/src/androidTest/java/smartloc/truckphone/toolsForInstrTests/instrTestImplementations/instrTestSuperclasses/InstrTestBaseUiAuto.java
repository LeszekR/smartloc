package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.RemoteException;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.view.KeyEvent;

import org.jetbrains.annotations.NotNull;
import org.junit.After;
import org.junit.Before;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

import androidx.test.filters.SdkSuppress;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.BySelector;
import androidx.test.uiautomator.SearchCondition;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiScrollable;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingLock;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocationManager;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.EInstrTestException;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static smartloc.truckphone.globals.utils.UtilStatic.isVersionExactly;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GPS_OFF;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PACKAGE_NAME;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTime;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState.ON;


@SdkSuppress(minSdkVersion = 18)
public class InstrTestBaseUiAuto extends InstrTestBase {

    protected UiDevice device;
    protected Context context;

    protected WaitingThread waitingThread;


    @Before
    public void setUp() {
        super.setUp();
//        context = ApplicationProvider.getApplicationContext();
        context = mainSpy;

        cancelAllNotifications();
        WaitingLock.activate();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(getInstrumentation());
        device.pressHome();
    }

    @After
    public void tearDown() {
        // If exception was thrown by Espresso then here we may still have running WaitingThread
        WaitingUtils.killThread(waitingThread);
        WaitingLock.deactivate();
    }

    /**
     * LAUNCH, HIDE, RESTORE THE APP
     */
    // =============================================================================================
    protected void uiLaunchApp() {
//        final String launcherPackage = device.getLauncherPackageName();

        Intent intent = Objects
                .requireNonNull(context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME))
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);

        context.startActivity(intent);

        uiWaitForApp();
    }

    protected void uiWaitForApp() {
        assertTrue(uiIsAppVisible());
    }

    protected boolean uiIsAppVisible() {
        waitingThread_A = WaitingUtils.justStartWaitingWithTask(
                3,  // it's only to try several times - the real timeout goes on in device.wait()
                1,  // it's only to try several times - the real timeout goes on in device.wait()
                () ->  device.wait(
                        Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)),
                        waitTime()));
        WaitingUtils.joinWaitingThread(waitingThread_A);

        return device.wait(
                Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)),
                waitTime());
    }

    protected void uiGoToBackground_AndBackToTop() {
        device.pressHome();
        uiReturnToApplicationFromRecent(device);
        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
    }

    protected void uiGoToBackground_Kill_AndBackToTop() {
        device.pressHome();
        InstrTestUtils.adbKillApp();
        uiReturnToApplicationFromRecent(device);
        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
        int i = 0;
    }

    public void uiReturnToApplicationFromRecent(UiDevice device) {

        try {
            device.pressRecentApps();
            device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), waitTime());
            device.pressKeyCode(KeyEvent.KEYCODE_APP_SWITCH);

            // ALTERNATIVE SOLUTION
//            if (UtilStatic.minVersion_P()) {
//                Point point = device.getDisplaySizeDp();
//                device.click(point.x, point.y);
////            device.click(device.getDisplayWidth() / 2, device.getDisplayHeight() / 2);}
//
//            } else {
//                uiFindAppInRecentApps(device, APP_NAME).click();
//            }

        } catch (RemoteException e) {
//        } catch (RemoteException | UiObjectNotFoundException e) {
            e.printStackTrace();
        }
        /**/
        int i = 0;
    }

    public UiObject2 uiFindAppInRecentApps(UiDevice device, String appName) throws UiObjectNotFoundException {

        UiObject2 app = null;

        // Get all instances of android.widget.FrameLayout
        List<UiObject2> frameLayouts = device.findObjects(By.clazz("android.widget.FrameLayout"));
//        List<UiObject2> frameLayouts = device.findObjects(By.res("com.android.systemui:id/recent_item"));

        // Select only elements that are clickable
        List<UiObject2> clickableLayouts = new LinkedList<>();

        for (UiObject2 object : frameLayouts)
            if (object.isClickable())
                clickableLayouts.add(object);

        // Iterate over above collection to find element withSimple TextView containing text SmartLoc
        for (UiObject2 object : clickableLayouts) {
            if (object.findObject(By.text(appName)) != null) {
                app = object;
                break;
            }
        }

        if (app == null)
            throw new UiObjectNotFoundException("SmartLoc application not found");

        return app;
    }


    /**
     * SET THE PHONE
     */
    // =============================================================================================
    protected void uiGpsSwitch(SwitchState switchState) {
        uiGpsSwitch(device, mainSpy, switchState);
    }

    public void uiGpsSwitch(@NotNull UiDevice device, @NotNull Main main, SwitchState switchState) {
        final boolean waitForAppVisible = appStateSpy.isAppVisible();

        boolean isOn = ((LocationManager) main.getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled(LocationManager.GPS_PROVIDER);
        if (isOn == switchState.equals(ON))
            return;

        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        main.startActivity(intent);

        UiObject switchGPS = device.findObject(new UiSelector().className("android.widget.Switch"));

        try {
            switch (switchState) {
                case ON:
                    if (switchGPS.getText().equals("OFF") || !switchGPS.isChecked())
                        switchGPS.click();
                    break;
                case OFF:
                    if (switchGPS.getText().equals("ON") || switchGPS.isChecked())
                        switchGPS.click();
            }
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
        }

        goBackToApp(1, waitForAppVisible);
        waitForOsSetGps(switchState.equals(ON));
    }

    protected void realToggleGps(boolean on) {
        ((InstrTestLocationManager) locationManagerSpy).useRealLocationManager(mainSpy);
        appStateSpy.realCheckProblems(GPS_OFF);

        if (on) {
            uiGpsSwitch(SwitchState.ON);
            assertTrue(appStateSpy.isGpsOn());
        } else {
            uiGpsSwitch(SwitchState.OFF);
            assertFalse(appStateSpy.isGpsOn());
        }
    }

    private void waitForOsSetGps(boolean gpsActive) {
        int interval = 100;
        int n = (int) (waitTime() / interval);
        for (int i = 0; i < n; i++)
            if (appStateSpy.isGpsOn() == gpsActive)
                break;
            else
                WaitingUtils.justBlockAndWait(interval, interval);
    }

    protected void uiGsmDataSwitch(SwitchState switchState) {
        uiGsmDataSwitch(device, mainSpy, switchState);
    }

    protected void uiGsmDataSwitch(@NotNull UiDevice device, @NotNull Main main, SwitchState switchState) {
        final boolean isVisible = appStateSpy.isAppVisible();

        TelephonyManager telephonyManager = ((TelephonyManager) main.getSystemService(Context.TELEPHONY_SERVICE));
        boolean isOn;
        if (Build.VERSION.SDK_INT < 26)
            isOn = (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
                    && (telephonyManager.getDataState() != TelephonyManager.DATA_DISCONNECTED);
        else
            isOn = telephonyManager.isDataEnabled();
        if (isOn == switchState.equals(ON))
            return;

        Intent intent = new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        main.startActivity(intent);
        int nPressBack = 1;

        List<UiObject2> switchList;
        UiObject2 switchGSM;

        if (isVersionExactly(28)) {
            uiClick_byTextContains(true, true, "Network & internet");
            uiClick_byTextContains(true, true, "obile network");
            nPressBack += 2;
        } else {
            nPressBack += uiClick_byTextContains(true, true, "Data usage") ? 1 : 0;
        }

        switchList = device.findObjects(By.clazz("android.widget.Switch"));
        if (switchList.size() == 0)
            switchList = device.findObjects(By.res("com.android.settings:id/switchWidget"));
        switchGSM = switchList.get(0);

        switch (switchState) {
            case ON:
                if (switchGSM.getText().equals("OFF") || !switchGSM.isChecked())
                    switchGSM.click();
                break;
            case OFF:
                if (switchGSM.getText().equals("ON") || switchGSM.isChecked())
                    switchGSM.click();
                break;
        }

        if (!isVersionExactly(28))
            uiClick_byTextContains(false, true, "OK");

        goBackToApp(nPressBack, isVisible);
    }

    private void goBackToApp(int nPressBack, boolean waitForAppVisible) {
        for (int i = 0; i < nPressBack; i++)
            device.pressBack();
        if (uiWaitForTextsContained("Improve location"))
            device.pressBack();
        if (waitForAppVisible)
            uiWaitForApp();
    }

    protected void uiWifiSwitch(SwitchState switchState) {
        final boolean waitForAppVisible = appStateSpy.isAppVisible();

        boolean isOn = ((WifiManager) mainSpy.getSystemService(Context.WIFI_SERVICE)).isWifiEnabled();
        if (isOn == switchState.equals(ON))
            return;

        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), waitTime());
        UiObject switchWIFI = device.findObject(new UiSelector().className("android.widget.Switch"));

        try {
            switch (switchState) {
                case ON:
                    if (switchWIFI.getText().equals("OFF"))
                        switchWIFI.click();
                    break;
                case OFF:
                    if (switchWIFI.getText().equals("ON"))
                        switchWIFI.click();
                    break;
            }
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
        }

        goBackToApp(1, waitForAppVisible);
    }

    public UiObject uiOpenPermissions(UiDevice device) throws UiObjectNotFoundException {

        UiObject perm = device.findObject(new UiSelector()
                .resourceId("android:id/list")).getChild(new UiSelector().index(3));

        if (perm == null)
            throw new UiObjectNotFoundException("Application cannot be found in Recent Apps");

        return perm;
    }


    /**
     * WAIT FOR
     */
    // =============================================================================================
    protected void uiWaitForTextId(int textId) {
        assertTrue(device.wait(Until.hasObject(uiByTextId(textId)), waitTime()));
    }

    protected void uiWaitForTextContains(@NotNull String text) {
        assertTrue(device.wait(Until.hasObject(By.textContains(text)), waitTime()));
    }

    private boolean uiWaitForTextsContained(@NotNull String... buttonTexts) {
        for (String tx : buttonTexts) {
            if (device.wait(uiUntilHasByTextContains(tx), waitTime()))
                return true;
        }
        return false;
    }

    private Boolean uiWaitUntilGoneByTextContains(@NotNull String... buttonTexts) {
        for (String tx : buttonTexts)
            return device.wait(uiUntilGoneByTextContains(tx), waitTime()) != null;
        return false;
    }

    private Boolean uiWaitUntilGoneByTextContainsId(@NotNull Integer... buttonTextIds) {
        for (int textId : buttonTextIds)
            return device.wait(uiUntilGoneByTextContainsId(textId), waitTime()) != null;
        return false;
    }


    /**
     * SELECTORS
     */
    // =============================================================================================
    protected BySelector uiByText(@NotNull String textStr) {
        return By.text(textStr);
    }

    protected BySelector uiByTextId(int textId) {
        return uiByText(stringRes(textId));
    }

    protected BySelector uiGetByText(@NotNull String text) {
        return By.textContains(text);
    }

    private UiObject2 uiByTextsContained(@NotNull String... buttonTexts) {
        for (String tx : buttonTexts) {
            if (device.wait(Until.hasObject(uiGetByText(tx)), waitTime()))
                return device.findObject(uiGetByTextContains(tx));
        }
        return null;
    }

    @NotNull
    protected SearchCondition<Boolean> uiUntilGoneByTextContainsId(int textId) {
        return Until.gone(uiGetByTextContainsId(textId));
    }

    @NotNull
    protected SearchCondition<Boolean> uiUntilGoneByTextContains(@NotNull String text) {
        return Until.gone(uiGetByTextContains(text));
    }

    @NotNull
    protected SearchCondition<Boolean> uiUntilHasByTextContainsId(int textId) {
        return Until.hasObject(uiGetByTextContainsId(textId));
    }

    @NotNull
    protected SearchCondition<Boolean> uiUntilHasByTextContains(@NotNull String text) {
        return Until.hasObject(uiGetByTextContains(text));
    }

    @NotNull
    protected SearchCondition<Boolean> uiUntilHasByTextId(int textId) {
        return Until.hasObject(uiByTextId(textId));
    }

    @NotNull
    protected SearchCondition<Boolean> uiUntilHasByText(@NotNull String text) {
        return Until.hasObject(uiGetByText(text));
    }

    protected BySelector uiGetByTextContainsId(int textId) {
        return uiGetByTextContains(stringRes(textId));
    }

    protected BySelector uiGetByTextContains(@NotNull String text) {
        return By.textContains(text);
    }

    public UiObject uiFindButtonByResourceId(UiDevice device, String resourceId) throws UiObjectNotFoundException {
        UiObject button = device.findObject(new UiSelector()
                .resourceId(resourceId)
                .className("android.widget.Button"));

        if (button == null)
            throw new UiObjectNotFoundException("Cannot find state_list_button_main withSimple given resource id");

        return button;
    }


    /**
     * CLICK SOMETHING
     */
    // =============================================================================================
    protected void uiClick_textIdContains(int textId) {
        assertTrue(device.wait(uiUntilHasByTextContainsId(textId), waitTime()));
        device.findObject(uiGetByTextContainsId(textId)).click();
    }

    protected boolean uiClick_byTextContains(boolean mustFindIt, boolean waitTillGone, @NotNull String... texts) {
        UiObject2 object = uiByTextsContained(texts);
        boolean hasIt = object != null;
        if (mustFindIt)
            assertTrue(hasIt);
        if (hasIt)
            object.click();
        if (waitTillGone)
            uiWaitUntilGoneByTextContains(texts);
        return hasIt;
    }


    /**
     * NOTIFICATIONS
     */
    // =============================================================================================
    protected void uiCheckTapNotification(@NotNull Runnable showNotifRunnable,
                                          int notifTextId,
                                          int resultTextId) {
        uiCheckTapNotification(showNotifRunnable, notifTextId, stringRes(resultTextId));
    }

    protected void uiCheckTapNotification(@NotNull Runnable showNotifRunnable,
                                          int notifTextId,
                                          @NotNull String... resultTexts) {
        showNotifRunnable.run();
        uiClick_Notification(notifTextId);

        boolean hasText = uiWaitForTextsContained(resultTexts);
        assertTrue(hasText);
    }

    protected void uiCheckTapNotifAndDialog(int notifTextId,
                                            int buttonTextId,
                                            boolean closeDialog) {
        uiCheckTapNotifAndDialog(notifTextId, closeDialog, context.getString(buttonTextId));
    }

    protected void uiCheckTapNotifAndDialog(int notifTextId,
                                            boolean closeDialog,
                                            @NotNull String... buttonTexts) {

        uiClick_Notification(notifTextId);

        assertTrue(uiWaitForTextsContained(buttonTexts));

        if (closeDialog) {
            uiByTextsContained(buttonTexts).click();
            assertTrue(uiWaitUntilGoneByTextContains(buttonTexts));
        }
    }

    protected void uiCheckShowCancelNotification(int notifTextId,
                                                 @NotNull Runnable showNotif,
                                                 @NotNull Runnable cancelNotif) {
        device.openNotification();

        showNotif.run();
        assertTrue(device.wait(uiUntilHasByTextContainsId(notifTextId), waitTime()));

        cancelNotif.run();
        assertTrue(device.wait(uiUntilGoneByTextContainsId(notifTextId), waitTime()));
    }

    protected void uiClick_Notification(int notifTextId) {
        try {
            uiFindInNotifications(notifTextId).click();
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
        }
    }

    protected UiObject uiFindInNotifications(int notifTextId) {
        device.openNotification();
        device.wait(Until.hasObject(By.pkg("com.android.systemui")), waitTime());

        // If notifications have been folded under "SmartLoc" title we need to unfold them.
        // Otherwise UiAutomator can find and click our text but it will not fire notification-click
        // event and the test will fail
        UiObject2 compoundNotifications = device.findObject(By.text("SmartLoc"));
        if (compoundNotifications != null)
            compoundNotifications.click();

        /*
         * https://stackoverflow.com/questions/28444765/how-to-detect-headsup-notification-in-uiautomator
         * access Notification Center through resource id, package name, class name.
         * if you want to check resource id, package name or class name of the specific view
         * in the screen, run 'uiautomatorviewer' from command.
         */
        UiSelector notificationStackScroller = new UiSelector()
                .packageName("com.android.systemui")
                .resourceId("com.android.systemui:id/notification_stack_scroller");
//        UiObject notificationStackScrollerUiObject = device.findObject(notificationStackScroller);
//        assertTrue(notificationStackScrollerUiObject.exists());

        UiScrollable notificationStack = new UiScrollable(notificationStackScroller);
        assertTrue(notificationStack.exists());

        UiObject notif;
        try {
            notif = notificationStack.getChildByText(new UiSelector().className("android.widget.TextView"), stringRes(notifTextId));
            assertNotNull(notif);
            return notif;
        } catch (UiObjectNotFoundException e) {
            throw MException.get(EInstrTestException.VIEW_NOT_FOUND, TAG);
        }
    }

//    protected void uiClick_Notification(int notifTextId) {
//        device.openNotification();
//
//        // NEVER remove this line - UiAutomator is not stable then, can fail to find the object
//        assertTrue(device.wait(uiUntilHasByTextContainsId(notifTextId), waitTime()));
//
//        UiObject2 notifObject = device.findObject(uiGetByTextContainsId(notifTextId));
//        assertNotNull(notifObject);
//        notifObject.click();
//        device.wait(uiUntilGoneByTextContainsId(notifTextId), waitTime());
//    }
}
