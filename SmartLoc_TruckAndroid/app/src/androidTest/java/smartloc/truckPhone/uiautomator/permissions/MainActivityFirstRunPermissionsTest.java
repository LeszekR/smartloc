package smartloc.truckPhone.uiautomator.permissions;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.RemoteException;
import android.support.test.InstrumentationRegistry;
import android.support.test.filters.SdkSuppress;
import android.support.test.runner.AndroidJUnit4;
import android.support.test.uiautomator.By;
import android.support.test.uiautomator.UiDevice;
import android.support.test.uiautomator.UiObject;
import android.support.test.uiautomator.UiObject2;
import android.support.test.uiautomator.UiObjectNotFoundException;
import android.support.test.uiautomator.UiSelector;
import android.support.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.LinkedList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;

import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.TestUtil;

@RunWith(AndroidJUnit4.class)
@SdkSuppress(minSdkVersion = 15)
public class MainActivityFirstRunPermissionsTest {

    private static final String PACKAGE_NAME = "smartloc.truckPhone";
    private static final String PREFERENCES_NAME = "smartloc.truckPhone";
    private static final String APP_NAME = "SmartLoc";
    private static final int LAUNCH_TIMEOUT = 5000;

    private UiDevice device;

    @Before
    public void startMainActivityFromHomeScreen() {
        SharedPreferences preferences = InstrumentationRegistry.getInstrumentation().getTargetContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);

        preferences.edit().putBoolean("firstRun", true).apply();
        preferences.edit().putBoolean("rodoAgreement", false).apply();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

