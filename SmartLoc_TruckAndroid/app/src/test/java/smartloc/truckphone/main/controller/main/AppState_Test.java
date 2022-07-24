package smartloc.truckphone.main.controller.main;

import android.Manifest;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowApplication;
import org.robolectric.shadows.ShadowNetworkInfo;
import org.robolectric.shadows.ShadowWifiInfo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;

import androidx.fragment.app.FragmentActivity;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.geofencing.model.GeofStorage;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.messages.view.ActvMessages;
import smartloc.truckphone.features.orders.model.Order;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.orders.view.ActvOrdersAll;
import smartloc.truckphone.features.tracking.controller.ILocationManagerWrapper;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForPhoneUser.model.EServerStatus;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.controller.requirements.EServerErr;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.main.view.ActvMain;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.ESendNowMode;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.testTools.DebugSettings;
import smartloc.truckphone.toolsForUnitTests.unitTestUtils.EUnitTestException;

import static android.Manifest.permission.INTERNET;
import static android.Manifest.permission.READ_PHONE_STATE;
import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static com.google.android.gms.common.ConnectionResult.SERVICE_DISABLED;
import static com.google.android.gms.common.ConnectionResult.SERVICE_MISSING;
import static com.google.android.gms.common.ConnectionResult.SUCCESS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.robolectric.Shadows.shadowOf;
import static org.robolectric.shadow.api.Shadow.extract;
import static smartloc.truckphone.globals.components.taskRunner.TaskRunnerStorage.makeStorageId_interval;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.GOOGLE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.NETWORK_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_NET_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PERMISSION_SMS_OFF;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.PHONE_MISSING;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_PASSWORD_REJECT;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SERV_PHONE_UNKNOWN_TO_SERVER;
import static smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem.SWITCH_TO_GPS;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_HTTP_CONN_TIMEOUT;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_HTTP_SERV_INTERNAL_ERR;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_HTTP_SERV_NOT_FOUND;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_SERV_ACTIV_WINDOW_EXPIRED;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_SERV_PASSWORD_REJECT;
import static smartloc.truckphone.main.controller.requirements.EServerErr.ERR_SERV_PHONE_UNKNOWN;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.makeProblemArr;
import static smartloc.truckphone.toolsForUnitTests.unitTestUtils.UnitTestUtils.roboGrantPermissions;

@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class AppState_Test {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    // source
    // https://github.com/robolectric/robolectric/blob/master/robolectric/src/test/java/org/robolectric/shadows/ShadowConnectivityManagerTest.java

//    private final ILocationManagerWrapper locationManagerSpy = spy((ILocationManagerWrapper) getApplicationContext().getSystemService(Context.LOCATION_SERVICE));
    private final TelephonyManager telephonyManager = spy((TelephonyManager) getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE));
    private final WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    private final WifiManager wifiManagerSpy = spy(wifiManager);
    private final ConnectivityManager connectivityManager = spy((ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE));
    private final GoogleApiAvailability googleApiAvailability = spy(GoogleApiAvailability.getInstance());

    private final Main main = getApplicationContext();
    private final MainLoop mainLoop = main.appGraph.mainLoop();
    private final ILocationManagerWrapper locationManagerSpy = spy(main.appGraph.locationManager());
    private final Config config = new Config();
    private final UtilsTime utilsTime = new UtilsTime();

    private MainStorage mainStorage;
    private ReqsStorage reqsStorage;
    private LocStorage locStorage;
    private SendStorage sendStorage;
    private MessagesStorage messagesStorage;
    private OrdersStorage ordersStorage;
    private GeofStorage geofStorage;

    private Permissions permissions;
    private VisibilityChecker visibilityCheckerSpy;
    @Mock private DebugSettings debugSettings;

    private AppState appState;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        mainStorage = spy(new MainStorage(main));
        reqsStorage = spy(new ReqsStorage(main));
        locStorage = spy(new LocStorage(main));
        sendStorage = spy(new SendStorage(main));
        messagesStorage = spy(new MessagesStorage(main));
        ordersStorage = spy(new OrdersStorage(main));
        geofStorage = spy(new GeofStorage(main));

        permissions = new Permissions(main, config, reqsStorage);
        visibilityCheckerSpy = spy(new VisibilityChecker());

        appState = new AppState(
                telephonyManager, locationManagerSpy, wifiManagerSpy, connectivityManager, googleApiAvailability,
                main, config,
                utilsTime, mainStorage, reqsStorage, locStorage, sendStorage, messagesStorage, ordersStorage,
                geofStorage, permissions, visibilityCheckerSpy, debugSettings);
    }


    // =============================================================================================
    @Test
    public void getActiveNetworkInfo_shouldInitializeItself() {
        assertNotNull(connectivityManager.getActiveNetworkInfo());
    }

    /**
     * REQUIREMENTS
     */
    // =============================================================================================
    @Test
    public void checkForServer() {
        ProblemArr problemArr = new ProblemArr();
        clearProblems(problemArr);          // must be done since phone after first install has many problems


        // NO PROBLEM
        // =========================================================================================
        assertNull(appState.checkForServer());


        // SINGLE PROBLEM
        // =========================================================================================
        createProblem(problemArr, EProblem.RODO_DENIED);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PHONE_MISSING);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PASSWORD_MISSING);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        problemArr.add(EProblem.NETWORK_OFF);       // when no signal we also get NETWORK_OFF problem
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.SERV_PHONE_UNKNOWN_TO_SERVER);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.SERV_ACTIVATE_WINDOW_EXPIRED);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.SERV_PASSWORD_REJECT);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PERMISSION_NET_OFF);
        problemArr.add(EProblem.NETWORK_OFF);  // when no net-permissions we also get NETWORK_OFF problem
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.NETWORK_OFF);
        problemArr.add(EProblem.GSM_SIGNAL_LOST);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.HTTP_CONN_TIMEOUT);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.HTTP_SERV_NOT_FOUND);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.SERV_INTERNAL_ERR);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        problemArr.add(EProblem.GOOGLE_OFF);  // when no net-permissions we also get NETWORK_OFF problem
        createProblem(problemArr, EProblem.GOOGLE_MISSING);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GOOGLE_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PERMISSION_SMS_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);


        // MULTIPLE PROBLEMS
        // =========================================================================================
        createProblem(problemArr, EProblem.RODO_DENIED);
        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        createProblem(problemArr, EProblem.NETWORK_LONG_OFF);
        createProblem(problemArr, EProblem.SERV_ACTIVATE_WINDOW_EXPIRED);
        problemArr.add(NETWORK_OFF);  // when NETWORK_LONG_OFF we also get NETWORK_OFF problem
        problemArr.remove(EProblem.NETWORK_LONG_OFF);  // checkForServer() ignores NETWORK_LONG_OFF
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.HTTP_CONN_TIMEOUT);
        createProblem(problemArr, EProblem.PHONE_MISSING);
        createProblem(problemArr, EProblem.GOOGLE_MISSING);
        problemArr.add(EProblem.GOOGLE_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PASSWORD_MISSING);
        createProblem(problemArr, EProblem.HTTP_SERV_NOT_FOUND);
        createProblem(problemArr, EProblem.GOOGLE_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);

