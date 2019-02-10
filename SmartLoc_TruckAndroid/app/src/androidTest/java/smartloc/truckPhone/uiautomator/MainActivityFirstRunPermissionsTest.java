package smartloc.truckPhone.uiautomator;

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

        // Simulate random situation (for example phone call, so application is not visible for the user)
        device.pressHome();

        try {
            // Start application from Recent Apps and check if there is only one instance of RodoDialog
            device.pressRecentApps();
            device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), LAUNCH_TIMEOUT);

            findAppInRecentApps().click();

            device.wait(Until.hasObject(By.res(PACKAGE_NAME)), LAUNCH_TIMEOUT);

            // Check if there is only one instance of RodoActivity class
            List<UiObject2> rodoActivityList = device.findObjects(By.text(context.getString(R.string.rodo_text_view_text)));
            assertThat(rodoActivityList, hasSize(1));

            // Select RODO check box
            UiObject rodoCheckBox = device.findObject(new UiSelector()
                    .text(context.getString(R.string.rodo_check_box_text))
                    .className("android.widget.CheckBox"));

            // Click RODO check box
            rodoCheckBox.click();

            // Find and click Next button
            //UiObject rodoNextButton = findButtonByResourceId(context.getString(R.string.rodo_ok_button_text));
            UiObject rodoNextButton = device.findObject(new UiSelector()
                    .text(context.getString(R.string.rodo_ok_button_text))
                    .className("android.widget.Button"));

            rodoNextButton.click();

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
                UiObject denyButton = findButtonByResourceId("com.android.packageinstaller:id/permission_deny_button");
                UiObject allowButton = findButtonByResourceId("com.android.packageinstaller:id/permission_allow_button");

                // Location denied
                if (i == 0 || i == 2 || i == 3 || i == 4) {
                    denyButton.click();
                    continue;
                }

                // Phone calls allowed
                if (i == 1) {
                    allowButton.click();

                    // Simulate phone call twice
                    for (int j = 0; j < 2; j++) {
                        device.pressHome();
                        device.pressRecentApps();
                        device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), LAUNCH_TIMEOUT);
                        findAppInRecentApps().click();
                        device.wait(Until.hasObject(By.res("com.android.packageinstaller:id/permission_message")),
                                LAUNCH_TIMEOUT);
                    }
                    continue;
                }
            }

            // Wait for rationale dialog
            device.wait(Until.hasObject(By.text(context.getString(R.string.permissions_explanation_dialog_title))),
                    LAUNCH_TIMEOUT);

            
        }
        catch (RemoteException ex) {
            System.out.print(ex.getStackTrace());
        }
        catch (UiObjectNotFoundException ex) {
            System.out.print(ex.getStackTrace());
        }
    }


    private UiObject2 findAppInRecentApps() throws UiObjectNotFoundException {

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

    private UiObject findButtonByResourceId(String resourceId) throws UiObjectNotFoundException {
        UiObject button = device.findObject(new UiSelector()
                .resourceId(resourceId)
                .className("android.widget.Button"));

        if (button == null)
            throw new UiObjectNotFoundException("Cannot find button with given resource id");

        return button;
    }
}
