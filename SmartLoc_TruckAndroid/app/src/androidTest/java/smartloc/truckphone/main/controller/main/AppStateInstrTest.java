package smartloc.truckphone.main.controller.main;

import android.content.Intent;
import android.provider.Settings;

import org.junit.Ignore;
import org.junit.Test;

import java.util.List;

import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.testInstrImplementations.SwitchState;
import smartloc.truckphone.testInstrImplementations.TestBaseUiAuto_AppLaunched;
import smartloc.truckphone.utils.InstrTestUtils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;


public class AppStateInstrTest extends TestBaseUiAuto_AppLaunched {

    @Test
    public void gpsOnTest() {
        try {
            gpsSwitch(SwitchState.ON);
            assertTrue(appStateSpy.isGpsOn());
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void gpsOffTest() {
        try {
            gpsSwitch(SwitchState.OFF);
            assertFalse(appStateSpy.isGpsOn());
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void gpsSwitch(SwitchState switchState) throws UiObjectNotFoundException {
        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), InstrTestUtils.waitTime());
        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));

        switch (switchState) {
            case ON:
                if (button.getText().equals("OFF"))
                    button.click();
                break;
            case OFF:
                if (button.getText().equals("ON"))
                    button.click();
        }

        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), InstrTestUtils.waitTime());
    }


    // =============================================================================================
    @Test
    public void wifiOffTest() {
        try {
            wifiSwitch(SwitchState.OFF);
            assertFalse(appStateSpy.isWifiOn());
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void wifiOnTest() {
        // TODO 0: fix the test
        // PROVIDE WIFI FOR THE EMULATOR - failed so far
        // https://stackoverflow.com/questions/50670547/android-studio-android-emulator-wifi-connected-with-no-internet
        // https://cafonsomota.medium.com/android-emulator-when-theres-no-connection-to-the-internet-129e8b63b7ce
        // https://stackoverflow.com/questions/64351341/android-studio-emulator-settings
        try {
            wifiSwitch(SwitchState.ON);
            // FIXME 9: WiFi test works, WiFi is On, but appState returns incorrect result here
            //  possibly because "No Wi-Fi networks available" - in such a case the result is correct
            assertTrue(appStateSpy.isWifiOn());
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Ignore("Only use with breakpoint to manually set the phone")
    @Test
    public void wifiOnButNotConnectedTest() {
        assertFalse(appStateSpy.hasWifiSignal());
    }

    @Ignore("Only use with breakpoint to manually set the phone")
    @Test
    public void wifiOnAndConnectedToNetworkTest() {
        assertTrue(appStateSpy.hasWifiSignal());
    }

    private void wifiSwitch(SwitchState switchState) throws UiObjectNotFoundException {
        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.clazz("android.widget.Switch")), InstrTestUtils.waitTime());
        UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));

        switch (switchState) {
            case ON:
                if (button.getText().equals("OFF")) {
                    button.click();
                }
                break;
            case OFF:
                if (button.getText().equals("ON")) {
                    button.click();
                }
                break;
        }

        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), InstrTestUtils.waitTime());
    }

    // =============================================================================================
    @Test
    public void gsmOffTest() {
        try {
            gsmSwitch(SwitchState.OFF);
            assertFalse(appStateSpy.isGsmDataOn());
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void gsmOnTest() {
        try {
            gsmSwitch(SwitchState.ON);
            assertTrue(appStateSpy.isGsmDataOn());
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void gsmSwitch(SwitchState switchState) throws UiObjectNotFoundException {
        Intent intent = new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.res("com.android.settings:id/switchWidget")), InstrTestUtils.waitTime());
        List<UiObject2> listSwitch = device.findObjects(By.res("com.android.settings:id/switchWidget"));

        if (listSwitch.size() > 0)
            switch (switchState) {
                case ON:
                    if (listSwitch.get(3).getText().equals("OFF"))
                        listSwitch.get(3).click();
                    break;
                case OFF:
                    if (listSwitch.get(3).getText().equals("ON"))
                        listSwitch.get(3).click();
                    break;
            }

        else {
            device.findObjects(By.text("Data usage")).get(0).click();
            UiObject button = device.findObject(new UiSelector().className("android.widget.Switch"));
            switch (switchState) {
                case ON:
                    if (!button.isChecked())
                        button.click();
                    break;
                case OFF:
                    if (button.isChecked()) {
                        button.click();
                        device.findObject(By.text("OK")).click();
                    }
            }
        }
        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), InstrTestUtils.waitTime());
    }
}

