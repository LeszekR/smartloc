//package smartloc.truckphone.uiautomator.visibility;
//
//import android.Manifest;
//import android.content.Context;
//import android.content.Intent;
//import android.content.SharedPreferences;
//
//import org.junit.Before;
//import org.junit.Rule;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import androidx.test.ext.junit.runners.AndroidJUnit4;
//import androidx.test.filters.SdkSuppress;
//import androidx.test.rule.GrantPermissionRule;
//import androidx.test.uiautomator.By;
//import androidx.test.uiautomator.UiDevice;
//import androidx.test.uiautomator.UiObject;
//import androidx.test.uiautomator.UiObjectNotFoundException;
//import androidx.test.uiautomator.UiSelector;
//import androidx.test.uiautomator.Until;
//import smartloc.truckphone.main.controller.main.Main;
//import smartloc.truckphone.utils.InstrTestUtils;
//import smartloc.truckphone.main.controller.main.VisibilityChecker;
//
//import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
//import static org.junit.Assert.assertEquals;
//import static org.junit.Assert.assertFalse;
//import static org.junit.Assert.assertNotNull;
//import static org.junit.Assert.assertTrue;
//
//@RunWith(AndroidJUnit4.class)
//@SdkSuppress(minSdkVersion = 18)
//public class VisibilityTest {

