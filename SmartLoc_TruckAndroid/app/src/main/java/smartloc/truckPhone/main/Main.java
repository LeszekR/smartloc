package smartloc.truckPhone.main;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.os.Handler;

import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import java.net.HttpURLConnection;

import smartloc.truckPhone.communication.sendReceive.sendReceive.Sender;
import smartloc.truckPhone.config.Config;
import smartloc.truckPhone.tracking.LocationReadSave;
import smartloc.truckPhone.utils.AuthenticationChecker;
import smartloc.truckPhone.communication.sendReceive.sendReceive.Receiver;
import smartloc.truckPhone.communication.sendReceive.sendReceive.Scheduler;
import smartloc.truckPhone.communication.sendReceive.rawNetwork.LastNetworkRequestStatus;
import smartloc.truckPhone.dialogs.NetworkErrorDialog;
import smartloc.truckPhone.dialogs.PhoneNumberDialog;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.tracking.LocationTracker;
import smartloc.truckPhone.tracking.TrackingAutoActivator;
import smartloc.truckPhone.tracking.TrackingOnOff;
import smartloc.truckPhone.utils.debugTools.DebugSettings;
import smartloc.truckPhone.utils.GlobalJavascriptInterface;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Permissions;
import smartloc.truckPhone.utils.Util;


//==================================================================================================
public class Main extends Application {

    private static final String LOG_TAG = "Main";

    //Constants
    // TODO przenieść ustawianie UPDADE_DELTA_MS do pliku konfiguracyjnego
    //public static final int UPDATE_INTERVAL_MS = 100;

    //Instance
    private static Main instance;

    //Data
    private Sender sender = new Sender();
    private Scheduler scheduler = new Scheduler();
    private Receiver receiver = new Receiver();
    private GlobalJavascriptInterface javascriptInterface = new GlobalJavascriptInterface();
    private AuthenticationChecker authenticationChecker = new AuthenticationChecker();
    private TrackingAutoActivator trackingAutoActivator = new TrackingAutoActivator();
    private LocationReadSave locationRecorder = new LocationReadSave();
    private boolean permissionsGranted = false;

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

