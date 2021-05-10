package smartloc.truckphone.testInstrImplementations;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;

import org.jetbrains.annotations.NotNull;
import org.junit.Before;

import java.io.IOException;
import java.util.Objects;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.filters.SdkSuppress;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.utils.InstrTestUtils;
import smartloc.truckphone.utils.debugTools.MyLog;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static smartloc.truckphone.utils.InstrTestUtils.PACKAGE_NAME;
import static smartloc.truckphone.utils.InstrTestUtils.returnToApplication;
import static smartloc.truckphone.utils.InstrTestUtils.waitTime;


@SdkSuppress(minSdkVersion = 18)
public class TestBaseUiAuto {

    protected final String TAG = getClass().getSimpleName();

    protected UiDevice device;
    protected Context context;
    protected AppGraph appGraph;
    protected MockMain mockMain;
    protected SpyAppState appStateSpy;
    protected SpyProblemFixer problemFixerSpy;

//    @Rule
//    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(
//            Manifest.permission.INTERNET,
//            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
//            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
//            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
//            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

    @Before
    public void setUp() {
        grantPermissions(
                Manifest.permission.INTERNET,
                Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
                Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        context = ApplicationProvider.getApplicationContext();
        appGraph = ((Main) context).appGraph;
        mockMain = (MockMain) appGraph.main();
        appStateSpy = (SpyAppState) appGraph.appState();
        problemFixerSpy = (SpyProblemFixer) appGraph.problemFixer();

        // Initialize UiDevice instance
        device = UiDevice.getInstance(getInstrumentation());
        device.pressHome();
    }

    protected void launchApp() {
        // Wait for the launcher
        final String launcherPackage = device.getLauncherPackageName();
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), InstrTestUtils.LAUNCH_TIMEOUT);

        // Launch the application
        Intent intent = Objects
                .requireNonNull(context.getPackageManager().getLaunchIntentForPackage(InstrTestUtils.PACKAGE_NAME))
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        // Wait for activity to appear
        device.wait(
                Until.hasObject(By.pkg(InstrTestUtils.PACKAGE_NAME).depth(0)),
                InstrTestUtils.waitTime());
    }

    protected UiSelector byText(@NotNull String text) {
        return new UiSelector()./*packageName(InstrTestUtils.PACKAGE_NAME).*/text(text);
    }

    protected UiSelector byTextId(int textId) {
        return byText(stringRes(textId));
    }

    protected String stringRes(int stringInt) {
        return context.getString(stringInt);
    }

    protected void goToBackground_AndBackToTop() throws UiObjectNotFoundException, RemoteException {
        device.pressHome();
        returnToApplication(device);
        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
    }

    protected void goToBackground_Kill_AndBackToTop() throws UiObjectNotFoundException, RemoteException, IOException {
        device.pressHome();
        killApp();
        returnToApplication(device);
        device.wait(Until.hasObject(By.res(PACKAGE_NAME)), waitTime());
        int i = 0;
    }

    protected void permissionGrant(@NotNull String permission) {
        InstrTestUtils.adbExec("pm", "grant", PACKAGE_NAME, permission);
    }

    protected void permissionRevoke(@NotNull String permission) {
        InstrTestUtils.adbExec("pm", "revoke", PACKAGE_NAME, permission);
    }

    private void grantPermissions(@NotNull String... permissions) {
        for (String permission : permissions) {
            permissionGrant(permission);
        }
    }

    private void killApp() throws IOException {
//        permissionRevoke(Manifest.permission.ACCESS_FINE_LOCATION);
//        permissionGrant(Manifest.permission.ACCESS_FINE_LOCATION);

        try {
            int pid = android.os.Process.myPid();
            MyLog.d(TAG, "KILLING SmartLoc");
//            InstrTestUtils.adbExec("kill", String.valueOf(pid));
            InstrTestUtils.adbExec("am", "force-stop", PACKAGE_NAME);
//        Runtime.getRuntime().exec(new String[] {"am", "force-stop", PACKAGE_NAME});
        } catch (Exception e) {
            MyLog.d(TAG, "SmartLoc is DEAD");
        }
    }
}
