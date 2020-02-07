package smartloc.truckPhone.uiautomator.visibility;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.test.InstrumentationRegistry;
import android.support.test.rule.GrantPermissionRule;
import android.support.test.runner.AndroidJUnit4;
import android.support.test.uiautomator.By;
import android.support.test.uiautomator.UiDevice;
import android.support.test.uiautomator.UiObject;
import android.support.test.uiautomator.UiObjectNotFoundException;
import android.support.test.uiautomator.UiSelector;
import android.support.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.lang.reflect.Field;

import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.utils.TestUtil;
import smartloc.truckPhone.utils.VisibilityChecker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class VisibilityTest {

    private static final String PACKAGE_NAME = "smartloc.truckPhone";
    private static final String PREFERENCES_NAME = "smartloc.truckPhone";
    private static final String APP_NAME = "SmartLoc";
    private static final int LAUNCH_TIMEOUT = 5000;

    private UiDevice device;

    @Rule
    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

    @Before
    public void startMainActivityFromHomeScreen() {
        SharedPreferences preferences = InstrumentationRegistry.getInstrumentation().getTargetContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);

        preferences.edit().putBoolean("firstRun", false).apply();
        preferences.edit().putBoolean("rodoAgreement", true).apply();
        preferences.edit().putString("phoneNumber", "536969171").apply();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.pressHome();

        // Wait for the launcher
        final String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

        // Launch the application
        Context context = InstrumentationRegistry.getInstrumentation().getContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        // Wait for activity to appear
        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), TestUtil.waitTime(LAUNCH_TIMEOUT));
    }

    @Test
    public void mainActivityVisibilityTest() {
        try {

            // Get private property activityReferences via Reflection
            Field activityReferences = Main.class.getDeclaredField("activityReferences");
            activityReferences.setAccessible(true);

            // Check if MainActivity has been started
            UiObject currentOrderButton = device.findObject(new UiSelector().resourceId("smartloc.truckPhone:id/button_current_order"));
            assertNotNull(currentOrderButton); // check if MainActivity is launched properly

            // check if application is visible
            assertTrue(VisibilityChecker.isAppVisible());

            //================== CHECK IF MAIN ACTIVITY IS VISIBLE =================================
            assertTrue(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));
            //======================================================================================

            //====== GO TO CURRENT ORDER ACTIVITY AND CHECK IF MAIN ACTIVITY IS NOT VISIBLE ========
            goToActivity("smartloc.truckPhone:id/button_current_order", "smartloc.truckPhone:id/curr_order_title");

            assertFalse(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //=========================== RETURN TO MAIN ACTIVITY ==================================
            returnToMainActivity();

            assertTrue(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //========================== GO TO ALL ORDERS ACTIVITY =================================
            goToActivity("smartloc.truckPhone:id/button_all_orders", "smartloc.truckPhone:id/but_quick_messages");

            assertFalse(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //============================ RETURN TO MAIN ACTIVITY =================================
            returnToMainActivity();

            assertTrue(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //========================= GO TO MESSAGES ACTIVITY ===================================
            goToActivity("smartloc.truckPhone:id/button_messages_main", "smartloc.truckPhone:id/text_msgs_but_photo_new");

            assertFalse(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //=========================== RETURN TO MAIN ACTIVITY ==================================
            returnToMainActivity();

            assertTrue(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //====================== GO TO QUICK MESSAGES ACTIVITY =================================
            goToActivity("smartloc.truckPhone:id/button_quick_messages_main", "smartloc.truckPhone:id/quick_msgs_but_loading_arrived");

            assertFalse(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //======================== RETURN TO MAIN ACTIVITY =====================================
            returnToMainActivity();

            assertTrue(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //=========== SET MAIN ACTIVITY IN BACKGROUND BY PRESSING HOME BUTTON ==================
            pressHomeButton();

            assertFalse(VisibilityChecker.isMainActivityVisible());
            assertFalse(VisibilityChecker.isAppVisible());
            assertEquals(0, (int) activityReferences.get(Main.getInstance()));
        }
        catch (IllegalAccessException ex) {
            System.out.println(ex.getMessage());
        }
        catch (NoSuchFieldException ex) {
            System.out.println(ex.getMessage());
        }
        catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void currentOrderActivityVisibilityTest() {
        try {
            Field activityReferences = Main.class.getDeclaredField("activityReferences");
            activityReferences.setAccessible(true);

            //============================= GO TO CURRENT ORDER ACTIVITY ===========================
            goToActivity("smartloc.truckPhone:id/button_current_order", "smartloc.truckPhone:id/curr_order_title");

            assertTrue(VisibilityChecker.isCurrentOrderActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertFalse(VisibilityChecker.isMainActivityVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //======================== RETURN TO MAIN ACTIVITY =====================================
            returnToMainActivity();

            assertFalse(VisibilityChecker.isCurrentOrderActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //========RETURN TO CURRENT ORDER ACTIVITY AND PRESS HOME BUTTON =======================
            goToActivity("smartloc.truckPhone:id/button_current_order", "smartloc.truckPhone:id/curr_order_title");

            pressHomeButton();

            assertFalse(VisibilityChecker.isCurrentOrderActivityVisible());
            assertFalse(VisibilityChecker.isAppVisible());
            assertEquals(0, (int) activityReferences.get(Main.getInstance()));

        } catch (NoSuchFieldException ex) {
            System.out.println(ex.getMessage());
        } catch (IllegalAccessException ex) {
            System.out.println(ex.getMessage());
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void allOrdersActivityVisibilityTest() {
        try {
            Field activityReferences = Main.class.getDeclaredField("activityReferences");
            activityReferences.setAccessible(true);

            //========================= GO TO ALL ORDERS ACTIVITY ==================================
            goToActivity("smartloc.truckPhone:id/button_all_orders", "smartloc.truckPhone:id/but_quick_messages");

            assertFalse(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isAllOrdersActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //================ RETURN TO MAIN ACTIVITY =============================================
            returnToMainActivity();

            assertFalse(VisibilityChecker.isAllOrdersActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //===================== RETURN TO ALL ORDERS ACTIVITY ==================================
            goToActivity("smartloc.truckPhone:id/button_all_orders", "smartloc.truckPhone:id/but_quick_messages");

            pressHomeButton();

            assertFalse(VisibilityChecker.isAllOrdersActivityVisible());
            assertFalse(VisibilityChecker.isAppVisible());
            assertEquals(0, (int) activityReferences.get(Main.getInstance()));

        } catch (NoSuchFieldException ex) {
            System.out.println(ex.getMessage());
        } catch (IllegalAccessException ex) {
            System.out.println(ex.getMessage());
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void messagesActivityVisibilityTest() {
        try {
            Field activityReferences = Main.class.getDeclaredField("activityReferences");
            activityReferences.setAccessible(true);

            goToActivity("smartloc.truckPhone:id/button_messages_main", "smartloc.truckPhone:id/text_msgs_but_photo_new");

            assertFalse(VisibilityChecker.isMainActivityVisible());
            assertTrue(VisibilityChecker.isMessagesActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //================= RETURN TO MAIN ACTIVITY ============================================
            returnToMainActivity();
            assertFalse(VisibilityChecker.isMessagesActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //================== RETURN TO MESSAGES ACTIVITY =======================================
            goToActivity("smartloc.truckPhone:id/button_messages_main", "smartloc.truckPhone:id/text_msgs_but_photo_new");

            pressHomeButton();

            assertFalse(VisibilityChecker.isMessagesActivityVisible());
            assertFalse(VisibilityChecker.isAppVisible());
            assertEquals(0, (int) activityReferences.get(Main.getInstance()));

        } catch (NoSuchFieldException ex) {
            System.out.println(ex.getMessage());
        } catch (IllegalAccessException ex) {
            System.out.println(ex.getMessage());
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Test
    public void quickMessagesVisibilityTest() {
        try {
            Field activityReferences = Main.class.getDeclaredField("activityReferences");
            activityReferences.setAccessible(true);

            //============== GO TO QUICK MESSAGES ACTIVITY =========================================
            goToActivity("smartloc.truckPhone:id/button_quick_messages_main", "smartloc.truckPhone:id/quick_msgs_but_loading_arrived");

            assertTrue(VisibilityChecker.isQuickMessagesActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());
            assertEquals(1, (int) activityReferences.get(Main.getInstance()));

            //=================== RETURN TO MAIN ACTIVITY ==========================================
            returnToMainActivity();

            assertFalse(VisibilityChecker.isQuickMessagesActivityVisible());
            assertTrue(VisibilityChecker.isAppVisible());

            //================= RETURN TO QUICK MESSAGES ACTIVITY ==================================
            goToActivity("smartloc.truckPhone:id/button_quick_messages_main", "smartloc.truckPhone:id/quick_msgs_but_loading_arrived");

            pressHomeButton();

            assertFalse(VisibilityChecker.isQuickMessagesActivityVisible());
            assertFalse(VisibilityChecker.isAppVisible());
            assertEquals(0, (int) activityReferences.get(Main.getInstance()));

        } catch (NoSuchFieldException ex) {
            System.out.println(ex.getMessage());
        } catch (IllegalAccessException ex) {
            System.out.println(ex.getMessage());
        } catch (UiObjectNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void goToActivity(String startBtnResource, String targetObjectResource) throws UiObjectNotFoundException {
        UiObject button = device.findObject(new UiSelector().resourceId(startBtnResource));
        button.click();
        device.wait(Until.hasObject(By.res(targetObjectResource)), LAUNCH_TIMEOUT);
    }

    private void pressHomeButton() {
        device.pressHome();
        String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    private void returnToMainActivity() {
        device.pressBack();
        device.wait(Until.hasObject(By.res("smartloc.truckPhone:id/button_current_order")), LAUNCH_TIMEOUT);
    }
}
