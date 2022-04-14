package smartloc.truckphone.main.controller.main;

import org.junit.Before;
import org.junit.Test;

import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocationManager;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto_AppLaunched;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.reset;


public class AppStateInstrTest extends InstrTestBaseUiAuto_AppLaunched {


    @Before
    public void setUp() {
        super.setUp();
        reset(appStateSpy);
    }

    @Test
    public void gpsOnTest() {
        ((InstrTestLocationManager) appGraph.locationManager()).useRealLocationManager(mainSpy);
        appStateSpy.realCheckProblems(EProblem.GPS_OFF);

        uiGpsSwitch(SwitchState.ON);
        assertTrue(appStateSpy.isGpsOn());

        uiGpsSwitch(SwitchState.OFF);
        assertFalse(appStateSpy.isGpsOn());

        uiGpsSwitch(SwitchState.ON);
        assertTrue(appStateSpy.isGpsOn());

        uiGpsSwitch(SwitchState.OFF);
        assertFalse(appStateSpy.isGpsOn());
    }


    // =============================================================================================
    @Test  // FIXME 0: fix test on ver 28
    public void gsmDataOnTest() {
        uiGsmDataSwitch(SwitchState.OFF);
        assertFalse(appStateSpy.isGsmDataOn());

        uiGsmDataSwitch(SwitchState.ON);
        assertTrue(appStateSpy.isGsmDataOn());

        uiGsmDataSwitch(SwitchState.OFF);
        assertFalse(appStateSpy.isGsmDataOn());

        uiGsmDataSwitch(SwitchState.ON);
        assertTrue(appStateSpy.isGsmDataOn());
    }
    // =============================================================================================
    @Test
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
}

