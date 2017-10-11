package smartloc.driver.main;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.os.Handler;

import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import java.net.HttpURLConnection;

import smartloc.driver.communication.sendReceive.sendReceive.Sender;
import smartloc.driver.utils.AuthenticationChecker;
import smartloc.driver.communication.sendReceive.sendReceive.Receiver;
import smartloc.driver.communication.sendReceive.sendReceive.Scheduler;
import smartloc.driver.communication.sendReceive.rawNetwork.LastNetworkRequestStatus;
import smartloc.driver.dialogs.NetworkErrorDialog;
import smartloc.driver.dialogs.PhoneNumberDialog;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.tracking.trackingTools.LocationTracker;
import smartloc.driver.tracking.trackingTools.TrackingAutoActivator;
import smartloc.driver.tracking.trackingTools.TrackingOnOff;
import smartloc.driver.utils.DebugSettings;
import smartloc.driver.utils.GlobalJavascriptInterface;
import smartloc.driver.utils.MyLog;
import smartloc.driver.utils.Permissions;
import smartloc.driver.utils.Util;


//==================================================================================================
public class Main extends Application {

    private static final String LOG_TAG = "Main";

    //Constants
    // TODO przenieść ustawianie UPDADE_DELTA_MS do pliku konfiguracyjnego
    public static final int UPDATE_DELTA_MS = 100;

    //Instance
    private static Main instance;

    //Data
    private Sender sender = new Sender();
    private Scheduler scheduler = new Scheduler();
    private Receiver receiver = new Receiver();
    private GlobalJavascriptInterface javascriptInterface = new GlobalJavascriptInterface();
    private AuthenticationChecker authenticationChecker = new AuthenticationChecker();
    private TrackingAutoActivator trackingAutoActivator = new TrackingAutoActivator();

    // late-created
    private boolean lateInitDone;
    private PersistentData persistentData;
    private LocationTracker locationTracker;


    // APP START
    //==============================================================================================
    @Override
    public void onCreate() {

        super.onCreate();

        instance = this;
        init();

        MyLog.i(LOG_TAG, "Application instance created.");
    }


    //----------------------------------------------------------------------------------------------
    private void init() {

        // instantiate late-created components
        persistentData = new PersistentData();

        // debug init
        DebugSettings.doDebugInit();

        MyLog.v(LOG_TAG, "Initializing.");

        locationTracker = new LocationTracker(this);
        locationTracker.start();


        // init everything which depends on google play services
        tryInitEverythingWhichDependsOnGooglePlayServices();

        // set update timer
        final Handler updateHandler = new Handler();
        updateHandler.postDelayed(new Runnable() {
            public void run() {
                try {
                    update();
                }
                catch (Exception e) {
                    MyLog.e(LOG_TAG, "Unhandled exception in update(): " + Util.exceptionToString(e));
                }
                finally {
                    updateHandler.postDelayed(this, UPDATE_DELTA_MS);
                }
            }
        }, UPDATE_DELTA_MS);
    }


    // PUBLIC
    //==============================================================================================
    public void onActivityCreated(Activity activity) {

        checkLateInit(activity);

        // make sure that the tracking status is correct
        if (persistentData.isTrackingEnabled())
            TrackingOnOff.startTracking();
        else
            TrackingOnOff.stopTracking();

        // ask user to turn on gps
        Util.askToTurnOnGpsIfShould(activity);
    }

    //----------------------------------------------------------------------------------------------
    public void onActivityResumed(Activity activity) {
        // ensure google play services available
        ensureGooglePlayServicesAvailable(activity);

        // show phone number dialog
        if (Util.getPhoneNumber() == null) {
            AlertDialog phoneNumberDialog = PhoneNumberDialog.newInstance(activity);
            phoneNumberDialog.show();
        }

        // show network error dialog
        LastNetworkRequestStatus lastNetworkRequestStatus = persistentData.getLastNetworkRequestStatus();
        if (lastNetworkRequestStatus != null && lastNetworkRequestStatus.getStatusCode() != HttpURLConnection.HTTP_OK) {
            int statusCode = lastNetworkRequestStatus.getStatusCode();

            // if it's HTTP_UNAUTHORIZED, then show the dialog only if the password we used is the same we have now (it could change in the meantime)
            if (statusCode != HttpURLConnection.HTTP_UNAUTHORIZED
                    || Util.stringsSame(persistentData.getPassword(), lastNetworkRequestStatus.getUsedPassword())) {
                // set password to null because it's invalid
                persistentData.setPassword(null);

                AlertDialog networkErrorDialog = NetworkErrorDialog.newInstance(activity,
                        statusCode,
                        lastNetworkRequestStatus.getResponse());

                networkErrorDialog.show();
            }

            persistentData.setLastNetworkRequestStatus(null); // Assume now everything will be OK
        }
    }


    // PRIVATE
    //==============================================================================================
    private void checkLateInit(Activity activity) {

        if (lateInitDone)
            return;

        lateInitDone = true;

        MyLog.v(LOG_TAG, "Late init.");

        // check permissions
        Permissions.checkPermissions(activity);

        // init MonitorLocations_service (position tracking)
//        Intent intent = new Intent(activity, MonitorLocations_service.class);
//        startService(intent);

        // show first-run dialog
        if (persistentData.isFirstRun()) {
            //TODO: create dialog
            persistentData.setFirstRun(false);
        }

        // debug late init
        DebugSettings.doDebugLateInit();
    }

    //----------------------------------------------------------------------------------------------
    private void update() {

        authenticationChecker.update();
//        scheduler.update();
        sender.update();
        trackingAutoActivator.update();
    }

    //----------------------------------------------------------------------------------------------
    private void ensureGooglePlayServicesAvailable(Activity activity) {

        if (Util.isGooglePlayServicesAvailable())
            return;

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();

        googleApiAvailability.makeGooglePlayServicesAvailable(activity)
                             .addOnCompleteListener(new OnCompleteListener<Void>() {
                                 @Override
                                 public void onComplete(Task<Void> task) {

                                     if (task.isSuccessful())
                                         tryInitEverythingWhichDependsOnGooglePlayServices();
                                     else
                                         Util.exit();
                                 }
                             });
    }

    //----------------------------------------------------------------------------------------------
    private void tryInitEverythingWhichDependsOnGooglePlayServices() {

        if (!Util.isGooglePlayServicesAvailable())
            return;

        // init firebase
        FirebaseMessaging.getInstance().subscribeToTopic("deliveries");
    }


    //Getters
    //==============================================================================================
    public static Main getInstance() {
        return instance;
    }
    public PersistentData getPersistentData() {
        return persistentData;
    }
    public Scheduler getScheduler() {return scheduler;}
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
    public TrackingAutoActivator getTrackingAutoActivator() {
        return trackingAutoActivator;
    }
}
