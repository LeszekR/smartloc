package smartloc.testInstrImplementations;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.runners.MethodSorters;
import org.mockito.ArgumentCaptor;

import androidx.test.rule.ActivityTestRule;
import smartloc.features.tracking.controller.LocActivator;
import smartloc.features.tracking.controller.LocTracker;
import smartloc.features.tracking.model.LocStorage;
import smartloc.globals.dagger.AppGraph;
import smartloc.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.Main;
import smartloc.main.controller.main.mainLoop.MainLoop;
import smartloc.main.model.ReqsStorage;
import smartloc.main.view.ActvMain;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class DialogsTestBase {

    protected final String TAG = getClass().getSimpleName();

    protected AppGraph appGraph;
    protected MockMain mockMain;
    protected SpyAppState appStateSpy;
    protected SpyProblemFixer problemFixerSpy;
    protected Dialogs dialogsSpy;
    protected Notifications notificationsSpy;
    protected EventReport eventReportSpy;
    protected LocActivator locActivatorMock;
    protected LocTracker locTrackerSpy;
    protected MainLoop mainLoopSpy;

    protected ReqsStorage reqsStorage;
    protected LocStorage locStorage;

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
        appGraph = ((MockMain) Main.getMainContext()).appGraph;

        mockMain = (MockMain) appGraph.main();
        appStateSpy = (SpyAppState) appGraph.appState();
        problemFixerSpy = (SpyProblemFixer) appGraph.problemFixer();
        eventReportSpy = appGraph.eventReport();
        locActivatorMock = appGraph.locActivator();
        dialogsSpy = appGraph.dialogs();
        notificationsSpy = appGraph.notifications();
        locTrackerSpy = appGraph.locTracker();
        mainLoopSpy = appGraph.mainLoop();

        reqsStorage = appGraph.reqsStorage();
        locStorage = appGraph.locStorage();
    }

    protected String stringRes(int stringId) {
        return mockMain.getString(stringId);
    }
}