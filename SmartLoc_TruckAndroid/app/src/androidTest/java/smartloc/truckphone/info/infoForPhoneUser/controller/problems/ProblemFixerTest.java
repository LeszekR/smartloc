package smartloc.truckphone.info.infoForPhoneUser.controller.problems;

import org.junit.Before;
import org.junit.Test;

import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.R;
import smartloc.truckphone.testInstrImplementations.TestBaseUiAuto;

import static smartloc.truckphone.utils.InstrTestUtils.waitTime;

public class ProblemFixerTest extends TestBaseUiAuto {

    ProblemFixer problemFixer;

    @Before
    public void setUp() {
        super.setUp();
        problemFixer = appGraph.problemFixer();
    }

    @Test
    public void openMessagesActivity__whenAppVisible() {
        launchApp();
        problemFixer.fix(EProblem.MESSAGE_NEW);
        waitForTextId(R.id.text_msgs_title);
//        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/text_msgs_title")), waitTime());
//
//        assertNotNull(device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/text_msgs_title")));
    }

    @Test
    public void openMessagesActivity__whenAppNotVisible() {
        device.pressHome();
        device.wait(Until.hasObject(By.pkg(device.getLauncherPackageName()).depth(0)), waitTime());
        problemFixer.fix(EProblem.MESSAGE_NEW);
        waitForTextId(R.id.text_msgs_title);
    }


    @Test
    public void openAllOrdersActivity__whenAppVisible() {
        launchApp();
        problemFixer.fix(EProblem.ORDER_NEW);
        waitForTextId(R.string.activity_orders_all_title);
    }

    // TU PRZERWAŁEM
    // TODO 0: fix it! tests pass even though nothing shows on the screen
    @Test
    public void openAllOrdersActivity__whenAppNotVisible() {
        device.pressHome();
        device.wait(Until.hasObject(By.pkg(device.getLauncherPackageName()).depth(0)), waitTime());
        problemFixer.fix(EProblem.ORDER_NEW);
        waitForTextId(R.string.activity_orders_all_title);
    }

    @Test
    public void openMainActivity__whenAppVisible() {
        launchApp();
        UiObject button = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_current_order"));

        try {
            button.click();
            waitForTextId(R.id.curr_order_title);
//            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/curr_order_title")), waitTime());

            problemFixer.fix(EProblem.TRACKING_OFF);
            waitForTextId(R.id.button_current_order);
//            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
//            UiObject object = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_tracking"));
//            assertNotNull(object);
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void openMainActivity__whenAppNotVisible() {
        UiObject button = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_current_order"));

        try {
            button.click();
            waitForTextId(R.id.button_current_order);
//            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/curr_order_title")), waitTime());
            device.pressHome();
            device.wait(Until.hasObject(By.pkg(device.getLauncherPackageName()).depth(0)), waitTime());

            problemFixer.fix(EProblem.TRACKING_OFF);
            waitForTextId(R.id.button_current_order);
            waitForTextId(R.id.button_tracking);
//            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
//            UiObject object = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_tracking"));
//            assertNotNull(object);

        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }
}