// TODO TEST: fix, restore or remove OLD TEST
//
//    private static final String PACKAGE_NAME = "smartloc.truckphone";
//    private static final String PREFERENCES_NAME = "smartloc.truckphone";
//    private static final String APP_NAME = "SmartLoc";
//    private static final int LAUNCH_TIMEOUT = 5000;
//
//    private UiDevice device;
//    private VisibilityChecker visibilityChecker;
//
//    Context context = getInstrumentation().getContext();
//
//    @Rule
//    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
//            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
//            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
//            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
//            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);
//
//    @Before
//    public void setUp() {
//        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
//
//        preferences.edit().putBoolean("firstRun", false).apply();
//        preferences.edit().putBoolean("rodoAgreement", true).apply();
//        preferences.edit().putString("phoneNumber", "536969171").apply();
//
//        // Initialize UiDevice instance
//        device = UiDevice.getInstance(getInstrumentation());
//        device.pressHome();
//
//        // Wait for the launcher
//        final String launcherPackage = device.getLauncherPackageName();
//        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
//
//        // Launch the application
//        Context context = getInstrumentation().getContext();
//        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME)
//                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
//        context.startActivity(intent);
//
//        // Wait for activity to appear
//        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), InstrTestUtils.waitTime(LAUNCH_TIMEOUT));
//
//        visibilityChecker = ((Main)getInstrumentation().getTargetContext()).appGraph.visibilityChecker();
//    }
//
//    @Test
//    public void mainActivityVisibilityTest() throws UiObjectNotFoundException {
////        try {
//
//            // Get private property activityReferences via Reflection
//            // Field activityReferences = Main.class.getDeclaredField("activityReferences");
//            // activityReferences.setAccessible(true);
//
//            // Check if MainActivity has been started
//            UiObject currentOrderButton = device.findObject(new UiSelector().resourceId("smartloc.truckphone:id/button_current_order"));
//            assertNotNull(currentOrderButton); // check if MainActivity is launched properly
//
//            // check if application is visible
//            assertTrue(visibilityChecker.isAppVisible());
//
//            //================== CHECK IF MAIN ACTIVITY IS VISIBLE =================================
//            assertTrue(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//            //======================================================================================
//
//            //====== GO TO CURRENT ORDER ACTIVITY AND CHECK IF MAIN ACTIVITY IS NOT VISIBLE ========
//            goToActivity("smartloc.truckphone:id/button_current_order", "smartloc.truckphone:id/curr_order_title");
//
//            assertFalse(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //=========================== RETURN TO MAIN ACTIVITY ==================================
//            returnToMainActivity();
//
//            assertTrue(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //========================== GO TO ALL ORDERS ACTIVITY =================================
//            goToActivity("smartloc.truckphone:id/button_all_orders", "smartloc.truckphone:id/but_quick_messages");
//
//            assertFalse(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //============================ RETURN TO MAIN ACTIVITY =================================
//            returnToMainActivity();
//
//            assertTrue(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //========================= GO TO MESSAGES ACTIVITY ===================================
//            goToActivity("smartloc.truckphone:id/button_messages_main", "smartloc.truckphone:id/text_msgs_but_photo_new");
//
//            assertFalse(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //=========================== RETURN TO MAIN ACTIVITY ==================================
//            returnToMainActivity();
//
//            assertTrue(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //====================== GO TO QUICK MESSAGES ACTIVITY =================================
//            goToActivity("smartloc.truckphone:id/button_quick_messages_main", "smartloc.truckphone:id/quick_msgs_but_loading_arrived");
//
//            assertFalse(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //======================== RETURN TO MAIN ACTIVITY =====================================
//            returnToMainActivity();
//
//            assertTrue(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //=========== SET MAIN ACTIVITY IN BACKGROUND BY PRESSING HOME BUTTON ==================
//            pressHomeButton();
//
//            assertFalse(visibilityChecker.isMainActivityVisible());
//            assertFalse(visibilityChecker.isAppVisible());
//            assertEquals(0, visibilityChecker.getActivityReferences());
////        }
////        catch (IllegalAccessException ex) {
////            System.out.println(ex.getMessage());
////        }
////        catch (NoSuchFieldException ex) {
////            System.out.println(ex.getMessage());
////        }
////        catch (UiObjectNotFoundException ex) {
////            System.out.println(ex.getMessage());
////        }
//    }
//
//    @Test
//    public void currentOrderActivityVisibilityTest() throws UiObjectNotFoundException {
////        try {
//            // Field activityReferences = Main.class.getDeclaredField("activityReferences");
//            // activityReferences.setAccessible(true);
//
//            //============================= GO TO CURRENT ORDER ACTIVITY ===========================
//            goToActivity("smartloc.truckphone:id/button_current_order", "smartloc.truckphone:id/curr_order_title");
//
//            assertTrue(visibilityChecker.isCurrentOrderActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertFalse(visibilityChecker.isMainActivityVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //======================== RETURN TO MAIN ACTIVITY =====================================
//            returnToMainActivity();
//
//            assertFalse(visibilityChecker.isCurrentOrderActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //========RETURN TO CURRENT ORDER ACTIVITY AND PRESS HOME BUTTON =======================
//            goToActivity("smartloc.truckphone:id/button_current_order", "smartloc.truckphone:id/curr_order_title");
//
//            pressHomeButton();
//
//            assertFalse(visibilityChecker.isCurrentOrderActivityVisible());
//            assertFalse(visibilityChecker.isAppVisible());
//            assertEquals(0, visibilityChecker.getActivityReferences());
//
////        } catch (NoSuchFieldException ex) {
////            System.out.println(ex.getMessage());
////        } catch (IllegalAccessException ex) {
////            System.out.println(ex.getMessage());
////        } catch (UiObjectNotFoundException ex) {
////            System.out.println(ex.getMessage());
////        }
//    }
//
//    @Test
//    public void allOrdersActivityVisibilityTest() throws UiObjectNotFoundException {
////        try {
//            // Field activityReferences = Main.class.getDeclaredField("activityReferences");
//            // activityReferences.setAccessible(true);
//
//            //========================= GO TO ALL ORDERS ACTIVITY ==================================
//            goToActivity("smartloc.truckphone:id/button_all_orders", "smartloc.truckphone:id/but_quick_messages");
//
//            assertFalse(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isAllOrdersActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //================ RETURN TO MAIN ACTIVITY =============================================
//            returnToMainActivity();
//
//            assertFalse(visibilityChecker.isAllOrdersActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //===================== RETURN TO ALL ORDERS ACTIVITY ==================================
//            goToActivity("smartloc.truckphone:id/button_all_orders", "smartloc.truckphone:id/but_quick_messages");
//
//            pressHomeButton();
//
//            assertFalse(visibilityChecker.isAllOrdersActivityVisible());
//            assertFalse(visibilityChecker.isAppVisible());
//            assertEquals(0, visibilityChecker.getActivityReferences());
//
////        } catch (NoSuchFieldException ex) {
////            System.out.println(ex.getMessage());
////        } catch (IllegalAccessException ex) {
////            System.out.println(ex.getMessage());
////        } catch (UiObjectNotFoundException ex) {
////            System.out.println(ex.getMessage());
////        }
//    }
//
//    @Test
//    public void messagesActivityVisibilityTest() throws UiObjectNotFoundException {
////        try {
//            // Field activityReferences = Main.class.getDeclaredField("activityReferences");
//            // activityReferences.setAccessible(true);
//
//            goToActivity("smartloc.truckphone:id/button_messages_main", "smartloc.truckphone:id/text_msgs_but_photo_new");
//
//            assertFalse(visibilityChecker.isMainActivityVisible());
//            assertTrue(visibilityChecker.isMessagesActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //================= RETURN TO MAIN ACTIVITY ============================================
//            returnToMainActivity();
//            assertFalse(visibilityChecker.isMessagesActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //================== RETURN TO MESSAGES ACTIVITY =======================================
//            goToActivity("smartloc.truckphone:id/button_messages_main", "smartloc.truckphone:id/text_msgs_but_photo_new");
//
//            pressHomeButton();
//
//            assertFalse(visibilityChecker.isMessagesActivityVisible());
//            assertFalse(visibilityChecker.isAppVisible());
//            assertEquals(0, visibilityChecker.getActivityReferences());
//
////        } catch (NoSuchFieldException ex) {
////            System.out.println(ex.getMessage());
////        } catch (IllegalAccessException ex) {
////            System.out.println(ex.getMessage());
////        } catch (UiObjectNotFoundException ex) {
////            System.out.println(ex.getMessage());
////        }
//    }
//
//    @Test
//    public void quickMessagesVisibilityTest() throws UiObjectNotFoundException {
////        try {
//            // Field activityReferences = Main.class.getDeclaredField("activityReferences");
//            // activityReferences.setAccessible(true);
//
//            //============== GO TO QUICK MESSAGES ACTIVITY =========================================
//            goToActivity("smartloc.truckphone:id/button_quick_messages_main", "smartloc.truckphone:id/quick_msgs_but_loading_arrived");
//
//            assertTrue(visibilityChecker.isQuickMessagesActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//            assertEquals(1, visibilityChecker.getActivityReferences());
//
//            //=================== RETURN TO MAIN ACTIVITY ==========================================
//            returnToMainActivity();
//
//            assertFalse(visibilityChecker.isQuickMessagesActivityVisible());
//            assertTrue(visibilityChecker.isAppVisible());
//
//            //================= RETURN TO QUICK MESSAGES ACTIVITY ==================================
//            goToActivity("smartloc.truckphone:id/button_quick_messages_main", "smartloc.truckphone:id/quick_msgs_but_loading_arrived");
//
//            pressHomeButton();
//
//            assertFalse(visibilityChecker.isQuickMessagesActivityVisible());
//            assertFalse(visibilityChecker.isAppVisible());
//            assertEquals(0, visibilityChecker.getActivityReferences());
//
////        } catch (NoSuchFieldException ex) {
////            System.out.println(ex.getMessage());
////        } catch (IllegalAccessException ex) {
////            System.out.println(ex.getMessage());
////        } catch (UiObjectNotFoundException ex) {
////            System.out.println(ex.getMessage());
////        }
//    }
//
//    private void goToActivity(String startBtnResource, String targetObjectResource) throws UiObjectNotFoundException {
//        UiObject button = device.findObject(new UiSelector().resourceId(startBtnResource));
//        button.click();
//        device.wait(Until.hasObject(By.res(targetObjectResource)), LAUNCH_TIMEOUT);
//    }
//
//    private void pressHomeButton() {
//        device.pressHome();
//        String launcherPackage = device.getLauncherPackageName();
//        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
//    }
//
//    private void returnToMainActivity() {
//        device.pressBack();
//        device.wait(Until.hasObject(By.res("smartloc.truckphone:id/button_current_order")), LAUNCH_TIMEOUT);
//    }
//}
