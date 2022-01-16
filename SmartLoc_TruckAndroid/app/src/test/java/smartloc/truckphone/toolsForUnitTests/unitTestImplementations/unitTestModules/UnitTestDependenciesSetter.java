package smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestModules;

import org.jetbrains.annotations.Nullable;

import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestLocTracker;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoop;
import smartloc.truckphone.toolsForUnitTests.unitTestImplementations.unitTestOverrideClasses.UnitTestMainLoopEngine;

public class UnitTestDependenciesSetter {

    /**
     * Must be done BEFORE getting tasks references for the test - because here <tt>LoopTasks</tt>
     * are replaced with new ones, while old ones will point to objects later used as <tt>spies'</tt>
     * blueprints, those objects will NOT be called in tests (<tt>spies</tt> will be).
     * <br><br>
     * Methods <tt>reCreateSpyDependencies(...)</tt> in test implementations must check all
     * arguments are not <tt>null</tt>. This way here we can pass <tt>nulls</tt> freely here, and
     * the null-checks will tell us what is missing to create working objects for the test.
     */
    public void reCreateAllDependencies(
            @Nullable UnitTestLocTracker locTracker,
            @Nullable LocReceiver locReceiver,

            @Nullable UnitTestMainLoop mainLoop,
            @Nullable UnitTestMainLoopEngine mainLoopEngine,
            @Nullable LocActivator locActivator,
            @Nullable Info info,
            @Nullable Reminders reminders,
            @Nullable GoogleGpsOnDialog googleGpsOnDialog) {

        if (locTracker != null) {
            assert mainLoop != null;
            locTracker.reCreateSpyDependencies(locReceiver);
            locTracker.setMainLoop(mainLoop);
        }

        if (mainLoop != null)
            mainLoop.reCreateSpyDependencies(mainLoopEngine, locTracker, locActivator, info, reminders);

        if (googleGpsOnDialog != null)
            googleGpsOnDialog.setInfo(info);
    }
}
