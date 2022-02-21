package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses;

import org.junit.Rule;

import androidx.test.rule.ActivityTestRule;
import smartloc.truckphone.main.view.ActvMain;

public class InstrTestBaseEspresso extends InstrTestBase {

    @Rule
    public ActivityTestRule<ActvMain> activityTestRule = new ActivityTestRule<ActvMain>(ActvMain.class, false, true) {
//        @Override
//        protected void beforeActivityLaunched() {
//            super.beforeActivityLaunched();
//        }
    };
}
