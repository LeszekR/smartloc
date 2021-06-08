package smartloc.truckphone.OLD_TESTS_FIXED.visibility;

import org.junit.Before;
import org.junit.Test;

import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.features.messages.view.ActvMessages;
import smartloc.truckphone.features.messages.view.ActvMessagesQuick;
import smartloc.truckphone.features.orders.view.ActvOrderCurrent;
import smartloc.truckphone.features.orders.view.ActvOrdersAll;
import smartloc.truckphone.main.controller.main.VisibilityChecker;
import smartloc.truckphone.main.view.ActvMain;
import smartloc.truckphone.testInstrImplementations.TestBaseUiAuto_AppLaunched;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static smartloc.truckphone.utils.InstrTestUtils.waitTime;

public class VisibilityTest extends TestBaseUiAuto_AppLaunched {

    private VisibilityChecker visibilityChecker;
    @Before
    public void setUp() {
        super.setUp();
        visibilityChecker = appGraph.visibilityChecker();
    }

    @Test
    public void mainActivityVisibilityTest() throws UiObjectNotFoundException {

        // Get private property activityReferences via Reflection
        // Field activityReferences = Main.class.getDeclaredField("activityReferences");
        // activityReferences.setAccessible(true);

        // Check if MainActivity has been started
        UiObject currentOrderButton = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_current_order"));
        assertNotNull(currentOrderButton); // check if MainActivity is launched properly

        // check if application is visible
        assertTrue(visibilityChecker.isAppVisible());

        //================== CHECK IF MAIN ACTIVITY IS VISIBLE =================================
        assertTrue(visibilityChecker.isActivityVisible(ActvMain.class));
//            assertTrue(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());
        //======================================================================================

        //====== GO TO CURRENT ORDER ACTIVITY AND CHECK IF MAIN ACTIVITY IS NOT VISIBLE ========
        goToActivity("smartloc.truckphone:id/button_current_order", "smartloc.truckphone:id/curr_order_title");

        assertFalse(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //=========================== RETURN TO MAIN ACTIVITY ==================================
        returnToMainActivity();

        assertTrue(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //========================== GO TO ALL ORDERS ACTIVITY =================================
        goToActivity("smartloc.truckphone:id/button_all_orders", "smartloc.truckphone:id/but_quick_messages");

        assertFalse(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //============================ RETURN TO MAIN ACTIVITY =================================
        returnToMainActivity();

        assertTrue(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //========================= GO TO MESSAGES ACTIVITY ===================================
        goToActivity("smartloc.truckphone:id/button_messages_main", "smartloc.truckphone:id/text_msgs_but_photo_new");

        assertFalse(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //=========================== RETURN TO MAIN ACTIVITY ==================================
        returnToMainActivity();

        assertTrue(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //====================== GO TO QUICK MESSAGES ACTIVITY =================================
        goToActivity("smartloc.truckphone:id/button_quick_messages_main", "smartloc.truckphone:id/quick_msgs_but_loading_arrived");

        assertFalse(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //======================== RETURN TO MAIN ACTIVITY =====================================
        returnToMainActivity();

        assertTrue(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //=========== SET MAIN ACTIVITY IN BACKGROUND BY PRESSING HOME BUTTON ==================
        pressHomeButton();

        assertFalse(visibilityChecker.isActivityVisible(ActvMain.class));
        assertFalse(visibilityChecker.isAppVisible());
        // assertEquals(0, visibilityChecker.getActivityReferences());
    }

    @Test
    public void currentOrderActivityVisibilityTest() throws UiObjectNotFoundException {
        // Field activityReferences = Main.class.getDeclaredField("activityReferences");
        // activityReferences.setAccessible(true);

        //============================= GO TO CURRENT ORDER ACTIVITY ===========================
        goToActivity("smartloc.truckphone:id/button_current_order", "smartloc.truckphone:id/curr_order_title");

        assertTrue(visibilityChecker.isActivityVisible(ActvOrderCurrent.class));
        assertTrue(visibilityChecker.isAppVisible());
        assertFalse(visibilityChecker.isActivityVisible(ActvMain.class));
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //======================== RETURN TO MAIN ACTIVITY =====================================
        returnToMainActivity();

        assertFalse(visibilityChecker.isActivityVisible(ActvOrderCurrent.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //========RETURN TO CURRENT ORDER ACTIVITY AND PRESS HOME BUTTON =======================
        goToActivity("smartloc.truckphone:id/button_current_order", "smartloc.truckphone:id/curr_order_title");

        pressHomeButton();

        assertFalse(visibilityChecker.isActivityVisible(ActvOrderCurrent.class));
        assertFalse(visibilityChecker.isAppVisible());
        // assertEquals(0, visibilityChecker.getActivityReferences());
    }

    @Test
    public void allOrdersActivityVisibilityTest() throws UiObjectNotFoundException {
        // Field activityReferences = Main.class.getDeclaredField("activityReferences");
        // activityReferences.setAccessible(true);

        //========================= GO TO ALL ORDERS ACTIVITY ==================================
        goToActivity("smartloc.truckphone:id/button_all_orders", "smartloc.truckphone:id/but_quick_messages");

        assertFalse(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isActivityVisible(ActvOrdersAll.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //================ RETURN TO MAIN ACTIVITY =============================================
        returnToMainActivity();

        assertFalse(visibilityChecker.isActivityVisible(ActvOrdersAll.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //===================== RETURN TO ALL ORDERS ACTIVITY ==================================
        goToActivity("smartloc.truckphone:id/button_all_orders", "smartloc.truckphone:id/but_quick_messages");

        pressHomeButton();

        assertFalse(visibilityChecker.isActivityVisible(ActvOrdersAll.class));
        assertFalse(visibilityChecker.isAppVisible());
        // assertEquals(0, visibilityChecker.getActivityReferences());
    }

    @Test
    public void messagesActivityVisibilityTest() throws UiObjectNotFoundException {
        // Field activityReferences = Main.class.getDeclaredField("activityReferences");
        // activityReferences.setAccessible(true);

        goToActivity("smartloc.truckphone:id/button_messages_main", "smartloc.truckphone:id/text_msgs_but_photo_new");

        assertFalse(visibilityChecker.isActivityVisible(ActvMain.class));
        assertTrue(visibilityChecker.isActivityVisible(ActvMessages.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //================= RETURN TO MAIN ACTIVITY ============================================
        returnToMainActivity();
        assertFalse(visibilityChecker.isActivityVisible(ActvMessages.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //================== RETURN TO MESSAGES ACTIVITY =======================================
        goToActivity("smartloc.truckphone:id/button_messages_main", "smartloc.truckphone:id/text_msgs_but_photo_new");

        pressHomeButton();

        assertFalse(visibilityChecker.isActivityVisible(ActvMessages.class));
        assertFalse(visibilityChecker.isAppVisible());
        // assertEquals(0, visibilityChecker.getActivityReferences());
    }

    @Test
    public void quickMessagesVisibilityTest() throws UiObjectNotFoundException {
        // Field activityReferences = Main.class.getDeclaredField("activityReferences");
        // activityReferences.setAccessible(true);

        //============== GO TO QUICK MESSAGES ACTIVITY =========================================
        goToActivity("smartloc.truckphone:id/button_quick_messages_main", "smartloc.truckphone:id/quick_msgs_but_loading_arrived");

        assertTrue(visibilityChecker.isActivityVisible(ActvMessagesQuick.class));
        assertTrue(visibilityChecker.isAppVisible());
        // assertEquals(1, visibilityChecker.getActivityReferences());

        //=================== RETURN TO MAIN ACTIVITY ==========================================
        returnToMainActivity();

        assertFalse(visibilityChecker.isActivityVisible(ActvMessagesQuick.class));
        assertTrue(visibilityChecker.isAppVisible());

        //================= RETURN TO QUICK MESSAGES ACTIVITY ==================================
        goToActivity("smartloc.truckphone:id/button_quick_messages_main", "smartloc.truckphone:id/quick_msgs_but_loading_arrived");

        pressHomeButton();

        assertFalse(visibilityChecker.isActivityVisible(ActvMessagesQuick.class));
        assertFalse(visibilityChecker.isAppVisible());
        // assertEquals(0, visibilityChecker.getActivityReferences());
    }

    // =============================================================================================
    private void goToActivity(String startBtnResource, String targetObjectResource) throws UiObjectNotFoundException {
        UiObject button = device.findObject(new UiSelector().resourceId(startBtnResource));
        button.click();
        device.wait(Until.hasObject(By.res(targetObjectResource)), waitTime());
    }

    private void pressHomeButton() {
        device.pressHome();
        String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), waitTime());
    }

    private void returnToMainActivity() {
        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), waitTime());
    }
}
