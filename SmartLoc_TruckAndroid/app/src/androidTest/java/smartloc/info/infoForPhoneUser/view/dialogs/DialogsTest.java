package smartloc.info.infoForPhoneUser.view.dialogs;

import org.junit.Before;
import org.junit.Test;

import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

//@RunWith(MockTestRunner.class)
public class DialogsTest {

    private Main main;
    private AppState appState;
    private ProblemFixer problemFixer;

    @Before
    public void setUp() {
        main = Main.getMainContext();
        appState = main.appGraph.appState();
        problemFixer = main.appGraph.problemFixer();
    }

    @Test
    public void showNextDialog() {
        doNothing().when(problemFixer).fix(EProblem.GOOGLE_MISSING);

        when(appState.isRodoAccepted()).thenReturn(true);
        assertTrue(appState.isRodoAccepted());

        when(appState.isRodoAccepted()).thenReturn(false);
        assertFalse(appState.isRodoAccepted());

        problemFixer.fix((EProblem.GOOGLE_MISSING));
    }

    @Test
    public void cantCopyFromUnreadOrd() {
    }

    @Test
    public void infoZeroCurrOrders() {
    }

    @Test
    public void showAuthProgres() {
    }

    @Test
    public void infoServerStatus() {
    }

    @Test
    public void repeatInfoServerStatus() {
    }

    @Test
    public void locTrackerStart() {
    }

    @Test
    public void locTrackerStop() {
    }

    @Test
    public void askEnableTracking() {
    }

    @Test
    public void repeatAskEnableTracking() {
    }

    @Test
    public void askEnableNetwork() {
    }

    @Test
    public void repeatAskEnableNetwork() {
    }

    @Test
    public void askEnableCamera() {
    }

    @Test
    public void repeatAskEnableCamera() {
    }

    @Test
    public void askEnableGallery() {
    }

    @Test
    public void repeatAskEnableGallery() {
    }

    @Test
    public void askEnableAuth() {
    }

    @Test
    public void repeatAskEnableAuth() {
    }

    @Test
    public void askRodo() {
    }

    @Test
    public void askPhoneNo() {
    }

    @Test
    public void askInstallGoogle() {
    }

    @Test
    public void askTurnOnGoogle() {
    }

    @Test
    public void askPermissionsAll() {
    }

    @Test
    public void askDoExit() {
    }

    @Test
    public void askDoNotExit() {
    }
}