//        createProblem(problemArr, EProblem.SERV_PHONE_UNKNOWN_TO_SERVER);
//        createProblem(problemArr, EProblem.HTTP_SERV_INTERNAL_ERR);
        createProblem(problemArr, EProblem.SERV_PASSWORD_REJECT);
        createProblem(problemArr, EProblem.PERMISSION_NET_OFF);
        createProblem(problemArr, EProblem.PERMISSION_SMS_OFF);
        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        createProblem(problemArr, EProblem.NETWORK_LONG_OFF);
        problemArr.add(NETWORK_OFF);  // when NETWORK_LONG_OFF we also get NETWORK_OFF problem
        problemArr.remove(EProblem.NETWORK_LONG_OFF);  // checkForServer() ignores NETWORK_LONG_OFF
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);


        // ALL PROBLEMS
        // =========================================================================================
        createProblem(problemArr, EProblem.RODO_DENIED);
        createProblem(problemArr, EProblem.PHONE_MISSING);
        createProblem(problemArr, EProblem.PASSWORD_MISSING);

        // only one server problem is possible at given time - only last server error is recorded
//        createProblem(problemArr, EProblem.SERV_PHONE_UNKNOWN_TO_SERVER);
//        createProblem(problemArr, EProblem.SERV_ACTIVATE_WINDOW_EXPIRED);
//        createProblem(problemArr, EProblem.SERV_PASSWORD_REJECT);
//        createProblem(problemArr, EProblem.HTTP_CONN_TIMEOUT);
//        createProblem(problemArr, EProblem.HTTP_SERV_NOT_FOUND);
//        createProblem(problemArr, EProblem.HTTP_SERV_INTERNAL_ERR);
        createProblem(problemArr, EProblem.PERMISSION_NET_OFF);

        createProblem(problemArr, EProblem.PERMISSION_SMS_OFF);
        createProblem(problemArr, EProblem.NETWORK_LONG_OFF);
        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        problemArr.add(NETWORK_OFF);  // when NETWORK_LONG_OFF we also get NETWORK_OFF problem
        problemArr.remove(EProblem.NETWORK_LONG_OFF);  // checkForServer() ignores NETWORK_LONG_OFF

        // only one Google problem is possible at given time
