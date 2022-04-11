package smartloc.truckphone.info.infoForPhoneUser.controller.problems;

import org.junit.Before;
import org.junit.Test;

import smartloc.truckphone.R;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase;
import smartloc.truckphone.toolsForInstrTests.instrTestUtils.SwitchState;

public class ProblemFixer_Test extends InstrTestBase {

    @Before
    public void setUp() {
        super.setUp();
        problemFixerSpy.setUseRealMethods(true);
    }

    @Test  // FIXME 0: on Android version 30
    public void fix_GPS_OFF() {
        uiLaunchApp();
        uiGpsSwitch(SwitchState.OFF);
        problemFixerSpy.fix(EProblem.GPS_OFF);
        uiWaitAssertVisibleTextContains("OK");
    }

    @Test
    public void fix_SWITCH_TO_GPS() {
        uiLaunchApp();
        uiGpsSwitch(SwitchState.OFF);
        problemFixerSpy.fix(EProblem.SWITCH_TO_GPS);
        uiWaitAssertVisibleTextContains("OK");
    }

    @Test
    public void openMessagesActivity__whenAppVisible() {
        uiLaunchApp();
        problemFixerSpy.fix(EProblem.MESSAGE_NEW);
        uiWaitAssertVisibleTextId(R.string.activity_messages_title);
    }

    @Test
    public void openMessagesActivity__whenAppNotVisible() {
        problemFixerSpy.fix(EProblem.MESSAGE_NEW);
        uiWaitAssertVisibleTextId(R.string.activity_messages_title);
    }

    @Test
    public void openAllOrdersActivity__whenAppVisible() {
        uiLaunchApp();
        problemFixerSpy.fix(EProblem.ORDER_NEW);
        uiWaitAssertVisibleTextId(R.string.activity_orders_all_title);
    }

    @Test
        public void openAllOrdersActivity__whenAppNotVisible() {
        problemFixerSpy.fix(EProblem.ORDER_NEW);
        uiWaitAssertVisibleTextId(R.string.activity_orders_all_title);
    }

//    @Test
//    public void openMainActivity__whenAppVisible() {
//        uiLaunchApp();
//        UiObject button = device.findObject(uiTextId(R.string.activity_order_current_title));
//
//        try {
//            button.click();
//            uiWaitAssertVisibleTextId(R.string.activity_order_current_title);
//
//            problemFixerSpy.fix(EProblem.TRACKING_OFF);
//            uiWaitAssertVisibleTextId(R.id.button_current_order);
////            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTimeMs());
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
//            uiWaitAssertVisibleTextId(R.id.button_current_order);
////            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/curr_order_title")), waitTimeMs());
//            device.pressHome();
//            uiAssertAppVisible();
//
//            problemFixerSpy.fix(EProblem.TRACKING_OFF);
//            uiWaitAssertVisibleTextId(R.id.button_current_order);
//            uiWaitAssertVisibleTextId(R.id.button_tracking);
////            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTimeMs());
////            UiObject object = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_tracking"));
////            assertNotNull(object);
//
//        } catch (UiObjectNotFoundException ex) {
//            System.out.println(ex.getMessage());
//        }
//    }
}
