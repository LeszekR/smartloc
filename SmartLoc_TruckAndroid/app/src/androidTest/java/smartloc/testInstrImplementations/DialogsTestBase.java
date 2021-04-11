package smartloc.testInstrImplementations;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.runners.MethodSorters;
import org.mockito.ArgumentCaptor;

import androidx.test.rule.ActivityTestRule;
import smartloc.features.tracking.controller.LocActivator;
import smartloc.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.Main;
import smartloc.main.view.ActvMain;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class DialogsTestBase {

    protected final String TAG = getClass().getSimpleName();

    protected MockMain mockMain;
    protected SpyAppState appStateSpy;
    protected SpyProblemFixer problemFixerSpy;
    protected Dialogs dialogsSpy;
    protected EventReport eventReportSpy;
    protected LocActivator locActivatorMock;

    protected ArgumentCaptor<Integer> acInt = ArgumentCaptor.forClass(Integer.class);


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
        appStateSpy = (SpyAppState) mockMain.appGraph.appState();
        problemFixerSpy = (SpyProblemFixer) mockMain.appGraph.problemFixer();
        eventReportSpy = (EventReport) mockMain.appGraph.eventReport();
        locActivatorMock = (LocActivator) mockMain.appGraph.locActivator();
        dialogsSpy = (Dialogs) mockMain.appGraph.dialogs();
    }

    protected String stringRes(int stringId) {
        return mockMain.getString(stringId);
    }
}