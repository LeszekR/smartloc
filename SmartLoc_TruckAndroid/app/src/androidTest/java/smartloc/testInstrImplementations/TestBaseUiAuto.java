package smartloc.testInstrImplementations;

import android.Manifest;
import android.content.Context;
import android.content.Intent;

import org.jetbrains.annotations.NotNull;
import org.junit.Before;
import org.junit.Rule;

import java.util.Objects;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.filters.SdkSuppress;
import androidx.test.rule.GrantPermissionRule;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import smartloc.globals.dagger.AppGraph;
import smartloc.main.controller.main.Main;
import smartloc.utils.InstrTestUtils;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;


@SdkSuppress(minSdkVersion = 18)
public class TestBaseUiAuto {

    protected final String TAG = getClass().getSimpleName();

    protected UiDevice device;
    protected Context context;
    protected AppGraph appGraph;
    protected MockMain mockMain;
    protected SpyAppState appStateSpy;
    protected SpyProblemFixer problemFixerSpy;

    @Rule
    public GrantPermissionRule runtimePermissionsRule = GrantPermissionRule.grant(Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS, Manifest.permission.SEND_SMS, Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE);

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        appGraph = ((Main) context).appGraph;
        mockMain = (MockMain) appGraph.main();
        appStateSpy = (SpyAppState) appGraph.appState();
        problemFixerSpy = (SpyProblemFixer) appGraph.problemFixer();

//        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
//        preferences.edit().putBoolean("firstRun", false).apply();
//        preferences.edit().putBoolean("rodoAgreement", true).apply();
//        preferences.edit().putString("phoneNumber", "536969171").apply();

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

    protected String stringRes(int stringInt){
        return context.getString(stringInt);
    }

}
