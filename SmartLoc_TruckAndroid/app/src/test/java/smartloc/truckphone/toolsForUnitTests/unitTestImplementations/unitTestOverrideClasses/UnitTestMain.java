package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses;

import org.robolectric.TestLifecycleApplication;

import java.lang.reflect.Method;

import smartloc.truckphone.globals.dagger.DaggerAppGraph;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.testTools.MyLog;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestModules.UnitTestAppModule;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestModules.UnitTestMainModule;

public class UnitTestMain extends Main implements TestLifecycleApplication {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    // 2 ways of replacing Application for Robolectric
    // - Robolectric custom Main:  http://robolectric.org/custom-test-runner/
    //    - Main must be renamed to TestMain
    //    - TestMain.java must be in the same package as the original Main, only ..src/test/java/... instead of ...srd/main/java/...
    // - Robolectric custom configuration http://robolectric.org/configuring/
    //    - only annotation on test class needed: @org.robolectric.annotation.Config(application = UnitTestMain.class)

    @Override
    protected void createAppGraph() {
        appGraph = DaggerAppGraph.builder()
                .mainModule(new UnitTestMainModule(this))
                .appModule(new UnitTestAppModule())
                .build();
    }

    @Override
    protected void init() {
        // We do NOT start MainLoop on app-creation in TESTS.
        // If you need MainLoop to run in the test then start it after all mocks have been
        // built and set to do or not do whatever is needed.

        MyLog.v(TAG, "Initializing.");
    }
    @Override
    public void beforeTest(Method method) {

    }

    @Override
    public void prepareTest(Object test) {

    }

    @Override
    public void afterTest(Method method) {

    }
}
