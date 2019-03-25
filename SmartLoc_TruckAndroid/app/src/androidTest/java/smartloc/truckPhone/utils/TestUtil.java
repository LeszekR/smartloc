package smartloc.truckPhone.utils;

import android.os.RemoteException;
import android.support.test.uiautomator.By;
import android.support.test.uiautomator.UiDevice;
import android.support.test.uiautomator.UiObject;
import android.support.test.uiautomator.UiObject2;
import android.support.test.uiautomator.UiObjectNotFoundException;
import android.support.test.uiautomator.UiSelector;
import android.support.test.uiautomator.Until;

import java.util.LinkedList;
import java.util.List;


//==================================================================================================
/**
 * This class contains utility methods that are used by different tests (Espresso and UiAutomator)
 *
 * @author Dominik Kreński
 * @version 1.0
 * @since 2019-02-22
 */
public class TestUtil {

    private TestUtil() {}

    //----------------------------------------------------------------------------------------------
    /**
     * Method for finding application by its name in Recent Apps. Useful when simulating unexpected
     * situation that causes activity go into background.
     * @author Dominik Kreński
     * @since 2019-02-22
     * @param device test device instance
     * @param appName name of the application that should be finded
     * @return element found in Recent Apps
     * @throws UiObjectNotFoundException
     */
    public static UiObject2 findAppInRecentApps(UiDevice device, String appName) throws UiObjectNotFoundException {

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
            if (object.findObject(By.text(appName)) != null) {
                app = object;
                break;
            }
        }

        if (app == null)
            throw new UiObjectNotFoundException("SmartLoc application not found");

        return app;
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Method for opening Permissions activity
     * @author Dominik Kreński
     * @since 2019-02-22
     * @param device test device instance
     * @return App permissions activity
     * @throws UiObjectNotFoundException
     */
    public static UiObject openPermissions(UiDevice device) throws UiObjectNotFoundException {

        UiObject perm = device.findObject(new UiSelector()
                .resourceId("android:id/list")).getChild(new UiSelector().index(3));

        if (perm == null)
            throw new UiObjectNotFoundException("Application cannot be found in Recent Apps");

        return perm;
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Method that allows returning to the application from Recent Apps
     * @author Dominik Kreński
     * @since 2019-02-22
     * @param device test device instance
     * @param appName name of the application
     * @param launchTime time to wait for UI element to appear
     * @throws UiObjectNotFoundException
     * @throws RemoteException
     */
    public static void returnToApplication(UiDevice device, String appName, int launchTime) throws UiObjectNotFoundException, RemoteException {
        device.pressRecentApps();
        device.wait(Until.hasObject(By.res("com.android.systemui:id/recent_item")), launchTime);
        findAppInRecentApps(device, appName).click();
    }

    //----------------------------------------------------------------------------------------------
    public static UiObject findButtonByResourceId(UiDevice device, String resourceId) throws UiObjectNotFoundException {
        UiObject button = device.findObject(new UiSelector()
                .resourceId(resourceId)
                .className("android.widget.Button"));

        if (button == null)
            throw new UiObjectNotFoundException("Cannot find state_list_button_main with given resource id");

        return button;
    }

    //----------------------------------------------------------------------------------------------
    public static int waitTime (int waitTimeUnit) {
        return Util.isEmulator() ? waitTimeUnit * 3 : waitTimeUnit;
    }
}