//        createProblem(problemArr, EProblem.GOOGLE_MISSING);
        createProblem(problemArr, EProblem.GOOGLE_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForServer()));
        clearProblems(problemArr);
    }

    @Test
    public void checkForTracking() {
        ProblemArr problemArr = new ProblemArr();
        clearProblems(problemArr);          // must be done since phone after first install has many problems


        // NO PROBLEM
        // =========================================================================================
        assertNull(appState.checkForLocatingNow());


        // SINGLE PROBLEM
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_LOC_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.RODO_DENIED);
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.NETWORK_OFF);
        problemArr.add(EProblem.GSM_SIGNAL_LOST);  // when  NETWORK_OFF we also get SIGNAL_LOST problem
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        problemArr.add(EProblem.NETWORK_LONG_OFF);  // when SIGNAL_LOST we also get NETWORK_OFF problem
        problemArr.add(NETWORK_OFF);  // when NETWORK_LONG_OFF we also get NETWORK_OFF problem
        problemArr.remove(EProblem.NETWORK_LONG_OFF);  // checkForTracking() ignores NETWORK_LONG_OFF
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.ORDER_ON_TRACKING_OFF);
        problemArr.add(EProblem.TRACKING_OFF);
        problemArr.remove(EProblem.ORDER_ON_TRACKING_OFF);  // checkForTracking() ignores ORDER_ON_TRACKING_OFF
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.TRACKING_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GPS_OFF);
        createProblem(problemArr, PERMISSION_NET_OFF);
        problemArr.add(NETWORK_OFF);  // when PERMISSION_NET_OFF we also get NETWORK_OFF problem
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.SWITCH_TO_GPS);
        problemArr.add(EProblem.GPS_OFF);
        problemArr.remove(SWITCH_TO_GPS);  // our mock AppState creates GPS_OFF to achieve SWITCH_TO_GPS
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);


        // MULTIPLE PROBLEMS
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_LOC_OFF);
        createProblem(problemArr, EProblem.RODO_DENIED);
        createProblem(problemArr, EProblem.NETWORK_OFF);
        problemArr.add(EProblem.GSM_SIGNAL_LOST);
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        createProblem(problemArr, EProblem.GPS_OFF);
        createProblem(problemArr, EProblem.ORDER_ON_TRACKING_OFF);
        problemArr.remove(EProblem.ORDER_ON_TRACKING_OFF);
        problemArr.add(EProblem.TRACKING_OFF);
        problemArr.add(EProblem.NETWORK_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        problemArr.add(EProblem.NETWORK_LONG_OFF);
        createProblem(problemArr, EProblem.GPS_OFF);
        createProblem(problemArr, EProblem.SWITCH_TO_GPS); // needs tracking on & gps off
        problemArr.remove(EProblem.NETWORK_LONG_OFF);
        problemArr.add(EProblem.NETWORK_OFF);
        problemArr.remove(SWITCH_TO_GPS);
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);


        // ALL PROBLEMS
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_LOC_OFF);
        createProblem(problemArr, EProblem.RODO_DENIED);
        createProblem(problemArr, EProblem.NETWORK_OFF);
        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        createProblem(problemArr, EProblem.ORDER_ON_TRACKING_OFF);
        createProblem(problemArr, EProblem.TRACKING_OFF);
        createProblem(problemArr, EProblem.GPS_OFF);
        problemArr.remove(EProblem.ORDER_ON_TRACKING_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForLocatingNow()));
        clearProblems(problemArr);
    }

    @Test
    public void checkForSending() {
        ProblemArr problemArr = new ProblemArr();
        clearProblems(problemArr);          // must be done since phone after first install has many problems


        // NO PROBLEM
        // =========================================================================================
        assertNull(appState.checkForSending());


        // SINGLE PROBLEM
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_NET_OFF);
        problemArr.add(EProblem.NETWORK_LONG_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForSending()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PERMISSION_SMS_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForSending()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.RODO_DENIED);
        assertTrue(equalProblemArr(problemArr, appState.checkForSending()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PHONE_MISSING);
        assertTrue(equalProblemArr(problemArr, appState.checkForSending()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PASSWORD_MISSING);
        assertTrue(equalProblemArr(problemArr, appState.checkForSending()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.NETWORK_LONG_OFF);
        problemArr.add(EProblem.GSM_SIGNAL_LOST);
        assertTrue(equalProblemArr(problemArr, appState.checkForSending()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        problemArr.add(EProblem.NETWORK_LONG_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForSending()));
        clearProblems(problemArr);


        // MULTIPLE PROBLEMS
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_NET_OFF);
        problemArr.add(EProblem.NETWORK_LONG_OFF);
        createProblem(problemArr, EProblem.PHONE_MISSING);
        assertTrue(equalProblemArr(problemArr, appState.checkForSending()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PERMISSION_SMS_OFF);
        createProblem(problemArr, EProblem.RODO_DENIED);
        createProblem(problemArr, EProblem.PHONE_MISSING);
        createProblem(problemArr, EProblem.PASSWORD_MISSING);
        assertTrue(equalProblemArr(problemArr, appState.checkForSending()));
        clearProblems(problemArr);


        // ALL PROBLEMS
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_NET_OFF);
        createProblem(problemArr, EProblem.PERMISSION_SMS_OFF);
        createProblem(problemArr, EProblem.RODO_DENIED);
        createProblem(problemArr, EProblem.PHONE_MISSING);
        createProblem(problemArr, EProblem.PASSWORD_MISSING);
        createProblem(problemArr, EProblem.NETWORK_LONG_OFF);
        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        assertTrue(equalProblemArr(problemArr, appState.checkForSending()));
        clearProblems(problemArr);
    }

    @Test
    public void checkForAuth() {
        ProblemArr problemArr = new ProblemArr();
        clearProblems(problemArr);          // must be done since phone after first install has many problems


        // NO PROBLEM
        // =========================================================================================
        assertNull(appState.checkForAuth());


        // SINGLE PROBLEM
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_NET_OFF);
        problemArr.add(EProblem.NETWORK_LONG_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForAuth()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.NETWORK_LONG_OFF);
        problemArr.add(EProblem.GSM_SIGNAL_LOST);
        assertTrue(equalProblemArr(problemArr, appState.checkForAuth()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        problemArr.add(EProblem.NETWORK_LONG_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForAuth()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GOOGLE_MISSING);
        problemArr.add(EProblem.GOOGLE_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForAuth()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GOOGLE_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForAuth()));
        clearProblems(problemArr);


        // MULTIPLE PROBLEMS
        // =========================================================================================
        createProblem(problemArr, EProblem.NETWORK_LONG_OFF);
        problemArr.add(EProblem.GSM_SIGNAL_LOST);
        createProblem(problemArr, EProblem.GOOGLE_MISSING);
        problemArr.add(EProblem.GOOGLE_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForAuth()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        problemArr.add(EProblem.NETWORK_LONG_OFF);
        createProblem(problemArr, EProblem.GOOGLE_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForAuth()));
        clearProblems(problemArr);


        // ALL PROBLEMS
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_NET_OFF);
        createProblem(problemArr, EProblem.NETWORK_LONG_OFF);
        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        createProblem(problemArr, EProblem.GOOGLE_MISSING);
        problemArr.add(EProblem.GOOGLE_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForAuth()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PERMISSION_NET_OFF);
        createProblem(problemArr, EProblem.NETWORK_LONG_OFF);
        createProblem(problemArr, EProblem.GSM_SIGNAL_LOST);
        createProblem(problemArr, EProblem.GOOGLE_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForAuth()));
        clearProblems(problemArr);
    }

    @Test
    public void checkForCamera() {
        ProblemArr problemArr = new ProblemArr();
        clearProblems(problemArr);          // must be done since phone after first install has many problems


        // NO PROBLEM
        // =========================================================================================
        assertNull(appState.checkForCamera());


        // SINGLE PROBLEM
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_FILES_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForCamera()));
        clearProblems(problemArr);

        createProblem(problemArr, EProblem.PERMISSION_CAMERA_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForCamera()));
        clearProblems(problemArr);


        // ALL PROBLEMS
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_FILES_OFF);
        createProblem(problemArr, EProblem.PERMISSION_CAMERA_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForCamera()));
        clearProblems(problemArr);
    }

    @Test
    public void checkForFiles() {
        ProblemArr problemArr = new ProblemArr();
        clearProblems(problemArr);          // must be done since phone after first install has many problems


        // NO PROBLEM
        // =========================================================================================
        assertNull(appState.checkForFiles());


        // ALL PROBLEMS
        // =========================================================================================
        createProblem(problemArr, EProblem.PERMISSION_FILES_OFF);
        assertTrue(equalProblemArr(problemArr, appState.checkForFiles()));
    }


    /**
     * SERVER STATUS
     */
    // =============================================================================================
    @Test
    public void isServerLongOut() {
        reqsStorage.setTimeServerLost(null);
        assertFalse(appState.isServerLongOut());

        reqsStorage.setTimeServerLost(utilsTime.nowMillis());
        assertFalse(appState.isServerLongOut());

        reqsStorage.setTimeServerLost(utilsTime.nowMillis() - config.SERVER_LOST_LONG_MS - 1);
        assertTrue(appState.isServerLongOut());
    }

    @Test
    public void getServerStatus() {
        AppState appStateSpy =  spy(appState);
        ProblemArr problems;

        // OUT ON REQUIREMENTS
        returnProblemsOnCheckForServer(appStateSpy, SERV_PHONE_UNKNOWN_TO_SERVER);
        assertEquals(EServerStatus.OUT, appStateSpy.getServerStatus());

        returnProblemsOnCheckForServer(appStateSpy, PHONE_MISSING, SERV_PASSWORD_REJECT);
        assertEquals(EServerStatus.OUT, appStateSpy.getServerStatus());


        // OUT ON HTTP AND SMS THOUGH REQUIREMENTS ARE OK
        returnProblemsOnCheckForServer(appStateSpy, NETWORK_OFF, PERMISSION_SMS_OFF);
        assertEquals(EServerStatus.OUT, appStateSpy.getServerStatus());


        // HTTP_OK
        returnProblemsOnCheckForServer(appStateSpy, PERMISSION_SMS_OFF);
        assertEquals(EServerStatus.HTTP_OK, appStateSpy.getServerStatus());

        returnProblemsOnCheckForServer(appStateSpy);
        assertEquals(EServerStatus.HTTP_OK, appStateSpy.getServerStatus());

        doReturn(null).when(appStateSpy).checkForServer();
        assertEquals(EServerStatus.HTTP_OK, appStateSpy.getServerStatus());


        // SMS_OK
        returnProblemsOnCheckForServer(appStateSpy, NETWORK_OFF, PERMISSION_NET_OFF, GOOGLE_MISSING);
        assertEquals(EServerStatus.SMS_OK, appStateSpy.getServerStatus());
    }

    private void returnProblemsOnCheckForServer(@NotNull AppState appStateSpy, @Nullable EProblem... eProblems) {
        ProblemArr problems = makeProblemArr(eProblems);
        doReturn(problems).when(appStateSpy).checkForServer();
    }


    /**
     * WHAT IS VISIBLE ON TOP
     */
    // =============================================================================================
    @Test
    public void isAppVisible() {
        ActvMain activity_1 = new ActvMain();
        ActvOrdersAll activity_2 = new ActvOrdersAll();
        ActvMessages activity_3 = new ActvMessages();

        // app not visible
        assertFalse(appState.isAppVisible());

        // FIRST Activity => STARTED
        visibilityCheckerSpy.startVisibility(activity_1);
        assertTrue(appState.isAppVisible());

        // SECOND Activity => STARTED
        visibilityCheckerSpy.startVisibility(activity_2);
        assertTrue(appState.isAppVisible());

        // FIRST Activity <= STOPPED
        visibilityCheckerSpy.stopVisibility(activity_1);
        assertTrue(appState.isAppVisible());

        // THIRD Activity => STARTED
        visibilityCheckerSpy.startVisibility(activity_3);
        assertTrue(appState.isAppVisible());

        // SECOND Activity <= STOPPED
        visibilityCheckerSpy.stopVisibility(activity_2);
        assertTrue(appState.isAppVisible());

        // THIRD Activity <= STOPPED
        // App NOT visible
        visibilityCheckerSpy.stopVisibility(activity_3);
        assertFalse(appState.isAppVisible());
    }

    private void testActivityVisibility(FragmentActivity  otherActivity, FragmentActivity activityTested, Callable<Boolean> testMethod) {
        try {
            // ActivityMessages not visible
            assertFalse(testMethod.call());

            // Other Activity => STARTED
            visibilityCheckerSpy.startVisibility(otherActivity);
            assertFalse(testMethod.call());

            // Messages Activity <= STARTED
            visibilityCheckerSpy.stopVisibility(otherActivity);
            visibilityCheckerSpy.startVisibility(activityTested);
            assertTrue(testMethod.call());

            // Messages Activity <= STOPPED
            visibilityCheckerSpy.startVisibility(otherActivity);
            visibilityCheckerSpy.stopVisibility(activityTested);
            assertFalse(testMethod.call());

            // Messages Activity <= STOPPED
            visibilityCheckerSpy.stopVisibility(otherActivity);
            assertFalse(testMethod.call());
        } catch (Exception e) {
            fail();
        }
    }

