//package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.newBase;
//
//import android.Manifest;
//import android.content.Context;
//import android.content.Intent;
//import android.net.wifi.WifiManager;
//import android.os.Build;
//import android.os.RemoteException;
//import android.provider.Settings;
//import android.telephony.TelephonyManager;
//
//import org.jetbrains.annotations.NotNull;
//import org.junit.Before;
//
//import java.io.IOException;
//import java.util.List;
//import java.util.Objects;
//
//import androidx.test.core.app.ApplicationProvider;
//import androidx.test.filters.SdkSuppress;
//import androidx.test.uiautomator.By;
//import androidx.test.uiautomator.BySelector;
//import androidx.test.uiautomator.SearchCondition;
//import androidx.test.uiautomator.UiDevice;
//import androidx.test.uiautomator.UiObject;
//import androidx.test.uiautomator.UiObject2;
//import androidx.test.uiautomator.UiObjectNotFoundException;
//import androidx.test.uiautomator.UiSelector;
//import androidx.test.uiautomator.Until;
//import smartloc.truckphone.globals.dagger.AppGraph;
//import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
//import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
//import smartloc.truckphone.main.controller.main.Main;
//import smartloc.truckphone.main.controller.main.mainLoop.MainLoopEngine;
//import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestAppState;
//import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestDialogs;
//import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMain;
//import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;
//import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestProblemFixer;
//import smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils;
//import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;
//
//import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
//import static org.junit.Assert.assertNotNull;
//import static org.junit.Assert.assertTrue;
//import static org.mockito.Mockito.reset;
//import static smartloc.truckphone.globals.utils.UtilStatic.isVersionExactly;
//import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PACKAGE_NAME;
//import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.returnToApplicationFromRecent;
//import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTime;
//import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState.ON;
//
//
//@SdkSuppress(minSdkVersion = 18)
//public class InstrTestBaseUiAuto_OLD {
//
//    protected final String TAG = getClass().getSimpleName();
//
//    protected UiDevice device;
//    protected Context context;
//    protected AppGraph appGraph;
//    protected InstrTestMain mainSpy;
//    protected MainLoopEngine mainLoopEngineSpy;
//    protected InstrTestMainLoop mainLoopSpy;
//    protected InstrTestAppState appStateSpy;
//    protected InstrTestProblemFixer problemFixerSpy;
//    protected InstrTestDialogs dialogsSpy;
//    protected Reminders reminders;
//
//    protected Notifications notifications;
//
////    @Rule
////    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(
////            Manifest.permission.INTERNET,
////            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
////            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
////            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
////            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);
//
//    @Before
//    public void setUp() {
//        InstrTestUtils.disableAnimationsOnEmulator();
//
//        InstrTestUtils.adbGrantPermissions(
//                Manifest.permission.INTERNET,
//                Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
//                Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
//                Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
//                Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);
//
//        context = ApplicationProvider.getApplicationContext();
//        appGraph = ((Main) context).appGraph;
//
//        // Mocks, Spies
//        mainSpy = (InstrTestMain) appGraph.main();
//        mainLoopSpy = (InstrTestMainLoop) appGraph.mainLoop();
//        mainLoopEngineSpy = appGraph.mainLoopEngine();
//        appStateSpy = (InstrTestAppState) appGraph.appState();
//        problemFixerSpy = (InstrTestProblemFixer) appGraph.problemFixer();
//        dialogsSpy = (InstrTestDialogs) appGraph.dialogs();
//        reset(mainSpy, mainLoopSpy, appStateSpy, problemFixerSpy, dialogsSpy);
//
//        // real objects
//        notifications = appGraph.notifications();
//        reminders = appGraph.reminders();
//
//        // Initialize UiDevice instance
//        mainLoopSpy.stop();
//        appGraph.debugSettings().doDebugInit();
//        cancelAllNotifications();
//        device = UiDevice.getInstance(getInstrumentation());
//        device.pressHome();
//    }
//
//
//    protected void launchApp() {
//        final String launcherPackage = device.getLauncherPackageName();
//        device.wait(
//                Until.hasObject(By.pkg(launcherPackage).depth(0)),
//                waitTime());
//
//        Intent intent = Objects
//                .requireNonNull(context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME))
//                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
//        context.startActivity(intent);
//
//        assertTrue(device.wait(
//                Until.hasObject(By.text("SmartLoc")),
//                waitTime()));
//    }
//
//    protected void waitForApp() {
//        assertTrue(device.wait(
//                Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)),
//                waitTime()));
//    }
//
//    protected void waitForTextId(int textid) {
//        assertTrue(device.wait(Until.hasObject(byTextId(textid)), waitTime()));
//    }
//
//    protected void waitForTextContains(@NotNull String text) {
//        assertTrue(device.wait(Until.hasObject(By.textContains(text)), waitTime()));
//    }
//
//    protected BySelector byTextId(Integer textId) {
//        assert textId != null;
//        return byText(stringRes(textId));
//    }
//
//    protected UiSelector uiTextId(Integer textId) {
//        assert textId != null;
//        return new UiSelector().text(stringRes(textId));
//    }
//
//    protected BySelector byText(@NotNull String textStr) {
//        return By.text(textStr);
//    }
//
//    @NotNull
//    protected SearchCondition<Boolean> untilGoneByTextContainsId(int textId) {
//        return Until.gone(getByTextIdContains(textId));
//    }
//
//    @NotNull
//    protected SearchCondition<Boolean> untilGoneByTextContains(@NotNull String text) {
//        return Until.gone(getByTextContains(text));
//    }
//
//    @NotNull
//    protected SearchCondition<Boolean> untilHasByTextContainsId(int textId) {
//        return Until.hasObject(getByTextIdContains(textId));
//    }
//
//    @NotNull
//    protected SearchCondition<Boolean> untilHasByTextContains(@NotNull String text) {
//        return Until.hasObject(getByTextContains(text));
//    }
//
//    protected BySelector getByTextIdContains(int textId) {
//        return getByTextContains(stringRes(textId));
//    }
//
//    protected BySelector getByTextContains(@NotNull String text) {
//        return By.textContains(text);
//    }
//
//    protected void clickUiAuto_textIdContains(int textId) {
//        assertTrue(device.wait(untilHasByTextContainsId(textId), waitTime()));
//        device.findObject(getByTextIdContains(textId)).click();
//    }
//
//    protected boolean clickUiAuto_byText(@NotNull String text, boolean mustFindIt, boolean waitTillGone) {
//        boolean hasIt = device.wait(Until.hasObject(By.text(text)), waitTime());
//        if (mustFindIt)
//            assertTrue(hasIt);
//        if (hasIt)
//            device.findObject(By.text(text)).click();
//        if (waitTillGone)
//            device.wait(Until.gone(By.text(text)), waitTime());
//        return hasIt;
//    }
//
//    protected String stringRes(int stringInt) {
//        return context.getString(stringInt);
//    }
//
//    protected void goToBackground_AndBackToTop() throws UiObjectNotFoundException, RemoteException {
//        device.pressHome();
//        returnToApplicationFromRecent(device);
//        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
//    }
//
//    protected void goToBackground_Kill_AndBackToTop() throws UiObjectNotFoundException, RemoteException, IOException {
//        device.pressHome();
//        InstrTestUtils.adbKillApp();
//        returnToApplicationFromRecent(device);
//        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
//        int i = 0;
//    }
//
//
//    // =============================================================================================
//    protected void cancelAllNotifications() {
//        notifications.cancelAskReminders();
//        notifications.cancelAskGps();
//        notifications.cancelAskSwitchToGps();
//        notifications.cancelAskTracking();
//        notifications.cancelNewMessage();
//        notifications.cancelNewOrder();
//    }
//
//    protected void checkTapNotifAndDialog(int notifTextId, int buttonTextId, boolean closeDialog) {
//        checkTapNotifAndDialog(notifTextId, closeDialog, context.getString(buttonTextId));
//    }
//
//    protected void checkTapNotifAndDialog(int notifTextId,
//                                          boolean closeDialog,
//                                          @NotNull String... buttonTexts) {
//        device.openNotification();
//
//        boolean found = device.wait(untilHasByTextContainsId(notifTextId), waitTime());
//
//        if (!found && isVersionExactly(28)) {
//            List<UiObject2> objects = device.findObjects(By.text("SmartLoc"));
//            for (UiObject2 o : objects) {
//                o.click();
//                found = device.wait(untilHasByTextContainsId(notifTextId), waitTime());
//                if (found) break;
//            }
//        }
//        assertTrue(found);
//
//        device.findObject(getByTextIdContains(notifTextId)).click();
//
//        assertTrue(waitUntilHasByText(buttonTexts));
//
//        if (closeDialog) {
//            getByTextsContained(buttonTexts).click();
//            assertTrue(waitUntilGoneByTextContains(buttonTexts));
//        }
//    }
//
//    private UiObject2 getByTextsContained(@NotNull String... buttonTexts) {
//        UiObject2 found = null;
//        for (String tx : buttonTexts) {
//            found = device.findObject(getByTextContains(tx));
//            if (found != null)
//                break;
//        }
//        return found;
//    }
//
//    private Boolean waitUntilGoneByTextContains(@NotNull String... buttonTexts) {
////        Boolean gone = null;
//        for (String tx : buttonTexts)
//            return device.wait(untilGoneByTextContains(tx), waitTime()) != null;
////            gone &= device.wait(untilGoneByTextContains(tx), waitTime());
////        return gone;
//        return false;
//    }
//
//    private boolean waitUntilHasByText(@NotNull String... buttonTexts) {
//        boolean found = false;
//        for (String tx : buttonTexts) {
//            if (device.wait(untilHasByTextContains(tx), waitTime()))
//                return true;
//        }
//        return false;
//    }
//
//    protected void checkShowCancelNotification(int textId,
//                                               @NotNull Runnable showNotif,
//                                               @NotNull Runnable cancelNotif) {
//        device.openNotification();
//
//        showNotif.run();
//        assertTrue(device.wait(untilHasByTextContainsId(textId), waitTime()));
//
//        cancelNotif.run();
//        assertTrue(device.wait(untilGoneByTextContainsId(textId), waitTime()));
//    }
//
//    protected void checkTapNotification(@NotNull Runnable showNotif,
//                                        int notifTextId,
//                                        int resultTextId) {
//        checkTapNotification(showNotif, notifTextId, stringRes(resultTextId));
//    }
//
//    protected void checkTapNotification(@NotNull Runnable showNotif,
//                                        int notifTextId,
//                                        @NotNull String... resultTexts) {
//        showNotif.run();
//        clickUiAuto_Notification(notifTextId);
//
//        boolean hasText = false;
//        for (String tx : resultTexts)
//            if (device.wait(Until.hasObject(By.textContains(tx)), waitTime())) {
//                hasText = true;
//                break;
//            }
//        assertTrue(hasText);
//    }
//
//    protected void clickUiAuto_Notification(int notifTextId) {
//        device.openNotification();
////        assertTrue(device.wait(untilHasByTextContainsId(notifTextId), waitTime()));
//        UiObject2 notifObject = device.findObject(getByTextIdContains(notifTextId));
//        assertNotNull(notifObject);
//        notifObject.click();
//    }
//
//    protected void gpsSwitch(SwitchState switchState) {
//        InstrTestUtils.gpsSwitch(device, mainSpy, switchState);
//    }
//
//    protected void gsmDataSwitch(SwitchState switchState) {
//        gsmDataSwitch(device, mainSpy, switchState);
//    }
//
//    // TODO 0: move all UiAutomator utils to static class for all tests to see
//    protected void gsmDataSwitch(@NotNull UiDevice device, @NotNull Main main, SwitchState switchState) {
//        TelephonyManager telephonyManager = ((TelephonyManager) main.getSystemService(Context.TELEPHONY_SERVICE));
//        boolean isOn;
//        if (Build.VERSION.SDK_INT < 26)
//            isOn = (telephonyManager.getSimState() == TelephonyManager.SIM_STATE_READY)
//                    && (telephonyManager.getDataState() != TelephonyManager.DATA_DISCONNECTED);
//        else
//            isOn = telephonyManager.isDataEnabled();
//        if (isOn == switchState.equals(ON))
//            return;
//
//        Intent intent = new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        main.startActivity(intent);
//        int nPressBack = 1;
//
//        List<UiObject2> switchList;
//        UiObject2 switchGSM;
//
//        if (isVersionExactly(28)) {
//            clickUiAuto_byText("Network & internet", false, true);
//            clickUiAuto_byText("Mobile network", false, true);
//            nPressBack += 2;
//        } else {
//            nPressBack += clickUiAuto_byText("Data usage", false, true) ? 1 : 0;
//        }
//
//        switchList = device.findObjects(By.clazz("android.widget.Switch"));
//        if (switchList.size() == 0)
//            switchList = device.findObjects(By.res("com.android.settings:id/switchWidget"));
//        switchGSM = switchList.get(0);
//
//        switch (switchState) {
//            case ON:
//                if (switchGSM.getText().equals("OFF") || !switchGSM.isChecked())
//                    switchGSM.click();
//                break;
//            case OFF:
//                if (switchGSM.getText().equals("ON") || switchGSM.isChecked())
//                    switchGSM.click();
//                break;
//        }
//
//        if (!isVersionExactly(28))
//            clickUiAuto_byText("OK", false, true);
//
//        for (int i = 0; i < nPressBack; i++)
//            device.pressBack();
//
//        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
//    }
//
//    protected void wifiSwitch(SwitchState switchState) {
//        boolean isOn = ((WifiManager) mainSpy.getSystemService(Context.WIFI_SERVICE)).isWifiEnabled();
//        if (isOn == switchState.equals(ON))
//            return;
//
//        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        context.startActivity(intent);
//        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), waitTime());
//        UiObject switchWIFI = device.findObject(new UiSelector().className("android.widget.Switch"));
//
//        try {
//            switch (switchState) {
//                case ON:
//                    if (switchWIFI.getText().equals("OFF"))
//                        switchWIFI.click();
//                    break;
//                case OFF:
//                    if (switchWIFI.getText().equals("ON"))
//                        switchWIFI.click();
//                    break;
//            }
//        } catch (UiObjectNotFoundException e) {
//            e.printStackTrace();
//        }
//
//        device.pressBack();
//        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
//    }
//}