        // Start application from Home screen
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
        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), LAUNCH_TIMEOUT);

    }

    @Test
    public void grantPermissionsWithSettingsActivity() {

        Context context = InstrumentationRegistry.getTargetContext();

        List<UiObject2> objectList;

        UiObject positiveButton;
        UiObject negativeButton;
        UiObject checkBox;

        // Simulate random situation (for example phone call, so application is not visible for the user)
        device.pressHome();

        try {
            // Start application from Recent Apps and check if there is only one instance of RodoDialog
            device.pressRecentApps();
            device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), LAUNCH_TIMEOUT);

            //findAppInRecentApps().click();
            TestUtil.findAppInRecentApps(device, APP_NAME).click();

            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), LAUNCH_TIMEOUT);

            // Check if there is only one instance of RodoActivity class
            objectList = device.findObjects(By.text(context.getString(R.string.rodo_text_view_text)));
            assertThat(objectList, hasSize(1));

            // Clear objectList
            objectList.clear();

            // Find and click RODO check box
            checkBox = device.findObject(new UiSelector()
                    .text(context.getString(R.string.rodo_check_box_text))
                    .className("android.widget.CheckBox"));

            checkBox.click();

            // Find and click Next button
            positiveButton = device.findObject(new UiSelector()
                    .text(context.getString(R.string.rodo_ok_button_text))
                    .className("android.widget.Button"));

            positiveButton.click();

            device.wait(Until.hasObject(By.res("com.android.packageinstaller:id/permission_message")),
                    LAUNCH_TIMEOUT);

            // Five dialogs about permissions should be displayed (one after another)
            // 0. Location -> deny
            // 1. Phone calls -> grant
            // 2. SMS -> deny
            // 3. Pictures and Camera -> deny
            // 4. File access -> deny
            // Because I want to simulate situations when activity goes to the background, I don't use for loop

            for (int i = 0; i < 5; i++) {
                //negativeButton = findButtonByResourceId("com.android.packageinstaller:id/permission_deny_button");
                //positiveButton = findButtonByResourceId("com.android.packageinstaller:id/permission_allow_button");
                negativeButton = TestUtil.findButtonByResourceId(device, "com.android.packageinstaller:id/permission_deny_button");
                positiveButton = TestUtil.findButtonByResourceId(device, "com.android.packageinstaller:id/permission_deny_button");

                // Location denied
                if (i == 0 || i == 2 || i == 3 || i == 4) {
                    negativeButton.click();
                    continue;
                }

                // Phone calls allowed
                if (i == 1) {
                    positiveButton.click();

                    // Simulate phone call twice
                    for (int j = 0; j < 2; j++) {
                        device.pressHome();
                        device.pressRecentApps();
                        device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), LAUNCH_TIMEOUT);
                        //findAppInRecentApps().click();
                        TestUtil.findAppInRecentApps(device, APP_NAME).click();
                        device.wait(Until.hasObject(By.res("com.android.packageinstaller:id/permission_message")),
                                LAUNCH_TIMEOUT);

                        // Check if there is no rationale dialog instance
                        objectList = device.findObjects(By.res("smartloc.truckPhone:id/dialog_positive_button"));
                        assertThat(objectList, hasSize(0));
                        objectList.clear();
                    }
                    continue;
                }
            }

            // Wait for rationale dialog and click Grant button
            device.wait(Until.hasObject(By.text(context.getString(R.string.permissions_explanation_dialog_title))),
                    LAUNCH_TIMEOUT);

            // Find and click rationale message positive button
            positiveButton = device.findObject(new UiSelector()
                    .text(context.getString(R.string.permissions_explanation_dialog_positive_button_text))
                    .className("android.widget.Button"));
            positiveButton.click();

            // Wait for system permission dialog (with Don't ask again option)
            device.wait(Until.hasObject(By.res("com.android.packageinstaller:id/permission_message")),
                    LAUNCH_TIMEOUT);

            // Four dialogs about permissions should be displayed with Don't ask again option (one after another)
            // 0. Location -> deny
            // 1. SMS -> don't ask again
            // 2. Pictures and Camera -> allow
            // 3. File access -> don't ask again

            for (int i = 0; i < 4; i++) {
                //negativeButton = findButtonByResourceId("com.android.packageinstaller:id/permission_deny_button");
                negativeButton = TestUtil.findButtonByResourceId(device, "com.android.packageinstaller:id/permission_deny_button");

                //positiveButton = findButtonByResourceId("com.android.packageinstaller:id/permission_allow_button");
                positiveButton = TestUtil.findButtonByResourceId(device, "com.android.packageinstaller:id/permission_allow_button");

                checkBox = device.findObject(new UiSelector()
                        .resourceId("com.android.packageinstaller:id/do_not_ask_checkbox")
                        .className("android.widget.CheckBox"));

                // Location denied
                if (i == 0) {
                    negativeButton.click();
                    continue;
                }

                // SMS and file access -> don't ask again
                if (i == 1 || i == 3) {
                    checkBox.click();
                    negativeButton.click();
                    continue;
                }

                // Pictures and camera -> allow (simulate phone call twice)
                for (int j = 0; j < 2; j++) {
                    device.pressHome();
                    device.pressRecentApps();
                    device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), LAUNCH_TIMEOUT);
                    //findAppInRecentApps().click();
                    TestUtil.findAppInRecentApps(device, APP_NAME).click();
                    device.wait(Until.hasObject(By.res("com.android.packageinstaller:id/permission_message")),
                            LAUNCH_TIMEOUT);

                    // Check if there is no rationale dialog or settings dialog
                    objectList = device.findObjects(By.res("smartloc.truckPhone:id/dialog_positive_button"));
                    assertThat(objectList, hasSize(0));
                    objectList = device.findObjects(By.res("smartloc.truckPhone:id/dialog_text_view"));
                    assertThat(objectList, hasSize(0));
                }
                positiveButton.click();
            }

            // Wait for dialog with Settings message
            device.wait(Until.hasObject(By.text(context.getString(R.string.disabled_permission_dialog_message))),
                    LAUNCH_TIMEOUT);

            // Click Settings button
            positiveButton = device.findObject(new UiSelector()
                    .text(context.getString(R.string.disabled_permission_positive_button_text))
                    .className("android.widget.Button"));

            positiveButton.click();

            // Wait for Settings activity
            device.wait(Until.hasObject(By.pkg("com.android.settings")), LAUNCH_TIMEOUT);

            // Find and click Permissions Linear Layout (SUCCESS FOR THE VERY FIRST TIME YAYAYAYYAYAAY!!!!!!!!!!!!!!!!!!!!!!!!!)
            //openPermissions().click();
            TestUtil.openPermissions(device).click();

            // Now we have three non granted permissions at indexes 1, 2, 3 and we check indexes 1 and 3
            device.wait(Until.hasObject(By.text("SmartLoc")), LAUNCH_TIMEOUT);

            // Get all elements with resource-id: com.android.packageinstaller:id/switchWidget
            objectList = device.findObjects(By.res("com.android.packageinstaller:id/switchWidget"));

            // Check if list contains exactly 5 elements
            assertThat(objectList, hasSize(5));

            // Enable permissions at indexes 1 and 3
            objectList.get(1).click();
            objectList.get(3).click();

            // Clear object list
            objectList.clear();

            // Return to the application
            //returnToApplication();
            TestUtil.returnToApplication(device, APP_NAME, LAUNCH_TIMEOUT);

            device.wait(Until.hasObject(By.res("android:id/alertTitle")), LAUNCH_TIMEOUT);

            // Check if there is only one instance of android:id/alertTitle
            objectList = device.findObjects(By.res("android:id/alertTitle"));
            assertThat(objectList, hasSize(1));

            // Find settings button and click
            positiveButton = device.findObject(new UiSelector()
                    .text(context.getString(R.string.disabled_permission_positive_button_text))
                    .className("android.widget.Button"));

            positiveButton.click();

            // Open permissions and wait
            //openPermissions().click();
            TestUtil.openPermissions(device).click();
            device.wait(Until.hasObject(By.text("SmartLoc")), LAUNCH_TIMEOUT);

            // Get all switch widgets and enable the last unchecked (at index 2) and return to the activity
            objectList = device.findObjects(By.res("com.android.packageinstaller:id/switchWidget"));
            objectList.get(2).click();

            objectList.clear();

            // Return to the activity
            //returnToApplication();
            TestUtil.returnToApplication(device, APP_NAME, LAUNCH_TIMEOUT);

            device.wait(Until.hasObject(By.res("smartloc.truckPhone:id/main_content")), LAUNCH_TIMEOUT);

            // Check if there is on rationale dialog or settings dialog
            objectList = device.findObjects(By.res("smartloc.truckPhone:id/dialog_positive_button"));
            assertThat(objectList, hasSize(0));
            objectList = device.findObjects(By.res("smartloc.truckPhone.dialog_text_view"));
            assertThat(objectList, hasSize(0));

        }
        catch (RemoteException ex) {
            System.out.print(ex.getStackTrace());
        }
        catch (UiObjectNotFoundException ex) {
            System.out.print(ex.getStackTrace());
        }
    }


    /*private UiObject2 findAppInRecentApps() throws UiObjectNotFoundException {

        // Get all instances of android.widget.FrameLayout
        List<UiObject2> frameLayouts = device.findObjects(By.clazz("android.widget.FrameLayout"));

        // Select only elements that are clickable
        List<UiObject2> clickableLayouts = new LinkedList<>();

        for (UiObject2 object : frameLayouts) {
            if (object.isClickable())
                clickableLayouts.add(object);
        }

        UiObject2 app = null;

        // Iterate over above collection to find element with TextView containing text SmartLoc
        for (UiObject2 object : clickableLayouts) {
            if (object.findObject(By.text(APP_NAME)) != null) {
                app = object;
                break;
            }
        }

        if (app == null)
            throw new UiObjectNotFoundException("SmartLoc application not found");

        return app;
    }

    private UiObject openPermissions() throws UiObjectNotFoundException {

        UiObject perm = device.findObject(new UiSelector()
                .resourceId("android:id/list")).getChild(new UiSelector().index(3));

        if (perm == null)
            throw new UiObjectNotFoundException("Application cannot be found in Recent Apps");

        return perm;
    }

    private void returnToApplication() throws UiObjectNotFoundException, RemoteException {

        device.pressRecentApps();
        device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), LAUNCH_TIMEOUT);
        findAppInRecentApps().click();
    }

    private UiObject findButtonByResourceId(String resourceId) throws UiObjectNotFoundException {
        UiObject button = device.findObject(new UiSelector()
                .resourceId(resourceId)
                .className("android.widget.Button"));

        if (button == null)
            throw new UiObjectNotFoundException("Cannot find button with given resource id");

        return button;
    }*/
}