//    @Test
//    public void isMsgsVisible() {
//        testActivityVisibility(new ActvMain(), new ActvMessages(), appState::isMsgsVisible);
//    }
//
//    // TODO 1: remove after refactoring ActvQuickMessages to ViewModel
//    @Test
//    public void isQuickMsgsVisible() {
//        testActivityVisibility(new ActvMain(), new ActvMessagesQuick(), appState::isQuickMsgsVisible);
//    }
//
//    @Test
//    public void isMainActvVisible() {
//        testActivityVisibility(new ActvMessages(), new ActvMain(), appState::isMainActvVisible);
//    }
//
//    @Test
//    public void isAllOrdersVisible() {
//        testActivityVisibility(new ActvMain(), new ActvOrdersAll(), appState::isAllOrdersVisible);
//    }
//
//    @Test  // TODO 1: make test
//    public void isCurrentOrderVisible() {
//        // TODO 9: add check for id of the visible order - for now only temporarily it is NOT checked
////        testActivityVisibility(new ActvMain(), new ActvOrderCurrent(), appState::isCurrentOrderVisible);
//        throw MException.get(EUnitTestException.UNIMPLEMENTED_METHOD_TO_BE_TESTED, "not fully implemented", TAG);
//    }
//
//    @Test  // TODO 1: make test
//    public void isWholeOrdVisible() {
//        throw MException.get(EUnitTestException.UNIMPLEMENTED_METHOD_TO_BE_TESTED, "not implemented", TAG);
//    }
//
//
//    /**
//     * MESSAGES
//     */
//    // =============================================================================================
//    @Test  // TODO 1: make test
//    public void hasNewMsg() {
//        throw MException.get(EUnitTestException.UNIMPLEMENTED_METHOD_TO_BE_TESTED, "not implemented", TAG);
//    }
//
//
//    /**
//     * ORDERS
//     */
//    // =============================================================================================
//    @Test  // TODO 1: make test
//    public void hasNewOrder() {
//        throw MException.get(EUnitTestException.UNIMPLEMENTED_METHOD_TO_BE_TESTED, "not implemented", TAG);
//    }
//
//    @Test  // TODO 1: make test
//    public void// .isOrderUnderWay() {
//        throw MException.get(EUnitTestException.UNIMPLEMENTED_METHOD_TO_BE_TESTED, "not implemented", TAG);
//    }
//
//    @Test  // TODO 1: make test
//    public void hasOrdBeenRead() {
//        throw MException.get(EUnitTestException.UNIMPLEMENTED_METHOD_TO_BE_TESTED, "not implemented", TAG);
//    }
//
//
//    /**
//     * GEOFENCING
//     */
//    // =============================================================================================
//    @Test  // TODO 1: make test
//    public void hasGeofencAny() {
//        throw MException.get(EUnitTestException.UNIMPLEMENTED_METHOD_TO_BE_TESTED, "Tested method dependency (method in GeofStorage) yet unimplemented", TAG);
//    }
//
//    @Test  // TODO 1: make test
//    public void hasGeofencPoint() {
//        throw MException.get(EUnitTestException.UNIMPLEMENTED_METHOD_TO_BE_TESTED, "not implemented", TAG);
//    }


    /**
     * TRACKING
     */
    // =============================================================================================
    @Test
    public void isGpsOn() {
        doReturn(false).when(locationManagerSpy).isProviderEnabled(anyString());
        assertFalse(appState.isGpsOn());

        doReturn(true).when(locationManagerSpy).isProviderEnabled(anyString());
        assertTrue(appState.isGpsOn());
    }

    @Test
    public void isTrackingOn() {
        assertFalse(appState.isTrackingOn());

        locStorage.setTrackingEnabled(true);
        assertTrue(appState.isTrackingOn());

        locStorage.setTrackingEnabled(false);
        assertFalse(appState.isTrackingOn());
    }

    @Ignore("stop ignoring when GeofStorage is fully implemented")
    @Test
    // TODO 2 test: stop ignoring when GeofStorage is fully implemented
    public void isFastTracking() {
        assertFalse(appState.isFastTracking());

        locStorage.setTimeEndFastTracking(utilsTime.currentTimestamp() + 10000);
        assertTrue(appState.isFastTracking());

        locStorage.setTimeEndFastTracking(0L);
        geofStorage.setGeofencClose(true);
        assertTrue(appState.isFastTracking());

        geofStorage.setGeofencClose(false);
        locStorage.setLocatingFreqFast(true);
        assertTrue(appState.isFastTracking());

        locStorage.setTimeEndFastTracking(utilsTime.currentTimestamp() + 10000);
        geofStorage.setGeofencClose(true);
        locStorage.setLocatingFreqFast(true);
        assertTrue(appState.isFastTracking());

        locStorage.setTimeEndFastTracking(0L);
        geofStorage.setGeofencClose(false);
        locStorage.setLocatingFreqFast(false);
        assertFalse(appState.isFastTracking());
    }

    @Test
    public void hasFreshLocationRequest() {
        assertFalse(appState.hasFreshLocationRequest());

        locStorage.addPacketToWaitingRoom(new PacketToServer(1, EPacketToServer.ACTIVATE));
        assertFalse(appState.hasFreshLocationRequest());

        locStorage.addPacketToWaitingRoom(new PacketToServer(2, EPacketToServer.POSITION_REPORT));
        assertTrue(appState.hasFreshLocationRequest());

        locStorage.clearPacketsWaitingForPosition();
        assertFalse(appState.hasFreshLocationRequest());
    }


    /**
     * CONNECTIVITY
     */
    // =============================================================================================
    @Test
    public void isWifiOn() {
        doReturn(false).when(wifiManagerSpy).isWifiEnabled();
        assertFalse(appState.isWifiOn());

        doReturn(true).when(wifiManagerSpy).isWifiEnabled();
        assertTrue(appState.isWifiOn());
    }

    @Test
    public void hasWifiSignal() {
        doReturn(false).when(wifiManagerSpy).isWifiEnabled();
        assertFalse(appState.hasWifiSignal());

        // ...........................................................
        doReturn(true).when(wifiManagerSpy).isWifiEnabled();
        ShadowWifiInfo shadowWifiInfo = shadowOf(wifiManager.getConnectionInfo());

        shadowWifiInfo.setNetworkId(-1);
        assertFalse(appState.hasWifiSignal());

        shadowWifiInfo.setNetworkId(100);
        assertTrue(appState.hasWifiSignal());

        // ...........................................................
        doReturn(true).when(wifiManagerSpy).isWifiEnabled();
        doReturn(null).when(wifiManagerSpy).getConnectionInfo();
        assertFalse(appState.hasWifiSignal());
    }

    @org.robolectric.annotation.Config(minSdk = 19, maxSdk = 25)
    @Test
    public void isGsmDataOn_SDK_19_25() {
        // sim-state NOT ready, data NOT sconnected
        // ...........................................................
        doReturn(TelephonyManager.SIM_STATE_NOT_READY).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.DATA_CONNECTING).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.DATA_SUSPENDED).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());

        doReturn(TelephonyManager.SIM_STATE_ABSENT).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.DATA_CONNECTING).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.DATA_SUSPENDED).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());

        doReturn(TelephonyManager.SIM_STATE_CARD_IO_ERROR).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.DATA_CONNECTING).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.DATA_SUSPENDED).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());

        doReturn(TelephonyManager.SIM_STATE_PIN_REQUIRED).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.DATA_CONNECTING).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.DATA_SUSPENDED).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());


        // sim-state NOT ready, data connected
        // ...........................................................
        doReturn(TelephonyManager.DATA_CONNECTED).when(telephonyManager).getDataState();
        doReturn(TelephonyManager.SIM_STATE_NOT_READY).when(telephonyManager).getSimState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.SIM_STATE_ABSENT).when(telephonyManager).getSimState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.SIM_STATE_CARD_IO_ERROR).when(telephonyManager).getSimState();
        assertFalse(appState.isGsmDataOn());
        doReturn(TelephonyManager.SIM_STATE_PIN_REQUIRED).when(telephonyManager).getSimState();
        assertFalse(appState.isGsmDataOn());

        // sim-state ready, data NOT connected
        // ...........................................................
        doReturn(TelephonyManager.SIM_STATE_READY).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
        assertFalse(appState.isGsmDataOn());

        // sim-state ready, data connected
        // ...........................................................
        doReturn(TelephonyManager.SIM_STATE_READY).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_CONNECTING).when(telephonyManager).getDataState();
        assertTrue(appState.isGsmDataOn());
        doReturn(TelephonyManager.DATA_SUSPENDED).when(telephonyManager).getDataState();
        assertTrue(appState.isGsmDataOn());
        doReturn(TelephonyManager.DATA_CONNECTED).when(telephonyManager).getDataState();
        assertTrue(appState.isGsmDataOn());
    }

    @org.robolectric.annotation.Config(minSdk = 26, maxSdk = 30)
    @Test
    public void isGsmDataOn_SDK_26_30() {
        roboGrantPermissions(READ_PHONE_STATE);

        doReturn(false).when(telephonyManager).isDataEnabled();
        assertFalse(appState.isGsmDataOn());

        doReturn(true).when(telephonyManager).isDataEnabled();
        assertTrue(appState.isGsmDataOn());
    }

    @Test
    public void hasGsmSignal() {
        // sim-state NOT ready, data NOT connected
        // ...........................................................
        doReturn(TelephonyManager.SIM_STATE_NOT_READY).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.DATA_CONNECTING).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.DATA_SUSPENDED).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());

        doReturn(TelephonyManager.SIM_STATE_ABSENT).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.DATA_CONNECTING).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.DATA_SUSPENDED).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());

        doReturn(TelephonyManager.SIM_STATE_CARD_IO_ERROR).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.DATA_CONNECTING).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.DATA_SUSPENDED).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());

        doReturn(TelephonyManager.SIM_STATE_PIN_REQUIRED).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.DATA_CONNECTING).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.DATA_SUSPENDED).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());


        // sim-state NOT ready, data connected
        // ...........................................................
        doReturn(TelephonyManager.DATA_CONNECTED).when(telephonyManager).getDataState();
        doReturn(TelephonyManager.SIM_STATE_NOT_READY).when(telephonyManager).getSimState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.SIM_STATE_ABSENT).when(telephonyManager).getSimState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.SIM_STATE_CARD_IO_ERROR).when(telephonyManager).getSimState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.SIM_STATE_PIN_REQUIRED).when(telephonyManager).getSimState();
        assertFalse(appState.hasGsmSignal());

        // sim-state ready, data NOT connected
        // ...........................................................
        doReturn(TelephonyManager.SIM_STATE_READY).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.DATA_CONNECTING).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());
        doReturn(TelephonyManager.DATA_SUSPENDED).when(telephonyManager).getDataState();
        assertFalse(appState.hasGsmSignal());

        // sim-state ready, data connected
        // ...........................................................
        doReturn(TelephonyManager.SIM_STATE_READY).when(telephonyManager).getSimState();
        doReturn(TelephonyManager.DATA_CONNECTED).when(telephonyManager).getDataState();
        assertTrue(appState.hasGsmSignal());
    }

    @org.robolectric.annotation.Config(minSdk = 26, maxSdk = 28)
    @Test
    public void isNetAvailable() {
        roboGrantPermissions(READ_PHONE_STATE);
        ShadowApplication shadowApp = extract(main);
        shadowApp.grantPermissions(INTERNET);
        ShadowWifiInfo shadowWifiInfo = shadowOf(wifiManager.getConnectionInfo());
        doReturn(TelephonyManager.SIM_STATE_READY).when(telephonyManager).getSimState();    // GSM signal
        doReturn(TelephonyManager.DATA_CONNECTED).when(telephonyManager).getDataState();    // GSM signal

        // WiFi NOT on - GsmData NOT on
        shadowWifiInfo.setNetworkId(100);                               // WiFi signal
        // ...........................................................
        doReturn(false).when(wifiManagerSpy).isWifiEnabled();           // Wifi on/off
        doReturn(false).when(telephonyManager).isDataEnabled();          // GsmData on/off
        // ------------------------------
        assertFalse(appState.isNetAvailable());


        // WiFi NOT on - GsmData on
        // ...........................................................
        doReturn(false).when(wifiManagerSpy).isWifiEnabled();           // Wifi on/off
        doReturn(true).when(telephonyManager).isDataEnabled();          // GsmData on/off
        // ------------------------------
        assertTrue(appState.isNetAvailable());


        // WiFi on - GsmData NOT on
        // ...........................................................
        doReturn(true).when(wifiManagerSpy).isWifiEnabled();           // Wifi on/off
        doReturn(false).when(telephonyManager).isDataEnabled();          // GsmData on/off
        // ------------------------------
        assertTrue(appState.isNetAvailable());


        // WiFi on - GsmData on
        // ...........................................................
        doReturn(true).when(wifiManagerSpy).isWifiEnabled();           // Wifi on/off
        doReturn(true).when(telephonyManager).isDataEnabled();          // GsmData on/off
        // ------------------------------
        assertTrue(appState.isNetAvailable());


        // =========================================================================================
        // NO WiFi signal - GsmData NOT on
        doReturn(true).when(wifiManagerSpy).isWifiEnabled();           // Wifi on/off
        // ...........................................................
        shadowWifiInfo.setNetworkId(-1);                               // WiFi signal
        doReturn(false).when(telephonyManager).isDataEnabled();          // GsmData on/off
        // ------------------------------
        assertFalse(appState.isNetAvailable());


        // WiFi NOT on - GsmData on
        // ...........................................................
        shadowWifiInfo.setNetworkId(-1);                               // WiFi signal
        doReturn(true).when(telephonyManager).isDataEnabled();          // GsmData on/off
        // ------------------------------
        assertTrue(appState.isNetAvailable());


        // WiFi on - GsmData NOT on
        // ...........................................................
        shadowWifiInfo.setNetworkId(100);                               // WiFi signal
        doReturn(false).when(telephonyManager).isDataEnabled();          // GsmData on/off
        // ------------------------------
        assertTrue(appState.isNetAvailable());


        // WiFi on - GsmData on
        // ...........................................................
        shadowWifiInfo.setNetworkId(100);                               // WiFi signal
        doReturn(true).when(telephonyManager).isDataEnabled();          // GsmData on/off
        // ------------------------------
        assertTrue(appState.isNetAvailable());


        // =========================================================================================
        // no INTERNET permission
        // ...........................................................
        doReturn(true).when(wifiManagerSpy).isWifiEnabled();            // Wifi on/off
        shadowWifiInfo.setNetworkId(100);                               // WiFi signal
        doReturn(true).when(telephonyManager).isDataEnabled();          // GsmData on/off
        // ------------------------------
        shadowApp.denyPermissions(INTERNET);
        // ------------------------------
        assertFalse(appState.isNetAvailable());

        // all ok
        // ...........................................................
        shadowApp.grantPermissions(INTERNET);
        // ------------------------------
        assertTrue(appState.isNetAvailable());
    }

    @Ignore("make test if needed")
    @Test
    public void isRoamingEnabled() {
        // TODO 1: make test if needed
        // TODO 9: not implemented in source methods - then implement this test
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, "not implemented", TAG);
    }

    @Test
    public void isNetworkConnected() {
        ShadowNetworkInfo shadowNetworkInfo = shadowOf(connectivityManager.getActiveNetworkInfo());

        shadowNetworkInfo.setConnectionStatus(NetworkInfo.State.CONNECTING);
        assertFalse(appState.isNetworkConnected());

        shadowNetworkInfo.setConnectionStatus(NetworkInfo.State.DISCONNECTED);
        assertFalse(appState.isNetworkConnected());

        shadowNetworkInfo.setConnectionStatus(NetworkInfo.State.DISCONNECTING);
        assertFalse(appState.isNetworkConnected());

        shadowNetworkInfo.setConnectionStatus(NetworkInfo.State.SUSPENDED);
        assertFalse(appState.isNetworkConnected());

        shadowNetworkInfo.setConnectionStatus(NetworkInfo.State.UNKNOWN);
        assertFalse(appState.isNetworkConnected());

        // ...........................................................
        shadowNetworkInfo.setConnectionStatus(NetworkInfo.State.CONNECTED);
        assertTrue(appState.isNetworkConnected());
    }

    @Test
    public void hasSentPasswordRequest() {
        // no such packet
        assertFalse(appState.hasSentPasswordRequest());

        // has such packet
        // WARNING: we use any packet here since AppState (for now) only checks if it is not null
        // if it ever starts checking the Packet type - refactor this here
        final PacketToServer packetActivate = new PacketToServer(1, EPacketToServer.ACTIVATE);
        doReturn(packetActivate).when(sendStorage).getPasswordRequestPacket();
        assertTrue(appState.hasSentPasswordRequest());
    }


    /**
     * PACKETS
     */
    // =============================================================================================
    @Test
    public void hasPacketsToSend() {
        assertFalse(appState.hasPacketsToSend());

        Set<PacketToServer> packets = new HashSet<>();
        packets.add(new PacketToServer(1, EPacketToServer.ACTIVATE));
        sendStorage.setPacketsToSend(packets);
        assertTrue(appState.hasPacketsToSend());

        packets.add(new PacketToServer(2, EPacketToServer.ACTIVATE));
        sendStorage.setPacketsToSend(packets);
        assertTrue(appState.hasPacketsToSend());

        packets = new HashSet<>();
        sendStorage.setPacketsToSend(packets);
        assertFalse(appState.hasPacketsToSend());
    }

    @Test
    public void shouldSendNowAll() {
        assertFalse(appState.shouldSendNowAll());

        sendStorage.setSendNowMode(ESendNowMode.ALL);
        assertTrue(appState.shouldSendNowAll());

        sendStorage.setSendNowMode(ESendNowMode.URGENT_ONLY);
        assertFalse(appState.shouldSendNowAll());
    }


    /**
     * REQUIREMENTS
     */
    // =============================================================================================
    // EXAMPLES
    // https://www.codota.com/code/java/methods/org.robolectric.shadows.ShadowApplication/grantPermissions
    // https://chromium.googlesource.com/external/robolectric/+/master/robolectric/src/test/java/org/robolectric/shadows/ShadowPackageManagerTest.java
    @Test
    public void apstHasPermission() {
        assertFalse(appState.hasPermission(Manifest.permission.READ_SMS));

        ShadowApplication shadowApp = extract(main);
        shadowApp.grantPermissions(Manifest.permission.READ_SMS);
        assertTrue(appState.hasPermission(Manifest.permission.READ_SMS));

        shadowApp.grantPermissions(INTERNET, Manifest.permission.ACCESS_FINE_LOCATION);
        shadowApp.denyPermissions(Manifest.permission.READ_SMS);
        assertTrue(appState.hasPermission(INTERNET));
        assertTrue(appState.hasPermission(Manifest.permission.ACCESS_FINE_LOCATION));
        assertFalse(appState.hasPermission(Manifest.permission.READ_SMS));
    }

    @Test
    @org.robolectric.annotation.Config(sdk = {19, 22, 23, 28})
    public void isDontAskAgain() {
        final String pCamera = Manifest.permission.CAMERA;
        final String pInternet = Manifest.permission.INTERNET;
        ActvMain actvMainMock = mock(ActvMain.class);
        doReturn(actvMainMock).when(visibilityCheckerSpy).getActivity(); // it is NOT ignored - it is used by appState

        if (Build.VERSION.SDK_INT < 23) {
            assertFalse(appState.isDontAskAgain(pCamera));
            assertFalse(appState.isDontAskAgain(pInternet));
        } else {
            doReturn(false).when(actvMainMock).shouldShowRequestPermissionRationale(pCamera);
            assertFalse(actvMainMock.shouldShowRequestPermissionRationale(pCamera));
            assertFalse(actvMainMock.shouldShowRequestPermissionRationale(pInternet));
            assertFalse(appState.isDontAskAgain(pCamera));
            assertFalse(appState.isDontAskAgain(pInternet));
        }
        
        // CAMERA permission is denied, but without don't ask again
        reqsStorage.setPermissionDenied(pCamera, true);
        if (Build.VERSION.SDK_INT < 23) {
            assertFalse(appState.isDontAskAgain(pCamera));
            assertFalse(appState.isDontAskAgain(pInternet));
        } else {
            doReturn(true).when(actvMainMock).shouldShowRequestPermissionRationale(pCamera);
            assertFalse(appState.isDontAskAgain(pCamera));
            assertFalse(appState.isDontAskAgain(pInternet));
        }

        // CAMERA permission is denied with don't ask again
        reqsStorage.setPermissionDenied(pCamera, true);
        if (Build.VERSION.SDK_INT < 23) {
            assertFalse(appState.isDontAskAgain(pCamera));
            assertFalse(appState.isDontAskAgain(pInternet));
        } else {
            doReturn(false).when(actvMainMock).shouldShowRequestPermissionRationale(pCamera);
            assertTrue(appState.isDontAskAgain(pCamera));
            assertFalse(appState.isDontAskAgain(pInternet));
        }

        // INTERNET permission is denied with don't ask again
        reqsStorage.setPermissionDenied(pInternet, true);
        if (Build.VERSION.SDK_INT < 23) {
            assertFalse(appState.isDontAskAgain(pCamera));
            assertFalse(appState.isDontAskAgain(pInternet));
        } else {
            doReturn(false).when(actvMainMock).shouldShowRequestPermissionRationale(pInternet);
            assertTrue(appState.isDontAskAgain(pCamera));
            assertTrue(appState.isDontAskAgain(pInternet));
        }

        // BOTH permissions granted
        reqsStorage.setPermissionDenied(pCamera, false);
        reqsStorage.setPermissionDenied(pInternet, false);
        if (Build.VERSION.SDK_INT < 23) {
            assertFalse(appState.isDontAskAgain(pCamera));
            assertFalse(appState.isDontAskAgain(pInternet));
        } else {
            // here only false can be returned - OS guarantees it when permission is granted
            doReturn(false).when(actvMainMock).shouldShowRequestPermissionRationale(pCamera);
            doReturn(false).when(actvMainMock).shouldShowRequestPermissionRationale(pInternet);
            assertFalse(appState.isDontAskAgain(pCamera));
            assertFalse(appState.isDontAskAgain(pInternet));
        }
    }

    @Test
    public void anyDontAskAgain() {
        final String pSms = Manifest.permission.READ_SMS;
        final String pInternet = INTERNET;
        ActvMain actvMainMock = mock(ActvMain.class);
        doReturn(actvMainMock).when(visibilityCheckerSpy).getActivity(); // it is NOT ignored - it is used by appState

        assertFalse(appState.anyDontAskAgain());

        // CAMERA permission is denied, but without don't ask again
        reqsStorage.setPermissionDenied(pSms, true);
        doReturn(true).when(actvMainMock).shouldShowRequestPermissionRationale(pSms);
        assertFalse(appState.anyDontAskAgain());

        // CAMERA permission is denied with don't ask again
        reqsStorage.setPermissionDenied(pSms, true);
        doReturn(false).when(actvMainMock).shouldShowRequestPermissionRationale(pSms);
        assertTrue(appState.anyDontAskAgain());

        // INTERNET permission is denied with don't ask again
        reqsStorage.setPermissionDenied(pInternet, true);
        doReturn(false).when(actvMainMock).shouldShowRequestPermissionRationale(pInternet);
        assertTrue(appState.anyDontAskAgain());

        // BOTH permissions granted
        reqsStorage.setPermissionDenied(pSms, false);
        reqsStorage.setPermissionDenied(pInternet, false);
        doReturn(false).when(actvMainMock).shouldShowRequestPermissionRationale(pSms);
        doReturn(false).when(actvMainMock).shouldShowRequestPermissionRationale(pInternet);
        assertFalse(appState.anyDontAskAgain());
    }

    @Test
    public void isRodoAccepted() {
        assertFalse(appState.isRodoAccepted());

        reqsStorage.setRodoAccepted(true);
        assertTrue(appState.isRodoAccepted());

        reqsStorage.setRodoAccepted(false);
        assertFalse(appState.isRodoAccepted());
    }

    @Test
    public void isGoogleInstalled() {
        doReturn(SERVICE_DISABLED).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertTrue(appState.isGoogleInstalled());

        doReturn(ConnectionResult.SERVICE_INVALID).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertTrue(appState.isGoogleInstalled());

        doReturn(ConnectionResult.SERVICE_MISSING_PERMISSION).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertTrue(appState.isGoogleInstalled());

        doReturn(ConnectionResult.SERVICE_UPDATING).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertTrue(appState.isGoogleInstalled());

        doReturn(SUCCESS).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertTrue(appState.isGoogleInstalled());

        // MISSING
        doReturn(SERVICE_MISSING).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertFalse(appState.isGoogleInstalled());
    }

    @Test
    public void isGoogleOn() {
        doReturn(SERVICE_DISABLED).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertFalse(appState.isGoogleOn());

        doReturn(ConnectionResult.SERVICE_INVALID).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertFalse(appState.isGoogleOn());

        doReturn(ConnectionResult.SERVICE_MISSING_PERMISSION).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertFalse(appState.isGoogleOn());

        doReturn(ConnectionResult.SERVICE_UPDATING).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertFalse(appState.isGoogleOn());

        doReturn(SERVICE_MISSING).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertFalse(appState.isGoogleOn());


        // GOOGLE IS ON
        doReturn(SUCCESS).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
        assertTrue(appState.isGoogleOn());
    }

    @Test
    public void hasPhoneNo() {
        assertFalse(appState.hasPhoneNo());

        reqsStorage.setPhoneNo("111222555");
        assertTrue(appState.hasPhoneNo());
    }

    @Test
    public void hasFirebase() {
        assertFalse(appState.hasFirebase());

        reqsStorage.setFirebaseId("123123123123");
        assertTrue(appState.hasFirebase());
    }

    @Test
    public void hasPassword() {
        assertFalse(appState.hasPassword());

        reqsStorage.setPassword("abcd000kkk");
        assertTrue(appState.hasPassword());
    }


    /**
     * MAIN-LOOP CHECK-REQUIREMENTS INTERVAL
     */
    // =============================================================================================
    @Test
    public void isCheckReqsFast() {
        assertFalse(appState.isCheckReqsFast());

        mainStorage.saveInterval(makeStorageId_interval(EMainTask.MAINLOOP_CHECK_REQUIREMENTS), config.INTERVAL_CHECK_REQUIREMENTS_FAST);
        assertTrue(appState.isCheckReqsFast());

        mainStorage.saveInterval(makeStorageId_interval(EMainTask.MAINLOOP_CHECK_REQUIREMENTS), config.INTERVAL_CHECK_REQUIREMENTS_NORMAL);
        assertFalse(appState.isCheckReqsFast());
    }

    // ============================================================================================
    private void failOnProblem(EProblem problem, boolean shouldFail) {
        ShadowApplication shadowApp = extract(main);
        int result;
        EServerErr lastErr;

        switch (problem) {
            case GOOGLE_MISSING:
                result = shouldFail ? SERVICE_MISSING : SUCCESS;
                doReturn(result).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
                break;
            case GOOGLE_OFF:
                result = shouldFail ? SERVICE_DISABLED : SUCCESS;
                doReturn(result).when(googleApiAvailability).isGooglePlayServicesAvailable(main);
                break;

            case HTTP_CONN_TIMEOUT:
                lastErr = shouldFail ? ERR_HTTP_CONN_TIMEOUT : null;
                reqsStorage.setLastServerErr(lastErr);
                break;
            case SERV_INTERNAL_ERR:
                lastErr = shouldFail ? ERR_HTTP_SERV_INTERNAL_ERR : null;
                reqsStorage.setLastServerErr(lastErr);
                break;
            case HTTP_SERV_NOT_FOUND:
                lastErr = shouldFail ? ERR_HTTP_SERV_NOT_FOUND : null;
                reqsStorage.setLastServerErr(lastErr);
                break;

            case NETWORK_LONG_OFF:
                failOnProblem(NETWORK_OFF, shouldFail);
                reqsStorage.setTimeServerLost(utilsTime.nowMillis() - config.SERVER_LOST_LONG_MS - 1000);
                break;
            case NETWORK_OFF:
                // TODO 9: see implementation of WiFi checks and correct it here removing redundant instructions
                if (shouldFail) {
                    doReturn(false).when(wifiManagerSpy).isWifiEnabled();
                    shadowOf(wifiManager.getConnectionInfo()).setNetworkId(-1);
                    doReturn(false).when(telephonyManager).isDataEnabled();
                    doReturn(TelephonyManager.DATA_DISCONNECTED).when(telephonyManager).getDataState();
//                    shadowApp.denyPermissions(INTERNET);
                } else {
                    doReturn(true).when(wifiManagerSpy).isWifiEnabled();
                    shadowOf(wifiManager.getConnectionInfo()).setNetworkId(200);
                    doReturn(true).when(telephonyManager).isDataEnabled();
                    doReturn(TelephonyManager.SIM_STATE_READY).when(telephonyManager).getSimState();
                    doReturn(TelephonyManager.DATA_CONNECTED).when(telephonyManager).getDataState();
//                    shadowApp.grantPermissions(INTERNET);
                }
                break;
            case MESSAGE_NEW:
                break;
            case ORDER_NEW:
                break;
            case ORDER_ON_TRACKING_OFF:
                if (shouldFail) {
                    locStorage.setTrackingEnabled(false);

                    Order order = new Order(mock(Util.class));
                    order.setLoadingDate(150);
                    order.setUnloaded(false);
                    List<Order> orderList = new ArrayList<>();
                    orderList.add(order);
                    doReturn(orderList).when(ordersStorage).getCurrentOrders();
                } else {
                    doReturn(null).when(ordersStorage).getCurrentOrders();
                }
                break;

            case PERMISSION_LOC_OFF:
                if (shouldFail) {
                    shadowApp.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION);
                    shadowApp.denyPermissions(Manifest.permission.ACCESS_COARSE_LOCATION);
                } else {
                    shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION);
                    shadowApp.grantPermissions(Manifest.permission.ACCESS_COARSE_LOCATION);
                }
                break;
            case PERMISSION_NET_OFF:
                if (shouldFail) {
                    shadowApp.denyPermissions(INTERNET);
                    shadowApp.denyPermissions(Manifest.permission.ACCESS_NETWORK_STATE);
                } else {
                    shadowApp.grantPermissions(INTERNET);
                    shadowApp.grantPermissions(Manifest.permission.ACCESS_NETWORK_STATE);
                }
                break;
            case PERMISSION_SMS_OFF:
                if (shouldFail) {
                    shadowApp.denyPermissions(Manifest.permission.READ_SMS);
                    shadowApp.denyPermissions(Manifest.permission.SEND_SMS);
                } else {
                    shadowApp.grantPermissions(Manifest.permission.READ_SMS);
                    shadowApp.grantPermissions(Manifest.permission.SEND_SMS);
                }
                break;
            case PERMISSION_FILES_OFF:
                if (shouldFail)
                    shadowApp.denyPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                else
                    shadowApp.grantPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                break;
            case PERMISSION_CAMERA_OFF:
                if (shouldFail)
                    shadowApp.denyPermissions(Manifest.permission.CAMERA);
                else
                    shadowApp.grantPermissions(Manifest.permission.CAMERA);
                break;

            case PASSWORD_MISSING:
                reqsStorage.setPassword(shouldFail ? null : "abc");
                break;
            case PHONE_MISSING:
                reqsStorage.setPhoneNo(shouldFail ? null : "111222333");
                break;
            case DATA_WIPED:
                break;
            case RODO_DENIED:
                reqsStorage.setRodoAccepted(!shouldFail);
                break;