        if (lastNetworkRequestStatus != null
                && lastNetworkRequestStatus.getStatusCode() != HttpURLConnection.HTTP_OK) {

            int statusCode = lastNetworkRequestStatus.getStatusCode();

            // if it's HTTP_UNAUTHORIZED, then show the dialog only if the password we used
            // is the same we have now (it could change in the meantime)
            boolean unauthorized = statusCode != HttpURLConnection.HTTP_UNAUTHORIZED;

            String persistentPassword = persistentData.getPassword();
            String lastUsedPassword = lastNetworkRequestStatus.getUsedPassword();
            boolean samePassword = Util.stringsSame(persistentPassword, lastUsedPassword);

            if (unauthorized || samePassword) {

                // set password to null because it's invalid
                persistentData.setPassword(null);

                AlertDialog networkErrorDialog = NetworkErrorDialog.newInstance(
                        activity,
                        statusCode,
                        lastNetworkRequestStatus.getResponse());

                networkErrorDialog.show();
            }

            persistentData.setLastNetworkRequestStatus(null); // Assume now everything will be OK
        }
    }


    // PRIVATE
    //==============================================================================================
    private void init() {

        // instantiate late-created components
        persistentData = new PersistentData();
        locationTracker = new LocationTracker(this);

        // debug init
        DebugSettings.doDebugInit();

        MyLog.v(LOG_TAG, "Initializing.");

        // init everything that depends on google play services
        tryInitEverythingWhichDependsOnGooglePlayServices();


        // Start the loop of regular sending data, requests, turning on activities, etc.
        // - everything that will be done in regular intervals, set in time-interval variables
        // associated with each of corresponding activities.
        startUpdateTimerLoop();
    }

    //----------------------------------------------------------------------------------------------
    private void checkLateInit(Activity activity) {

        if (lateInitDone)
            return;

        lateInitDone = true;

        MyLog.v(LOG_TAG, "Late init.");

        // check permissions
        Permissions.checkPermissions(activity);


        //TODO: create dialog
        // show first-run dialog
        if (persistentData.isFirstRun())
            persistentData.setFirstRun(false);


        // debug late init
        DebugSettings.doDebugLateInit();
    }

    //----------------------------------------------------------------------------------------------
    /**
     * <p>
     * Starts timer which will regularly try to send all pending requests and turn on all switched
     * off activities  - by calling <code>triggerUpdateOfEverything()</code> on the controllers of those.
     * Each controller checks first if the time for its job has come by comparing present system
     * time with its internal counter (based on its variable which sets the job repetition interval).
     * <p>
     * The timer's interval is short and set in variable: <code>Main.UPDATE_INTERVAL_MS</code>.
     * The controllers' intervals can be longer and then their jobs will be triggered only on those
     * runs of this timer, on which their internal counters instruct to do so.
     */
    private void startUpdateTimerLoop() {

        final Handler updateHandler = new Handler();

        updateHandler.postDelayed(new Runnable() {


            // MAIN LOOP OF THE APPLICATION
            // *********************************************
            public void run() {
                try {
                    triggerUpdateOfEverything();
                }
                catch (Exception e) {
                    MyLog.e(LOG_TAG, "Unhandled exception in triggerUpdateOfEverything(): " + Util.exceptionToString(e));
                }
                finally {
                    updateHandler.postDelayed(this, Config.UPDATE_INTERVAL_MS);
                }
            }
            // *********************************************


        }, Config.UPDATE_INTERVAL_MS);
    }

    //----------------------------------------------------------------------------------------------
    /**
     * <p>
     * Tries to send all pending requests, do all periodically repeated jobs and turn on all
     * switched off activities - by calling <code>udate()</code> on the controllers of those.
     * Each controller checks first if the time for its job has come by comparing present system time
     * with its internal counter (based on its variable which sets the job repetition interval).
     * <p>
     * It is triggered by timer activated in <code>Main.init()</code>. The timer loops itself into
     * regular call to <code>Main.triggerUpdateOfEverything()</code> here. The timer's interval is set in variable:
     * <code>Main.UPDATE_INTERVAL_MS</code>.
     */
    private void triggerUpdateOfEverything() {


        // The app must be granted all required permissions. Otherwise its operation is useless.
        if (!permissionsGranted)
            return;

        // start tracker of the geographic position of the telephone - it will  record positions
        // if the user clicks "start tracking", until the user clicks "stop tracking"
        if (!locationTracker.isRunning())
            locationTracker.start();

        /*
         * Mechanizm rejestrowania pozycji:
         * 1. metoda Main.init()-> LocationTracker.start() uruchamia
         * serwis Android, który wywołuje callback LocationTrackerProvider.onLocationChanged()
         * 2. ten callback wykonuje czynności gdy upłynie wymagany okres od ostatniego odczytu pozycji
         * oraz zmiana pozycji przekroczy próg zadeklarowany w Cofig.java:
         * - zapamiętuje najnowszą odczytana pozycję
         * - wywołuje LocationReadSave_receiver.saveCurrentLocation() - zapisuje odczytaną
         * pozycję w schedulerze aby została później wysłana
         * 3. pozycja zapamiętana w ten sposób
         * - w LocationTrackerProviider'ze - jest odczytywana przez inne metody, które
         * potrzebują dostać aktualną pozycję - np metoda wysyłająca wiadomość, pobiera tu pozycję
         * - w scheduler'ze - jest umieszczana w array z pozycjami i innymi wiadomościami do wysłania
         * (Packet'ami) a następnie wysyłana do serwera przez sender.update()
        */
        if (locationTracker.isRunning())
            locationRecorder.update();

        // Checks if the period of tracking  to remain inactive has passed (period chosen by the user),
        // if yes - activates tracking.
        trackingAutoActivator.update();

        // Checks if we have server-access password; if not - requests a new one from the server.
        // First however checks if enough time passed from the last try.
        authenticationChecker.update();

        // If there are any packets waiting for sending in PresistentData - tries to send them all.
        // First however checks if enough time passed from the last try.
        sender.update();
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


    //GETTERS
    //==============================================================================================
    public static Main getInstance() {
        return instance;
    }
    public PersistentData getPersistentData() {
        return persistentData;
    }
    public Scheduler getScheduler() {
        return scheduler;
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
    public TrackingAutoActivator getTrackingAutoActivator() {
        return trackingAutoActivator;
    }


    // SETTERS
    //==============================================================================================
    public void setPermissionsGranted(boolean permissionsGranted) {
        this.permissionsGranted = permissionsGranted;
    }
}
