package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses;

import org.robolectric.TestLifecycleApplication;

import java.lang.reflect.Method;

import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.dagger.DaggerAppGraph;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestModules.UnitTestAppModule;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestModules.UnitTestMainModule;

public class UnitTestMain extends Main implements TestLifecycleApplication {

    // 2 ways of replacing Application
    // - Robolectric custom Main:  http://robolectric.org/custom-test-runner/
    //    - Main must be renamed to TestMain
    //    - TestMain.java must be in the same package as the original Main, only ..src/test/java/... instead of ...srd/main/java/...
    // - Robolectric custom configuration http://robolectric.org/configuring/
    //    - only annotation on test class needed: @org.robolectric.annotation.Config(application = UnitTestMain.class)

    @Override
    protected AppGraph createAppGraph() {
        AppGraph appGraph = DaggerAppGraph.builder()
                .mainModule(new UnitTestMainModule(this))
                .appModule(new UnitTestAppModule())
                .build();

        // This is necessary for our spy UnitTestMain created in UnitTestMainModule to be injected,
        // otherwise its stripped of all dependencies after being transformed into Mockito.spy
        appGraph.inject(appGraph.main());

        return appGraph;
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
