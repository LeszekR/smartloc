package smartloc.truckphone.info.infoForPhoneUser.controller.problems;

import org.junit.Before;
import org.junit.Test;

import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.globals.utils.EPhoneSettings;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto_AppLaunched;

import static org.junit.Assert.assertNotNull;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTimeMs;

/**
 * This class contains methods that test opening various device settings
 *
 * @author Dominik Kreński
 * @since 06/02/2020
 */
public class OpenSettings_Test extends InstrTestBaseUiAuto_AppLaunched {

    Util util;

    @Before
    public void setUp() {
        super.setUp();
        util = appGraph.util();
    }

    @Test  // FIXED on Android version 24 06-04-2022
    public void wifiSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.WIFI);
        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), waitTimeMs());

        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));

        assertNotNull(button);
    }

    @Test
    public void mobileSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.MOBILE_DATA);
        device.wait(Until.hasObject(By.res("com.android.settings:id/icon")), waitTimeMs());

        UiObject icon = device.findObject(new UiSelector().resourceId("com.android.settings:id/icon"));

        assertNotNull(icon);
    }

    @Test
    public void roamingSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.ROAMING);
        device.wait(Until.hasObject(By.res("android:id/checkbox")), waitTimeMs());

        UiObject checkbox = device.findObject(new UiSelector().resourceId("android:id/checkbox"));

        assertNotNull(checkbox);
    }

    @Test
    public void locationSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.LOCATION);
        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), waitTimeMs());

        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));
        assertNotNull(button);
    }

    @Test
    public void appPermissionsSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.PERMISSIONS);
        device.wait(Until.hasObject(By.text("SmartLoc")), waitTimeMs());

        UiObject text = device.findObject(new UiSelector().text("SmartLoc"));
        assertNotNull(text);
    }

    @Test
    public void appNotificationsSettingsTest() {
        util.openPhoneSettings(EPhoneSettings.NOTIFICATIONS);
        device.wait(Until.hasObject(By.text("SmartLoc")), waitTimeMs());

        UiObject text = device.findObject(new UiSelector().text("SmartLoc"));
        assertNotNull(text);
    }
}
