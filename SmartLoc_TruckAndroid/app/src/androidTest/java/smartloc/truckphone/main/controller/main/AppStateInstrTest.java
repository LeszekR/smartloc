package smartloc.truckphone.main.controller.main;

import org.junit.Test;

import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocationManager;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto_AppLaunched;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;


public class AppStateInstrTest extends InstrTestBaseUiAuto_AppLaunched {

    @Test  // FIXME 0: fix test on Android version 24
    public void gpsOnTest() {
        ((InstrTestLocationManager) appGraph.locationManager()).useRealLocationManager(mainSpy);
        uiGpsSwitch(SwitchState.ON);
        assertTrue(appStateSpy.isGpsOn());
    }

    @Test
    public void gpsOffTest() {
        ((InstrTestLocationManager) appGraph.locationManager()).useRealLocationManager(mainSpy);
        appStateSpy.realCheckProblems(EProblem.GPS_OFF);
        uiGpsSwitch(SwitchState.OFF);
        assertFalse(appStateSpy.isGpsOn());
    }

    // =============================================================================================
    @Test  // FIXME 0: fix test on Android version 24, 30
    public void wifiOffTest() {
        uiWifiSwitch(SwitchState.OFF);
        assertFalse(appStateSpy.isWifiOn());
    }

//    @Ignore("Ignore until can provide wi-fi networks available for the test")
//    @Test  // TODO 1: make test if necessary
//    public void wifiOnTest() {
//        // FIXME 9: WiFi test works, WiFi is On, but appState returns incorrect result here
//        //  possibly because "No Wi-Fi networks available" - in such a case the result is correct
//        // TODO 9: PROVIDE WIFI FOR THE EMULATOR - failed so far
//        // https://stackoverflow.com/questions/50670547/android-studio-android-emulator-wifi-connected-with-no-internet
//        // https://cafonsomota.medium.com/android-emulator-when-theres-no-connection-to-the-internet-129e8b63b7ce
//        // https://stackoverflow.com/questions/64351341/android-studio-emulator-settings
//        uiWifiSwitch(SwitchState.ON);
//        System.out.println("WiFi is On, but appState returns incorrect result here possibly because " +
//                "\"No Wi-Fi networks available\" - in such a case the result is correct");
//        assertTrue(appStateSpy.isWifiOn());
//    }
//
//    @Ignore("Only use withSimple breakpoint to manually set the phone")
//    @Test  // TODO 1: make test if necessary
//    public void wifiOnButNotConnectedTest() {
//        assertFalse(appStateSpy.hasWifiSignal());
//    }
//
//    @Ignore("Only use withSimple breakpoint to manually set the phone")
//    @Test  // TODO 1: make test if necessary
//    public void wifiOnAndConnectedToNetworkTest() {
//        assertTrue(appStateSpy.hasWifiSignal());
//    }

    // =============================================================================================
    @Test   // FIXME 0: fix test on Android version 30
    public void gsmDataOffTest() {
        uiGsmDataSwitch(SwitchState.OFF);
        assertFalse(appStateSpy.isGsmDataOn());
    }

    @Test
    public void gsmDataOnTest() {
        uiGsmDataSwitch(SwitchState.ON);
        assertTrue(appStateSpy.isGsmDataOn());
    }
}

