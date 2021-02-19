package smartloc.main.controller.main;

import android.content.Context;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.shadows.ShadowNetworkInfo;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import smartloc.features.geofencing.model.GeofStorage;
import smartloc.features.messages.model.MessagesStorage;
import smartloc.features.orders.model.OrdersStorage;
import smartloc.features.tracking.model.LocStorage;
import smartloc.globals.configuration.Config;
import smartloc.globals.utils.UtilsTime;
import smartloc.globals.utils.VisibilityChecker;
import smartloc.main.controller.requirements.Permissions;
import smartloc.main.model.MainStorage;
import smartloc.main.model.ReqsStorage;
import smartloc.netGsmComm.model.SendStorage;
import smartloc.utils.debugTools.DebugSettings;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.robolectric.Shadows.shadowOf;

@RunWith(AndroidJUnit4.class)
public class AppStateTest {

    private final String TAG = getClass().getSimpleName();

    // source
    // https://github.com/robolectric/robolectric/blob/master/robolectric/src/test/java/org/robolectric/shadows/ShadowConnectivityManagerTest.java

    private LocationManager locationManager = (LocationManager) getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
    private TelephonyManager telephonyManager = (TelephonyManager) getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE);
    private WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    private ConnectivityManager connectivityManager = (ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
    private ShadowNetworkInfo shadowOfActiveNetworkInfo = shadowOf(connectivityManager.getActiveNetworkInfo());

    private Main main;
    private Config config;
    private UtilsTime utilsTime;

    private MainStorage mainStorage;
    private ReqsStorage reqsStorage;
    private LocStorage locStorage;
    private SendStorage sendStorage;
    private MessagesStorage messagesStorage;
    private OrdersStorage ordersStorage;
    private GeofStorage geofStorage;

    private Permissions permissions;
    private VisibilityChecker visibilityChecker;
    private DebugSettings debugSettings;

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void getActiveNetworkInfo_shouldInitializeItself() {
//        assertThat(connectivityManager.getActiveNetworkInfo()).isNotNull();
    }

    @Test
    public void checkForServer() {
    }

    @Test
    public void checkForTracking() {
    }

    @Test
    public void checkForSending() {
    }

    @Test
    public void checkForAuth() {
    }

    @Test
    public void checkForCamera() {
    }

    @Test
    public void shouldShowDialog() {
    }

    @Test
    public void isAuthStatusShowing() {
    }

    @Test
    public void isServerLongOut() {
    }

    @Test
    public void getServerStatus() {
    }

    @Test
    public void isAppVisible() {
    }

    @Test
    public void isMsgsVisible() {
    }

    @Test
    public void isQuickMsgsVisible() {
    }

    @Test
    public void isMainActvVisible() {
    }

    @Test
    public void isCurrentOrderVisible() {
    }

    @Test
    public void isAllOrdersVisible() {
    }

    @Test
    public void isWholeOrdVisible() {
    }

    @Test
    public void hasStatusIcon() {
    }

    @Test
    public void hasNotification() {
    }

    @Test
    public void hasNewMsg() {
    }

    @Test
    public void hasNewOrder() {
    }

    @Test
    public void isOrderUnderWay() {
    }

    @Test
    public void hasOrdBeenRead() {
    }

    @Test
    public void hasGeofencAny() {
    }

    @Test
    public void hasGeofencPoint() {
    }

    @Test
    public void isGpsOn() {
    }

    @Test
    public void isTrackingOn() {
    }

    @Test
    public void isFastTracking() {
    }

    @Test
    public void hasFreshLocationRequest() {
    }

    @Test
    public void isWifiOn() {
    }

    @Test
    public void hasWifiSignal() {
    }

    @Test
    public void isGsmDataOn() {
    }

    @Test
    public void hasGsmSignal() {
    }

    @Test
    public void isNetAvailable() {
    }

    @Test
    public void isRoamingEnabled() {
    }

    @Test
    public void isNetworkConnected() {
    }

    @Test
    public void hasSentPasswordRequest() {
    }

    @Test
    public void shouldShowReminder() {
    }

    @Test
    public void hasPacketsToSend() {
    }

    @Test
    public void shouldSendNowAll() {
    }

    @Test
    public void apstHasPermission() {
    }

    @Test
    public void isDontAskAgain() {
    }

    @Test
    public void anyDontAskAgain() {
    }

    @Test
    public void isRodoAccepted() {
    }

    @Test
    public void isGoogleInstalled() {
    }

    @Test
    public void isGoogleOn() {
    }

    @Test
    public void hasPhoneNo() {
    }

    @Test
    public void hasFirebase() {
    }

    @Test
    public void hasPassword() {
    }

    @Test
    public void isCheckReqsFast() {
    }
}