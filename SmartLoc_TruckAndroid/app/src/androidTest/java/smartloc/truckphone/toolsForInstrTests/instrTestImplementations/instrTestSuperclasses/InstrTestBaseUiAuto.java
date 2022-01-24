package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.RemoteException;
import android.provider.Settings;
import android.telephony.TelephonyManager;

import org.jetbrains.annotations.NotNull;
import org.junit.Before;

import java.io.IOException;
import java.util.LinkedList;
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
import smartloc.truckphone.R;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static smartloc.truckphone.globals.utils.UtilStatic.isVersionExactly;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.APP_NAME;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PACKAGE_NAME;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTime;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState.ON;


@SdkSuppress(minSdkVersion = 18)
public class InstrTestBaseUiAuto extends InstrTestBase {

    protected UiDevice device;
    protected Context context;


    @Before
    public void setUp() {
        super.setUp();
        context = ApplicationProvider.getApplicationContext();

        cancelAllNotifications();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(getInstrumentation());
        device.pressHome();
    }


    /**
     * LAUNCH, HIDE, RESTORE THE APP
     */
    // =============================================================================================
    protected void launchApp() {
        final String launcherPackage = device.getLauncherPackageName();
        device.wait(
                Until.hasObject(By.pkg(launcherPackage).depth(0)),
                waitTime());

        Intent intent = Objects
                .requireNonNull(context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME))
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        assertTrue(isUiAppVisibleWait());
    }

    protected void waitForApp() {
        assertTrue(device.wait(
                Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)),
                waitTime()));
    }

    protected void goToBackground_AndBackToTop() throws UiObjectNotFoundException, RemoteException {
        device.pressHome();
        returnToApplicationFromRecent(device);
        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
    }

    protected void goToBackground_Kill_AndBackToTop() throws UiObjectNotFoundException, RemoteException, IOException {
        device.pressHome();
        InstrTestUtils.adbKillApp();
        returnToApplicationFromRecent(device);
        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
        int i = 0;
    }

    public UiObject2 findAppInRecentApps(UiDevice device, String appName) throws UiObjectNotFoundException {

        // Get all instances of android.widget.FrameLayout
        List<UiObject2> frameLayouts = device.findObjects(By.clazz("android.widget.FrameLayout"));

        // Select only elements that are clickable
        List<UiObject2> clickableLayouts = new LinkedList<>();

        for (UiObject2 object : frameLayouts) {
            if (object.isClickable())
                clickableLayouts.add(object);
        }

        UiObject2 app = null;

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

    public void returnToApplicationFromRecent(UiDevice device) {
        try {
            device.pressRecentApps();
            device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), waitTime());
            findAppInRecentApps(device, APP_NAME).click();
        } catch (RemoteException | UiObjectNotFoundException e) {
            e.printStackTrace();
        }
    }


    /**
     * SET THE PHONE
     */
    // =============================================================================================
    protected void gpsSwitch(SwitchState switchState) {
        gpsSwitch(device, mainSpy, switchState);
    }

    public void gpsSwitch(@NotNull UiDevice device, @NotNull Main main, SwitchState switchState) {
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

        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
    }

    protected void gsmDataSwitch(SwitchState switchState) {
        gsmDataSwitch(device, mainSpy, switchState);
    }

    // TODO 0: move all UiAutomator utils to class for all tests to see
    protected void gsmDataSwitch(@NotNull UiDevice device, @NotNull Main main, SwitchState switchState) {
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
            clickUiAuto_byText("Network & internet", false, true);
            clickUiAuto_byText("Mobile network", false, true);
            nPressBack += 2;
        } else {
            nPressBack += clickUiAuto_byText("Data usage", false, true) ? 1 : 0;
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
            clickUiAuto_byText("OK", false, true);

        for (int i = 0; i < nPressBack; i++)
            device.pressBack();

        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
    }

    protected void wifiSwitch(SwitchState switchState) {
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

        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
    }

    public UiObject openPermissions(UiDevice device) throws UiObjectNotFoundException {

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
    protected void waitForTextId(int textid) {
        assertTrue(device.wait(Until.hasObject(byTextId(textid)), waitTime()));
    }

    protected void waitForTextContains(@NotNull String text) {
        assertTrue(waitUiForVisibleText(text));
    }

    protected Boolean isUiAppVisibleWait() {
        return  isUiAppVisible(waitTime());
    }

    protected Boolean isUiAppVisibleNow() {
        return  isUiAppVisible(20);
    }

    private Boolean isUiAppVisible(long waitMs) {
        return device.wait(
                Until.hasObject(By.text(stringRes(R.string.button_main_current_order))),
                waitMs);
    }


    /**
     * SELECTORS
     */
    // =============================================================================================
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

    private UiObject2 getByTextsContained(@NotNull String... buttonTexts) {
        UiObject2 found = null;
        for (String tx : buttonTexts) {
            found = device.findObject(getByTextContains(tx));
            if (found != null)
                break;
        }
        return found;
    }

    protected BySelector byTextId(Integer textId) {
        assert textId != null;
        return byText(stringRes(textId));
    }

    protected Boolean waitUiForVisibleText(@NotNull String text) {
        return device.wait(Until.hasObject(By.textContains(text)), waitTime());
    }

    private Boolean waitUntilGoneByTextContains(@NotNull String... buttonTexts) {
//        Boolean gone = null;
        for (String tx : buttonTexts)
            return device.wait(untilGoneByTextContains(tx), waitTime()) != null;
//            gone &= device.wait(untilGoneByTextContains(tx), waitTime());
//        return gone;
        return false;
    }

    private boolean waitUntilHasByText(@NotNull String... buttonTexts) {
        boolean found = false;
        for (String tx : buttonTexts) {
            if (device.wait(untilHasByTextContains(tx), waitTime()))
                return true;
        }
        return false;
    }

    public UiObject findButtonByResourceId(UiDevice device, String resourceId) throws UiObjectNotFoundException {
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
    protected void clickUiAuto_textIdContains(int textId) {
        assertTrue(device.wait(untilHasByTextContainsId(textId), waitTime()));
        device.findObject(getByTextIdContains(textId)).click();
    }

    protected boolean clickUiAuto_byText(@NotNull String text, boolean mustFindIt, boolean waitTillGone) {
        boolean hasIt = device.wait(Until.hasObject(By.text(text)), waitTime());
        if (mustFindIt)
            assertTrue(hasIt);
        if (hasIt)
            device.findObject(By.text(text)).click();
        if (waitTillGone)
            device.wait(Until.gone(By.text(text)), waitTime());
        return hasIt;
    }


    /**
     * NOTIFICATIONS
     */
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
        checkTapNotifAndDialog(notifTextId, closeDialog, context.getString(buttonTextId));
    }

    protected void checkTapNotifAndDialog(int notifTextId,
                                          boolean closeDialog,
                                          @NotNull String... buttonTexts) {
        device.openNotification();

        boolean found = device.wait(untilHasByTextContainsId(notifTextId), waitTime());

        if (!found && isVersionExactly(28)) {
            List<UiObject2> objects = device.findObjects(By.text("SmartLoc"));
            for (UiObject2 o : objects) {
                o.click();
                found = device.wait(untilHasByTextContainsId(notifTextId), waitTime());
                if (found) break;
            }
        }
        assertTrue(found);

        device.findObject(getByTextIdContains(notifTextId)).click();

        assertTrue(waitUntilHasByText(buttonTexts));

        if (closeDialog) {
            getByTextsContained(buttonTexts).click();
            assertTrue(waitUntilGoneByTextContains(buttonTexts));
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
                                        @NotNull String... resultTexts) {
        showNotif.run();
        clickUiAuto_Notification(notifTextId);

//        ArrayList<Matcher> matcherList = new ArrayList();
//        for (String tx : resultTexts)
//            matcherList.add(withText(tx));
//
//        onView(anyOf(matcherList)).check(isShowing());

        boolean hasText = false;
        for (String tx : resultTexts)
            if (waitUiForVisibleText(tx)) {
                hasText = true;
                break;
            }
        assertTrue(hasText);
    }

    protected void clickUiAuto_Notification(int notifTextId) {
        device.openNotification();
//        assertTrue(device.wait(untilHasByTextContainsId(notifTextId), waitTime()));
        UiObject2 notifObject = device.findObject(getByTextIdContains(notifTextId));
        assertNotNull(notifObject);
        notifObject.click();
    }
}
