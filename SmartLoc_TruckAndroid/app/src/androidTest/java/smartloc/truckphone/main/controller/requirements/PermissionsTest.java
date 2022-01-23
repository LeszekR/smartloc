package smartloc.truckphone.main.controller.requirements;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import androidx.test.InstrumentationRegistry;
import androidx.test.filters.SdkSuppress;
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.R;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PACKAGE_NAME;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.PREFERENCES_NAME;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.findButtonByResourceId;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.openPermissions;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.returnToApplicationFromRecent;
import static smartloc.truckphone.toolsForInstrTests.instrTestUtils.InstrTestUtils.waitTime;


@RunWith(AndroidJUnit4ClassRunner.class)
@SdkSuppress(minSdkVersion = 18)
public class PermissionsTest {

    // TODO 9: TEST: fix, restore or remove OLD TEST

    private UiDevice device;

    Context context = getInstrumentation().getContext();

    // TODO 9: for testing all scenarions of permissions granted / denied / don't ask again withSimple Espresso
    //  and UiAutomator you may want to use this approach or make sure the one used already is as good as that:
    //  source: https://blog.egorand.me/testing-runtime-permissions-lessons-learned/


    // SET APP STATE
    //==============================================================================================
    @Before
    public void startMainActivityFromHomeScreen() {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);

        preferences.edit().putBoolean("firstRun", true).apply();
        preferences.edit().putBoolean("rodoAgreement", true).apply();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(getInstrumentation());

        // Start application from Home screen
        device.pressHome();

