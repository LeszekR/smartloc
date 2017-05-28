package smartloc.driver;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Handler;
import android.util.Log;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.firebase.messaging.FirebaseMessaging;

import smartloc.driver.communication.Authentication;
import smartloc.driver.communication.Receiver;
import smartloc.driver.communication.Sender;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.tracking.LocationTracker;
import smartloc.driver.tracking.LocationTrackerImpl;
import smartloc.driver.tracking.MonitorService;

public class Main extends Application {
    //Constants
    public static final int UPDATE_DELTA_MS = 100;
    private static final String LOG_TAG = "Main";

    //Instance
    private static Main instance;

    //Data
    private boolean lateInitDone;
    private PersistentData persistentData;
    private Sender sender = new Sender();
    private Receiver receiver = new Receiver();
    private LocationTracker locationTracker;
    private GlobalJavascriptInterface javascriptInterface = new GlobalJavascriptInterface();

    //Getters
    public static Main getInstance() {
        return instance;
    }

    public PersistentData getPersistentData() {
        return persistentData;
    }

    public Sender getSender() {
        return sender;
    }

    public Receiver getReceiver() {
        return receiver;
    }

    public LocationTracker getLocationTracker() {
        return locationTracker;
    }

    public GlobalJavascriptInterface getJavascriptInterface() {
        return javascriptInterface;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        instance = this;
        init();

        Log.i(LOG_TAG, "Application instance created.");
    }

    private void init() {
        Log.v(LOG_TAG, "Initializing.");

        // instantiate late-created components
        persistentData = new PersistentData();
        locationTracker = new LocationTrackerImpl(getApplicationContext());
        locationTracker.start();

        // set update timer
        final Handler updateHandler = new Handler();
        updateHandler.postDelayed(new Runnable() {
            public void run() {
                try {
                    update();
                } catch (Exception e) {
                    Log.e(LOG_TAG, "Unhandled exception in update(): " + Util.exceptionToString(e));
                } finally {
                    updateHandler.postDelayed(this, UPDATE_DELTA_MS);
                }
            }
        }, UPDATE_DELTA_MS);
    }

    public void checkLateInit(Activity firstActivity) {
        if (lateInitDone)
            return;

        Log.v(LOG_TAG, "Late init.");

        // check permissions
        Permissions.checkPermissions(firstActivity);

        // ensure google api available
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        if (googleApiAvailability.isGooglePlayServicesAvailable(firstActivity) != ConnectionResult.SUCCESS)
            googleApiAvailability.makeGooglePlayServicesAvailable(firstActivity);

        // init firebase
        FirebaseMessaging.getInstance().subscribeToTopic("deliveries");
        Intent intent = new Intent(firstActivity, MonitorService.class);
        startService(intent);

        // show first-run dialog
        PersistentData data = Main.getInstance().getPersistentData();
        if (data.isFirstRun()) {
            //TODO: create dialog
            data.setFirstRun(false);
        }

        Authentication.checkPassword(data.getPassword());

        DebugSettings.doDebugInit();

        lateInitDone = true;
    }

    private void update() {
        sender.update();
    }
}
