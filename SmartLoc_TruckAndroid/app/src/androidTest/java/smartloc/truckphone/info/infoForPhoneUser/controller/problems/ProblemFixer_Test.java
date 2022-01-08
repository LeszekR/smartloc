package smartloc.truckphone.info.infoForPhoneUser.controller.problems;

import org.junit.Before;
import org.junit.Test;

import smartloc.truckphone.R;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBaseUiAuto;

public class ProblemFixer_Test extends InstrTestBaseUiAuto {

    @Before
    public void setUp() {
        super.setUp();
        problemFixerSpy.setUseRealMethods(true);
    }

    @Test
    public void fix_GPS_OFF() {
        launchApp();
        gpsSwitch(SwitchState.OFF);
        problemFixerSpy.fix(EProblem.GPS_OFF);
        waitForTextContains("OK");
    }

    @Test
    public void fix_SWITCH_TO_GPS() {
        launchApp();
        gpsSwitch(SwitchState.OFF);
        problemFixerSpy.fix(EProblem.SWITCH_TO_GPS);
        waitForTextContains("OK");
    }

    @Test
    public void openMessagesActivity__whenAppVisible() {
        launchApp();
        problemFixerSpy.fix(EProblem.MESSAGE_NEW);
        waitForTextId(R.string.activity_messages_title);
    }

    @Test
    public void openMessagesActivity__whenAppNotVisible() {
        problemFixerSpy.fix(EProblem.MESSAGE_NEW);
        waitForTextId(R.string.activity_messages_title);
    }

    @Test
    public void openAllOrdersActivity__whenAppVisible() {
        launchApp();
        problemFixerSpy.fix(EProblem.ORDER_NEW);
        waitForTextId(R.string.activity_orders_all_title);
    }

    @Test
    public void openAllOrdersActivity__whenAppNotVisible() {
        problemFixerSpy.fix(EProblem.ORDER_NEW);
        waitForTextId(R.string.activity_orders_all_title);
    }

//    @Test
//    public void openMainActivity__whenAppVisible() {
//        launchApp();
//        UiObject button = device.findObject(uiTextId(R.string.activity_order_current_title));
//
//        try {
//            button.click();
//            waitForTextId(R.string.activity_order_current_title);
//
//            problemFixerSpy.fix(EProblem.TRACKING_OFF);
//            waitForTextId(R.id.button_current_order);
////            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
////            UiObject object = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_tracking"));
////            assertNotNull(object);
//        } catch (UiObjectNotFoundException ex) {
//            System.out.println(ex.getMessage());
//        }
//    }
//
//    @Test
//    public void openMainActivity__whenAppNotVisible() {
//        UiObject button = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_current_order"));
//
//        try {
//            button.click();
//            waitForTextId(R.id.button_current_order);
////            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/curr_order_title")), waitTime());
//            device.pressHome();
//            waitForApp();
//
//            problemFixerSpy.fix(EProblem.TRACKING_OFF);
//            waitForTextId(R.id.button_current_order);
//            waitForTextId(R.id.button_tracking);
////            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
////            UiObject object = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_tracking"));
////            assertNotNull(object);
//
//        } catch (UiObjectNotFoundException ex) {
//            System.out.println(ex.getMessage());
//        }
//    }
}
