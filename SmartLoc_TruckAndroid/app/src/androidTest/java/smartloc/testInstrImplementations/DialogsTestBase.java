package smartloc.testInstrImplementations;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.runners.MethodSorters;

import androidx.test.rule.ActivityTestRule;
import smartloc.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.main.controller.main.Main;
import smartloc.main.view.ActvMain;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class DialogsTestBase {

    protected final String TAG = getClass().getSimpleName();

    protected MockMain mockMain;
    protected MockAppState mockAppState;
    protected MockProblemFixer mockProblemFixer;
    protected Dialogs dialogs;

    @Rule
    public ActivityTestRule<ActvMain> activityTestRule = new ActivityTestRule<ActvMain>(ActvMain.class, false, true) {

        @Override
        protected void beforeActivityLaunched() {
            super.beforeActivityLaunched();

//            SharedPreferences preferences = getInstrumentation().getTargetContext().getSharedPreferences("smartloc.truckPhone", Context.MODE_PRIVATE);
//            SharedPreferences.Editor editor = preferences.edit();
//
//            editor.putBoolean("firstRun", false);
//            editor.putBoolean("rodoAgreement", true);
//            editor.putString("phoneNumber", null);
//            editor.apply();
        }
    };

    @Before
    public void setUp() {
        mockMain = (MockMain) Main.getMainContext();
        // TODO probably remove appState() and problemFixer() from AppGraph and replace with
        //  getters from legal app class
        mockAppState = (MockAppState) mockMain.appGraph.appState();
        mockProblemFixer = (MockProblemFixer) mockMain.appGraph.problemFixer();
        dialogs = mockMain.appGraph.dialogs();
    }

    protected String stringRes(int stringId) {
        return mockMain.getString(stringId);
    }
}