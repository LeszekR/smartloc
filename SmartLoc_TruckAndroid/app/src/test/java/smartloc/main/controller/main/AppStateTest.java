package smartloc.main.controller.main;

import android.app.Activity;
import android.content.Context;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import com.google.android.gms.common.GoogleApiAvailability;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowNetworkInfo;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;

import smartloc.exceptions.MException;
import smartloc.features.geofencing.model.GeofStorage;
import smartloc.features.messages.model.MessagesStorage;
import smartloc.features.messages.view.ActvMessages;
import smartloc.features.messages.view.ActvMessagesQuick;
import smartloc.features.orders.model.OrdersStorage;
import smartloc.features.orders.view.ActvOrdersAll;
import smartloc.features.tracking.model.LocStorage;
import smartloc.globals.configuration.Config;
import smartloc.globals.utils.UtilsTime;
import smartloc.globals.utils.VisibilityChecker;
import smartloc.main.controller.requirements.Permissions;
import smartloc.main.model.MainStorage;
import smartloc.main.model.ReqsStorage;
import smartloc.main.view.ActvMain;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.ESendNowMode;
import smartloc.netGsmComm.model.SendStorage;
import smartloc.netGsmComm.model.packet.EPacketToServer;
import smartloc.netGsmComm.model.packet.PacketToServer;
import smartloc.unitTestTools.EUnitTestException;
import smartloc.utils.debugTools.DebugSettings;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class AppStateTest {

    private final String TAG = getClass().getSimpleName();

    // source
    // https://github.com/robolectric/robolectric/blob/master/robolectric/src/test/java/org/robolectric/shadows/ShadowConnectivityManagerTest.java

    private LocationManager locationManager = (LocationManager) getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
    private TelephonyManager telephonyManager = (TelephonyManager) getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE);
    private WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    private ConnectivityManager connectivityManager = (ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
    private ShadowNetworkInfo shadowOfActiveNetworkInfo = shadowOf(connectivityManager.getActiveNetworkInfo());
    private GoogleApiAvailability googleApiAvailability = spy(GoogleApiAvailability.getInstance());

    private Main main = (Main) getApplicationContext();
    private Config config = new Config();
    private UtilsTime utilsTime = new UtilsTime();

    private MainStorage mainStorage;
    private ReqsStorage reqsStorage;
    private LocStorage locStorage;
    private SendStorage sendStorage;
    private MessagesStorage messagesStorage;
    private OrdersStorage ordersStorage;
    private GeofStorage geofStorage;

    @Mock private Permissions permissions;
    private VisibilityChecker visibilityChecker;
    @Mock private DebugSettings debugSettings;

    private AppState appState;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        mainStorage = spy(new MainStorage(main));
        reqsStorage = spy(new ReqsStorage(main));
        locStorage = spy(new LocStorage(main));
        sendStorage = spy(new SendStorage(main));
        messagesStorage = spy(new MessagesStorage(main));
        ordersStorage = spy(new OrdersStorage(main));
        geofStorage = spy(new GeofStorage(main));

        visibilityChecker = new VisibilityChecker();

        appState = new AppState(
                telephonyManager, locationManager, wifiManager, connectivityManager, googleApiAvailability,
                main, config, utilsTime,
                mainStorage, reqsStorage, locStorage, sendStorage, messagesStorage, ordersStorage, geofStorage,
                permissions, visibilityChecker, debugSettings);    }

    @After
    public void tearDown() throws Exception {
    }

    // =============================================================================================
    @Test
    public void a00_getActiveNetworkInfo_shouldInitializeItself() {
        assertNotNull(connectivityManager.getActiveNetworkInfo());
    }

    /**
     * REQUIREMENTS
     */
    // =============================================================================================
    @Test
    public void a02_checkForServer() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void a04_checkForTracking() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void a04_checkForSending() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void a06_checkForAuth() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void a08_checkForCamera() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * SHOULD SHOW DIALOG
     */
    // =============================================================================================
    @Test
    public void c02_shouldShowDialog() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * FIREBASE AUTHENTICATION STATUS
     */
    // =============================================================================================
    @Test
    public void c06_isAuthStatusShowing() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * SERVER STATUS
     */
    // =============================================================================================
    @Test
    public void e02_isServerLongOut() {
        reqsStorage.setTimeServerLost(null);
        assertFalse(appState.isServerLongOut());

        reqsStorage.setTimeServerLost(utilsTime.nowMillis());
        assertFalse(appState.isServerLongOut());

        reqsStorage.setTimeServerLost(utilsTime.nowMillis() - config.SERVER_LOST_LONG_MS - 1);
        assertTrue(appState.isServerLongOut());
    }

    @Test
    public void e04_getServerStatus() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * WHAT IS VISIBLE ON TOP
     */
    // =============================================================================================
    @Test
    public void g02_isAppVisible() {
        ActvMain activity_1 = new ActvMain();
        ActvOrdersAll activity_2 = new ActvOrdersAll();
        ActvMessages activity_3 = new ActvMessages();

        // app not visible
        assertFalse(appState.isAppVisible());

        // FIRST Activity => STARTED
        visibilityChecker.startVisibility(activity_1);
        assertTrue(appState.isAppVisible());

        // SECOND Activity => STARTED
        visibilityChecker.startVisibility(activity_2);
        assertTrue(appState.isAppVisible());

        // FIRST Activity <= STOPPED
        visibilityChecker.stopVisibility(activity_1);
        assertTrue(appState.isAppVisible());

        // THIRD Activity => STARTED
        visibilityChecker.startVisibility(activity_3);
        assertTrue(appState.isAppVisible());

        // SECOND Activity <= STOPPED
        visibilityChecker.stopVisibility(activity_2);
        assertTrue(appState.isAppVisible());

        // THIRD Activity <= STOPPED
        // App NOT visible
        visibilityChecker.stopVisibility(activity_3);
        assertFalse(appState.isAppVisible());
    }

    private void testActivityVisibility(Activity otherActivity, Activity activityTested, Callable<Boolean> testMethod) {
        try {
            // ActivityMessages not visible
            assertFalse(testMethod.call());

            // Other Activity => STARTED
            visibilityChecker.startVisibility(otherActivity);
            assertFalse(testMethod.call());

            // Messages Activity <= STARTED
            visibilityChecker.stopVisibility(otherActivity);
            visibilityChecker.startVisibility(activityTested);
            assertTrue(testMethod.call());

            // Messages Activity <= STOPPED
            visibilityChecker.startVisibility(otherActivity);
            visibilityChecker.stopVisibility(activityTested);
            assertFalse(testMethod.call());

            // Messages Activity <= STOPPED
            visibilityChecker.stopVisibility(otherActivity);
            assertFalse(testMethod.call());
        } catch (Exception e) {
            fail();
        }
    }

    @Test
    public void g04_isMsgsVisible() {
        testActivityVisibility(new ActvMain(), new ActvMessages(), appState::isMsgsVisible);
    }

    @Test
    public void g06_isQuickMsgsVisible() {
        testActivityVisibility(new ActvMain(), new ActvMessagesQuick(), appState::isQuickMsgsVisible);
    }

    @Test
    public void g08_isMainActvVisible() {
        testActivityVisibility(new ActvMessages(), new ActvMain(), appState::isMainActvVisible);
    }

    @Test
    public void g10_isCurrentOrderVisible() {
        // TODO add check for id of the visible order - for now only temporarily it is NOT checked
//        testActivityVisibility(new ActvMain(), new ActvOrderCurrent(), appState::isCurrentOrderVisible);
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void g12_isAllOrdersVisible() {
        testActivityVisibility(new ActvMain(), new ActvOrdersAll(), appState::isAllOrdersVisible);
    }

    @Test
    public void g24_isWholeOrdVisible() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void g32_hasStatusIcon() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void g42_hasNotification() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * MESSAGES
     */
    // =============================================================================================
    @Test
    public void h02_hasNewMsg() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * ORDERS
     */
    // =============================================================================================
    @Test
    public void i02_hasNewOrder() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void i04_isOrderUnderWay() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void i06_hasOrdBeenRead() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * GEOFENCING
     */
    // =============================================================================================
    @Test
    public void j02_hasGeofencAny() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void j04_hasGeofencPoint() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * TRACKING
     */
    // =============================================================================================
    @Test
    public void k02_isGpsOn() {
        // TODO use shadow
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void k04_isTrackingOn() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void k06_isFastTracking() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void k08_hasFreshLocationRequest() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * CONNECTIVITY
     */
    // =============================================================================================
    @Test
    public void l02_isWifiOn() {
        // TODO use shadow
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void l04_hasWifiSignal() {
        // TODO use shadow
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void l06_isGsmDataOn() {
        // TODO use shadow
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void l08_hasGsmSignal() {
        // TODO use shadow
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void l10_isNetAvailable() {
        // TODO use shadow in source methods - then implement this test
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void l12_isRoamingEnabled() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void l14_isNetworkConnected() {
        // TODO use shadow
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void l16_hasSentPasswordRequest() {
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
     * DIALOG'S REQUIREMENTS
     */
    // =============================================================================================
    @Test
    public void m02_shouldShowReminder() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * PACKETS
     */
    // =============================================================================================
    @Test
    public void n02_hasPacketsToSend() {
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
    public void n04_shouldSendNowAll() {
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
    @Test
    public void o02_apstHasPermission() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void o04_isDontAskAgain() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void o06_anyDontAskAgain() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void o08_isRodoAccepted() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void o10_isGoogleInstalled() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void o12_isGoogleOn() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void o14_hasPhoneNo() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void o16_hasFirebase() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }

    @Test
    public void o18_hasPassword() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }


    /**
     * MAIN-LOOP CHECK-REQUIREMENTS INTERVAL
     */
    // =============================================================================================
    @Test
    public void po2_isCheckReqsFast() {
        throw MException.get(EUnitTestException.UNIMPLEMENTED_TEST, TAG);
    }
}