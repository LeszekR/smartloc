package smartloc.truckphone.testInstrImplementations;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.runners.MethodSorters;
import org.mockito.ArgumentCaptor;

import androidx.test.rule.ActivityTestRule;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.main.view.ActvMain;

import static android.content.Context.MODE_PRIVATE;
import static org.mockito.Mockito.reset;
import static smartloc.truckphone.utils.InstrTestUtils.disableAnimationsOnEmulator;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestBaseDialogs {

    protected final String TAG = getClass().getSimpleName();

    protected AppGraph appGraph;
    protected MockMain mockMain;
    protected TestAppState appStateSpy;
    protected UtilsTime utilsTimeSpy;
    protected TestProblemFixer problemFixerSpy;
    protected Dialogs dialogsSpy;
    protected Notifications notificationsSpy;
    protected EventReport eventReportSpy;
    protected LocActivator locActivatorSpy;
    protected LocTracker locTrackerSpy;
    protected MainLoop mainLoopSpy;
    protected Reminders remindersSpy;

    protected ReqsStorage reqsStorage;
    protected LocStorage locStorage;

    protected ArgumentCaptor<Integer> acInt = ArgumentCaptor.forClass(Integer.class);

    @Rule
    public ActivityTestRule<ActvMain> activityTestRule = new ActivityTestRule<ActvMain>(ActvMain.class, false, true) {
        @Override
        protected void beforeActivityLaunched() {
            super.beforeActivityLaunched();
        }
    };

    @Before
    public void setUp() {
        disableAnimationsOnEmulator();
        appGraph = ((MockMain) Main.getMainContext()).appGraph;

        mockMain = (MockMain) appGraph.main();
        appStateSpy = (TestAppState) appGraph.appState();
        utilsTimeSpy = appGraph.utilsTime();
        problemFixerSpy = (TestProblemFixer) appGraph.problemFixer();
        eventReportSpy = appGraph.eventReport();
        locActivatorSpy = appGraph.locActivator();
        dialogsSpy = appGraph.dialogs();
        notificationsSpy = appGraph.notifications();
        locTrackerSpy = appGraph.locTracker();
        mainLoopSpy = appGraph.mainLoop();
        remindersSpy = appGraph.reminders();

        reqsStorage = appGraph.reqsStorage();
        locStorage = appGraph.locStorage();

        reset(mockMain, appStateSpy, problemFixerSpy, eventReportSpy, locActivatorSpy,
                dialogsSpy, notificationsSpy, locTrackerSpy, mainLoopSpy, remindersSpy);

        mockMain.getSharedPreferences(locStorage.sharedPrefsId, MODE_PRIVATE).edit().clear().commit();
        mockMain.getSharedPreferences(reqsStorage.sharedPrefsId, MODE_PRIVATE).edit().clear().commit();

        appStateSpy.killProblemsAll();
    }

    protected String stringRes(int stringId) {
        return mockMain.getString(stringId);
    }
}