        // Wait for the launcher
        final String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), waitTime());

        // Launch the application
        Context context = getInstrumentation().getContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);

        context.startActivity(intent);

        // Wait for activity to appear
        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), waitTime());
    }


    // TESTS
    //==============================================================================================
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
            // With RODO accepted => permission demands should appear
            // With no "don't ask again" checked => no rationale-window should appear
            // ..........................................................................
            // Five dialogs withSimple permissions should be displayed (one after another)
            // 0. Location -> deny
            // 1. Phone calls -> grant
            // 2. SMS -> deny
            // 3. Pictures and Camera -> deny
            // 4. File access -> deny
            // Because we want to simulate situations when activity goes to the background, we don't use "for" loop

            for (int i = 0; i < 5; i++) {
                negativeButton = findButtonByResourceId(device, "com.android.packageinstaller:id/permission_deny_button");
                positiveButton = findButtonByResourceId(device, "com.android.packageinstaller:id/permission_allow_button");

                // Location denied
                if (i == 0 || i == 2 || i == 3 || i == 4) {
                    negativeButton.click();
                    continue;
                }

                // Phone calls allowed
//                if (i == 1) {
                positiveButton.click();

                // Simulate phone call twice
                for (int j = 0; j < 2; j++) {
                    device.pressHome();
                    returnToApplicationFromRecent(device);
//                    device.pressRecentApps();
//                    device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), waitTime());
//                    findAppInRecentApps(device, APP_NAME).click();
                    device.wait(Until.hasObject(By.res("com.android.packageinstaller:id/permission_message")), waitTime());

                    // Check if there is no rationale dialog_window instance
                    objectList = device.findObjects(By.res("smartloc.truckphone:id/dialog_positive_button"));
                    assertThat(objectList, hasSize(0));
                    objectList.clear();
                }
//                    continue;
//                }
            }


            // With one permission granted => system should ask for the remaining ones
            // With permissions being shown => rationale window should not appear
            // ..........................................................................
            // Wait for rationale dialog_window and click Grant state_list_button_main
            device.wait(Until.hasObject(By.text(context.getString(R.string.permissions_explanation_dialog_title))), waitTime());
            device.findObject(new UiSelector().text(context.getString(R.string.permissions_explanation_dialog_positive_button_text)).className("android.widget.Button")).click();
            device.wait(Until.hasObject(By.res("com.android.packageinstaller:id/permission_message")), waitTime());

            // Four dialogs about permissions should be displayed withSimple Don't ask again option (one after another)
            // 0. Location -> deny
            // 1. SMS -> don't ask again
            // 2. Pictures and Camera -> allow
            // 3. File access -> don't ask again

            for (int i = 0; i < 4; i++) {
                negativeButton = findButtonByResourceId(device, "com.android.packageinstaller:id/permission_deny_button");
                positiveButton = findButtonByResourceId(device, "com.android.packageinstaller:id/permission_allow_button");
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
                    returnToApplicationFromRecent(device);
                    device.wait(Until.hasObject(By.res("com.android.packageinstaller:id/permission_message")), waitTime());

                    // Check if there is no rationale dialog_window or settings dialog_window
                    objectList = device.findObjects(By.res("smartloc.truckphone:id/dialog_positive_button"));
                    assertThat(objectList, hasSize(0));
                    objectList = device.findObjects(By.res("smartloc.truckphone:id/dialog_text_view"));
                    assertThat(objectList, hasSize(0));
                }
                positiveButton.click();
            }


            // With 2 permissions accepted and a "Don't ask again" checked => dialog "quit-go settings" shoud apopear
            // With 5 dangerous permissions required by app => Settings should show 5 switches
            // ..........................................................................
            // Wait for dialog_window withSimple Settings message
            device.wait(Until.hasObject(By.text(context.getString(R.string.disabled_permission_dialog_message))), waitTime());

            // Click Settings state_list_button_main
            device.findObject(new UiSelector().text(context.getString(R.string.disabled_permission_positive_button_text)).className("android.widget.Button")).click();

            // Wait for Settings activity
            device.wait(Until.hasObject(By.pkg("com.android.settings")), waitTime());

            // Find and click Permissions Linear Layout (SUCCESS FOR THE VERY FIRST TIME YAYAYAYYAYAAY!!!!!!!!!!!!!!!!!!!!!!!!!)
            openPermissions(device).click();

            // Now we have three non granted permissions at indexes 1, 2, 3 and we check indexes 1 and 3
            device.wait(Until.hasObject(By.text("SmartLoc")), waitTime());

            // Get all elements withSimple resource-id: com.android.packageinstaller:id/switchWidget
            objectList = device.findObjects(By.res("com.android.packageinstaller:id/switchWidget"));

            // Check if list contains exactly 5 elements
            assertThat(objectList, hasSize(5));


            // With 1 permission still not granted => dialog "quit-open settings" should appear
            // => there should be just one instance of the dialog
            // ..........................................................................
            // Enable permissions at indexes 1 and 3
            objectList.get(1).click();
            objectList.get(3).click();

            // Clear object list
            objectList.clear();

            // Return to the application
            returnToApplicationFromRecent(device);
            device.wait(Until.hasObject(By.res("android:id/alertTitle")), waitTime());

            // Check if there is only one instance of android:id/alertTitle
            objectList = device.findObjects(By.res("android:id/alertTitle"));
            assertThat(objectList, hasSize(1));


            // With all permissions granted => no dialog should appear
            // ..........................................................................
            // Open permissions and wait
            device.findObject(new UiSelector().text(context.getString(R.string.disabled_permission_positive_button_text)).className("android.widget.Button")).click();
            openPermissions(device).click();
            device.wait(Until.hasObject(By.text("SmartLoc")), waitTime());

            // Get all switch widgets and enable the last unchecked (at index 2) and return to the activity
            objectList = device.findObjects(By.res("com.android.packageinstaller:id/switchWidget"));
            objectList.get(2).click();
            objectList.clear();
            returnToApplicationFromRecent(device);
            device.wait(Until.hasObject(By.res("smartloc.truckphone:id/main_content")), waitTime());

            // Check if there is no rationale dialog_window or settings dialog_window
            objectList = device.findObjects(By.res("smartloc.truckphone:id/dialog_positive_button"));
            assertThat(objectList, hasSize(0));
            objectList = device.findObjects(By.res("smartloc.truckphone.dialog_text_view"));
            assertThat(objectList, hasSize(0));

        } catch (UiObjectNotFoundException ex) {
            ex.printStackTrace();
        }
    }
}
