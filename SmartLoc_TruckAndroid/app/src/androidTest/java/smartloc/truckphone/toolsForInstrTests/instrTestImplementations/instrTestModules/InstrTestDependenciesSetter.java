package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestModules;

import org.jetbrains.annotations.Nullable;

import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.locReceiver.LocReceiver;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestLocTracker;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoop;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses.InstrTestMainLoopEngine;

public class InstrTestDependenciesSetter {

    /**
     * Must be done BEFORE getting tasks references for the test - because here <tt>LoopTasks</tt>
     * are replaced withSimple new ones, while old ones will point to objects later used as <tt>spies'</tt>
     * blueprints, those objects will NOT be called in tests (<tt>spies</tt> will be).
     * <br><br>
     * Methods <tt>reCreateSpyDependencies(...)</tt> in test implementations must check all
     * arguments are not <tt>null</tt>. This way here we can pass <tt>nulls</tt> freely here, and
     * the null-checks will tell us what is missing to create working objects for the test.
     */
    public void reCreateAllDependencies(
            @Nullable InstrTestLocTracker locTracker,
            @Nullable LocReceiver locReceiver,

            @Nullable InstrTestMainLoop mainLoop,
            @Nullable InstrTestMainLoopEngine mainLoopEngine,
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
