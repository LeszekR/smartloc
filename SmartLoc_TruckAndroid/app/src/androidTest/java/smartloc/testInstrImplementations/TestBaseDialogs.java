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
import smartloc.info.infoForPhoneUser.controller.reminders.Reminders;
import smartloc.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.info.infoForPhoneUser.view.notifications.Notifications;
import smartloc.info.infoForServer.EventReport;
import smartloc.main.controller.main.Main;
import smartloc.main.controller.main.mainLoop.MainLoop;
import smartloc.main.model.ReqsStorage;
import smartloc.main.view.ActvMain;

import static android.content.Context.MODE_PRIVATE;
import static org.mockito.Mockito.reset;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestBaseDialogs {

    protected final String TAG = getClass().getSimpleName();

    protected AppGraph appGraph;
    protected MockMain mockMain;
    protected SpyAppState appStateSpy;
    protected SpyProblemFixer problemFixerSpy;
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
        appGraph = ((MockMain) Main.getMainContext()).appGraph;

        mockMain = (MockMain) appGraph.main();
        appStateSpy = (SpyAppState) appGraph.appState();
        problemFixerSpy = (SpyProblemFixer) appGraph.problemFixer();
        eventReportSpy = appGraph.eventReport();
        locActivatorSpy = appGraph.locActivator();
        dialogsSpy = appGraph.dialogs();
        notificationsSpy = appGraph.notifications();
        locTrackerSpy = appGraph.locTracker();
        mainLoopSpy = appGraph.mainLoop();
        remindersSpy = appGraph.reminders();

        reqsStorage = appGraph.reqsStorage();
        locStorage = appGraph.locStorage();

        dialogsSpy.getDialogsInjector().setDialogs(dialogsSpy);

        reset(mockMain);
        reset(appStateSpy);
        reset(problemFixerSpy);
        reset(eventReportSpy);
        reset(locActivatorSpy);
        reset(dialogsSpy);
        reset(notificationsSpy);
        reset(locTrackerSpy);
        reset(mainLoopSpy);
        reset(remindersSpy);

        mockMain.getSharedPreferences(locStorage.sharedPrefsId, MODE_PRIVATE).edit().clear().commit();
        mockMain.getSharedPreferences(reqsStorage.sharedPrefsId, MODE_PRIVATE).edit().clear().commit();

        appStateSpy.killProblemsAll();
    }

//    @After
//    public void cleanUp() {
//        int i = 0;
//    }

    protected String stringRes(int stringId) {
        return mockMain.getString(stringId);
    }
}