//            case RODO_MISSING:
//                reqsStorage.remove(EReqs);
//                break;

            case SERV_ACTIVATE_WINDOW_EXPIRED:
                lastErr = shouldFail ? ERR_SERV_ACTIV_WINDOW_EXPIRED : null;
                reqsStorage.setLastServerErr(lastErr);
                break;
            case SERV_PASSWORD_REJECT:
                lastErr = shouldFail ? ERR_SERV_PASSWORD_REJECT : null;
                reqsStorage.setLastServerErr(lastErr);
                break;
            case SERV_PHONE_UNKNOWN_TO_SERVER:
                lastErr = shouldFail ? ERR_SERV_PHONE_UNKNOWN : null;
                reqsStorage.setLastServerErr(lastErr);
                break;
            case GSM_SIGNAL_LOST:
                // TODO 9: see implementation of WiFi checks and correct it here removing redundant instructions
                shadowOf(wifiManager.getConnectionInfo()).setNetworkId(shouldFail ? -1 : 100);
                result = shouldFail ? TelephonyManager.DATA_DISCONNECTED : TelephonyManager.DATA_CONNECTED;
                doReturn(result).when(telephonyManager).getDataState();
                break;

            case GPS_OFF:
                doReturn(!shouldFail).when(locationManagerSpy).isProviderEnabled(anyString());
                break;
            case SWITCH_TO_GPS:
                if (shouldFail) {
                    failOnProblem(EProblem.TRACKING_OFF, false);
                    failOnProblem(EProblem.GPS_OFF, true);
                } else
                    failOnProblem(EProblem.GPS_OFF, false);
                break;
            case TRACKING_OFF:
                locStorage.setTrackingEnabled(!shouldFail);
                break;

            case RODO_MISSING:
                break;
            case FIREBASE_MISSING:
                break;
            case SERVER_OUT:
                break;
            case SERVER_SMS_ONLY:
                break;
            default:
                throw new RuntimeException("Unsupported case in AppState_Test.failOnProblem(...?...)");
        }
    }

    private void clearProblems(ProblemArr problemArr) {
        EProblem[] problems = new EProblem[]{
                EProblem.GOOGLE_MISSING,
                EProblem.GOOGLE_OFF,

                EProblem.HTTP_CONN_TIMEOUT,
                EProblem.SERV_INTERNAL_ERR,
                EProblem.HTTP_SERV_NOT_FOUND,

                EProblem.NETWORK_LONG_OFF,
                EProblem.ORDER_ON_TRACKING_OFF,

                EProblem.PERMISSION_LOC_OFF,
                EProblem.PERMISSION_NET_OFF,
                EProblem.PERMISSION_SMS_OFF,
                EProblem.PERMISSION_FILES_OFF,
                EProblem.PERMISSION_CAMERA_OFF,

                EProblem.PASSWORD_MISSING,
                EProblem.PHONE_MISSING,
                EProblem.RODO_DENIED,

                EProblem.SERV_ACTIVATE_WINDOW_EXPIRED,
                EProblem.SERV_PASSWORD_REJECT,
                EProblem.SERV_PHONE_UNKNOWN_TO_SERVER,
                EProblem.GSM_SIGNAL_LOST,

                EProblem.GPS_OFF,
                EProblem.SWITCH_TO_GPS,
                EProblem.TRACKING_OFF
        };
        for (EProblem eProblem : problems)
            failOnProblem(eProblem, false);

        problemArr.clear();
    }

    private boolean equalProblemArr(@Nullable ProblemArr a, @Nullable ProblemArr b) {
        if (a == null && b == null)
            return true;
        if (a == null || b == null)
            return false;
        return a.containsAll(b) && b.containsAll(a);
    }

    private void createProblem(ProblemArr problemArr, EProblem problem) {
        failOnProblem(problem, true);
        problemArr.add(problem);
    }
}