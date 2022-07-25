package smartloc.truckphone.main.controller.main;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import lombok.Getter;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.orders.model.OrdersStorage;
import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.dagger.DaggerAppGraph;
import smartloc.truckphone.globals.dagger.MainModule;
import smartloc.truckphone.globals.utils.GlobalJavascriptInterface;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.requirements.AuthenticationChecker;
import smartloc.truckphone.main.controller.requirements.Permissions;
import smartloc.truckphone.main.model.MainStorage;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.main.view.ExitActivity;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Receiver;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.testTools.DebugSettings;
import smartloc.truckphone.testTools.MyLog;

//import androidx.annotation.NonNull;


@Singleton
public class Main extends Application implements Application.ActivityLifecycleCallbacks {

    //Constants
    private static final String TAG = "=MainApplication=";
//    private static final String DIALOG_TAG = "notification_dialog_fragment";
//    private static final String SHARED_PREFERENCES_NAME = "smartloc.truckphone.storage";

    @Getter private static Main mainContext;


//    // TODO 9: make test of it!
//    /**
//     * <tt>Service</tt> of this <tt>Class</tt> will be automatically started by <tt>RestartBroadcastReceiver</tt>
//     * in case it receives one of OS-sent intents:
//     * <p>"android.intent.action.BOOT_COMPLETED"
//     * <p>"android.intent.action.QUICKBOOT_POWERON"
//     * <p>"android.intent.action.MY_PACKAGE_REPLACED"
//     */
//    public static final Class DEFAULT_SERVICE_CLASS = MainServiceLocal.class;
//
//    private static final Class serviceClass = MainServiceLocal.class;

    public AppGraph appGraph;

    @Inject protected Sender sender;
    @Inject protected Receiver receiver;
    @Inject protected GlobalJavascriptInterface javascriptInterface;
    @Inject protected AuthenticationChecker authenticationChecker;

    // late-created
    // .............................................................................................
    @Inject protected Config config;
    @Inject protected AppState appState;
    @Inject protected Permissions permissions;
    @Inject protected MainStorage mainStorage;
    @Inject protected ReqsStorage reqsStorage;
    @Inject protected SendStorage sendStorage;
    @Inject protected LocStorage locStorage;
    @Inject protected OrdersStorage ordersStorage;
    @Inject protected MessagesStorage messagesStorage;
    @Inject protected LocTracker locTracker;
    @Inject protected LocActivator locActivator;
    @Inject protected EventReport eventReport;
    @Inject protected Util util;
    @Inject protected UtilsTime utilsTime;
    @Inject protected DebugSettings debugSettings;
    @Inject protected Info info;
    @Inject protected VisibilityChecker visibilityChecker;


    // .............................................................................................
    private final boolean waitForUserPermissions = false;
    private boolean permissionsGranted;
    private final boolean waitForInput = false;

    // APP START
    //==============================================================================================
    @Inject
    public Main() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mainContext = this;
        appGraph = createAppGraph();
        appGraph.inject(this);

        // FOR TESTS ONLY - this changes originally set Main to mock created for tests
        // and since the mock has appGraph field empty after being built with real Main we also
        // must restore the appGraph field here
        mainContext = appGraph.main();
        mainContext.appGraph = appGraph;

        registerActivityLifecycleCallbacks(this);
        init();
        MyLog.i(TAG, "====>  Main.onCreate() APPLICATION INSTANCE CREATED");
    }


    protected AppGraph createAppGraph() {
        return DaggerAppGraph.builder()
                .mainModule(new MainModule(this))
                .build();
    }


    // ACTIVITY LIFE-CYCLE CALLBACKS
    //==============================================================================================
    public void onActivityCreated(@NonNull Activity activity, Bundle bundle) {
//        MyLog.d(TAG, "===> Main.onActivityCreated()");
//        waitPermisRodoPhoneGoogle();
    }

    public void onActivityStarted(@NotNull Activity activity) {
//        MyLog.d(TAG, "===> Main.onActivityStarted()");
    }

    public void onActivityResumed(@NotNull Activity activity) {

        visibilityChecker.startVisibility((FragmentActivity) activity);

        /* Triggers showing all pending dialogs on coming back from background.
         * This may be necessary if some dialogs have been scheduled while the app was in background
         * (like {@link Reminders}) or some dialogs did not make it to front from
         * {@link Dialogs#dialogQueue} in time before the app went to background and now need to
         * be shown as soon as the app comes back.
         */
//        MyLog.d(TAG, "+++> MAIN: BEFORE CALLING info.showRestoredDialog()");
        if (appState.isComingFromBackground() && info.noDialogOnTop()) {
//            MyLog.d(TAG, "+++> MAIN: ACTUALLY CALLING info.showRestoredDialog()");
            DebugSettings.NO_PROBLEMS = false;
            info.showRestoredDialog();
        }

        // TODO 9: do NOT remove, uncomment and refactor or remove while implementing new check-permissions-etc
        // Permissions, RODO, phone No and Google are checked regularly in Main.triggerUpdateOfEverything()
        // but in case an activity is resumed between that loop cycles here they are additionally
        // checked the moment the activity resumes.
        // Those two calls to waitPermisRodoPhoneGoogle() will not lock each other since
        // waitForPermissions and waitForInput prevent multi-calls to associated UI windows.
//        if (waitPermisRodoPhoneGoogle()) return;

        // TODO 9: do NOT remove, uncomment and refactor or remove while implementing new server-status monitor and presentation
//        showLastNetworkError(activity);
    }

    public void onActivityPaused(@NotNull Activity activity) {
        visibilityChecker.stopVisibility(activity);
//        setWaitForPermissions(false);
//        setWaitForInput(false);
    }

    @Override
    public void onActivityStopped(@NotNull Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(@NotNull Activity activity, Bundle bundle) {
        return;
    }

    @Override
    public void onActivityDestroyed(@NotNull Activity activity) {
        return;
    }


    // INIT
    //==============================================================================================
    /** Only <tt>protected</tt> for tests */
    protected void init() {

        // instantiate late-created components

        MyLog.v(TAG, "Initializing.");

        // Start loop of regular actions: sending data, sending requests, turning on
        // activityComponents, etc. - everything that will be done in regular intervals set in
        // time-interval variables associated with each of the corresponding activityComponents.
        appGraph.mainLoop().startTaskLoop(null);
    }

    // TODO 9: do NOT remove, uncomment and refactor or remove while implementing new server-status monitor and presentation
//    private void showLastNetworkError(Activity activity) {
//        LastNetworkRequestStatus lastNetworkRequestStatus = reqsStorage.getLastNetworkRequestStatus();
//
//        if (lastNetworkRequestStatus != null && lastNetworkRequestStatus.getStatusCode() != HttpURLConnection.HTTP_OK) {
//
//            int statusCode = lastNetworkRequestStatus.getStatusCode();
//
////            // if it's HTTP_UNAUTHORIZED, then show the dialog_window only if the password we used
////            // is the same we have now (it could change in the meantime)
////            boolean unauthorized = statusCode != HttpURLConnection.HTTP_UNAUTHORIZED;
////            boolean unauthorized = (statusCode == HttpURLConnection.HTTP_UNAUTHORIZED);
////
////            String persistentPassword = mainStorage.getPassword();
////            String lastUsedPassword = lastNetworkRequestStatus.getUsedPassword();
////            boolean samePassword = Util.stringsSame(persistentPassword, lastUsedPassword);
////
////            if (unauthorized || samePassword) {
////                // set password to null because it's invalid
////                mainStorage.setPassword(null);
//
//            info.showNetworkErrorDialog(statusCode, lastNetworkRequestStatus.getResponse());
//
//            //            }
//            reqsStorage.setLastNetworkRequestStatus(null); // Assume now everything will be =button_ok
//        }
//    }


    // MAIN LOOP OF THE APPLICATION
    //==============================================================================================

    /**
     * Starts timer which will regularly try to send all pending requests and turn on all switched
     * off activityComponents  - by calling <code>triggerUpdateOfEverything()</code> on the controllers of those.
     * Each controller checks first if the time for its job has come by comparing present system
     * time with its internal counter (based on its variable which sets the job repetition interval).
     * <br><br>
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
                } catch (Exception e) {
                    MyLog.e(TAG, "Unhandled exception in triggerUpdateOfEverything(): " + util.exceptionToString(e));
                } finally {
                    updateHandler.postDelayed(this, config.UPDATE_INTERVAL_MS);
                }
            }
            // *********************************************


        }, config.UPDATE_INTERVAL_MS);
    }

    /**
     * Tries to send all pending requests, do all periodically repeated jobs and turn on all
     * switched off activityComponents - by calling <code>update()</code> on the controllers of those.
     * Each controller checks first if the time for its job has come by comparing present system time
     * with its internal counter (based on its variable which sets the job repetition interval).
     * <br><br>
     * It is triggered by timer activated in <code>Main.init()</code>. The timer loops itself into
     * regular call to <code>Main.triggerUpdateOfEverything()</code> here. The timer's interval is set in variable:
     * <code>Main.UPDATE_INTERVAL_MS</code>.
     */
    private void triggerUpdateOfEverything() {

//        // Permisssions and locReceiverGps can be switched off by the user while SmartLoc is active but in background.
//        // Therefore they have to be checked regularly here, not only in BaseActivity.onResume().
//        // If the user switched any of them off - here they will be prompted to switch back on.
//        // (RODO, phone No and Google services can not but for the sake of code clarity they are
//        // checked together with permissions and locReceiverGps in one function. Resuliting verhead is negligible
//        // since only simple values have to be read from shared preferences to check those.)
//        if (waitPermisRodoPhoneGoogle())
//            return;

        // locTracker may be stopped if the user withdrew permissions.
        // If so - here it is started when the permissions are granted again.
        // Starts tracker of the geographic position of the telephone - it will  record positions
        // if the user clicks "startTracking tracking", until the user clicks "stopTracking tracking"
//        if (appState.isTrackingOn() && !locTracker.isRunning())
//            locTracker.start();

//        // GPS_LOCATOR tracking and recording of subsequent positions is described in javadoc
//        // for <code>LocTracker</code>.
//        if (locTracker.isRunning())
//            locationRecorder.update();

        // Checks if the period of tracking  to remain inactive has passed (period chosen by the user),
        // if yes - activates tracking.
//        locActivator.update();

        // In the absence of net this stops instrumented test classes from finish - the app tries
//        // Checks if we have server-access password; if not - requests a new one from the server.
//        // First however checks if enough time passed from the last try.
//        authenticationChecker.update();

//        // If there are any packets waiting for sending in MainStorage - tries to send them all.
//        // First however checks if enough time passed from the last try.
//        sender.update();
    }


    // PERMISSIONS, RODO, GPS_LOCATOR, GOOGLE
    //==============================================================================================
//    private boolean waitPermisRodoPhoneGoogle() {
//
//        BaseActivity activity = BaseActivity.getCurrentActivity();
//
//        // PERMISSIONS
//        // If Android hasn't killed all our activityComponents to reclaim resources - check permissions.
//        if (activity != null)
//            checkAndAskPermissions(activity);
//
//
//        // If all our activityComponents are dead or if permissions are still being checked in parallel thread
//        // we will assume the last state of permissions as valid for the time being.
//        // (checkAndAskPermissions() called above runs on separate thread.)
//        if (!permissionsGranted) {
//            locActivator.disableTracking();
//            return true;
//        }
//
//        // RODO
//        if (!appState.isRodoAccepted()) {
//            locActivator.disableTracking();
//            info.infAskRodo();
//            return true;
//        }
//
//        // CHECK IF GPS IS TURNED OFF
//        if (!appState.isGpsOn()) {
//            if (appState.isAppVisible())
//                info.askLocTrackerStart();
//            return true;
//        }
//
//        // PHONE NO
//        if (reqsStorage.getPhoneNo() == null) {
//            info.askPhone();
//            return true;
//        }
//
////        // PHONE GPS -> TRACKING
////        if (appState.isTrackingOn()) {
////            if (appState.isGpsOn())
//////            if (Main.getInstance().getLocTracker().isGpsOn())
////                locActivator.enableTracking();
////            else {
////                locActivator.disableTracking();
////                if (activity != null)
////                    Dialogs.askTurnOnGps(activity);
////            }
////        }
//
//        // In the absence of net this stops instrumented test classes from finish - the app tries
//        // for 1 min to get Firebase token
////        // FIREBASE
////        if (!appState.isGoogleOn())
////            provideGooglePlayServices(activity);
//
//
//        // All ok - do not wait any longer
//        return false;
//    }

    private void checkAndAskPermissions(Activity activity) {

        BaseActivity baseActivity = (BaseActivity) activity;
        permissionsGranted = permissions.hasAllPermissions();

        // PERMISSIONS accepted
        // .............................................................
        if (permissionsGranted) {
            baseActivity.setDontAskAgainChecked(false);
            reqsStorage.setFirstTimeAskingPermissions(true);
            return;
        }

        // PERMISSIONS have been reverted or not granted yet - make sure dialog is created just once
        // .............................................................
        if (waitForUserPermissions) return;

        // FIRST RUN and not all PERMISSIONS accepted
        // .............................................................
        if (reqsStorage.isFirstTimeAskingPermissions()) {
            reqsStorage.setFirstTimeAskingPermissions(false);
            permissions.grantPermissions(activity, permissions.getMissingPermissions());
        }

        // STILL not all PERMISSIONS accepted, asking for them is still allowed
        // .............................................................
        else if (!baseActivity.isDontAskAgainChecked())
            // TODO 9: this is only TEMPORARY MOCK! the params here must be set properly in MainLoop
            info.askPermissionsAll();
    }

    private void provideGooglePlayServices(Activity activity) {
        GoogleApiAvailability
                .getInstance()
                .makeGooglePlayServicesAvailable(activity)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NotNull Task<Void> task) {
                        if (task.isSuccessful())
                            tryInitEverythingWhichDependsOnGooglePlayServices();
                        else
                            exitWithLocationSave();
                    }
                });
    }

    private void tryInitEverythingWhichDependsOnGooglePlayServices() {

        if (!appState.isGoogleOn())
            return;

        // init firebase
        FirebaseMessaging.getInstance().subscribeToTopic("deliveries");
    }


    public void exitWithLocationSave() {
        eventReport.sendEventPosition(EEventReport.APP_STOP, true);

        // Give EventReport a chance to get location and report app-kill.
        // TODO 1: this is TEMP only! replace the handler with
        //  - MainLoop limitedRepsTask for releasing packets,
        //  - task with with 5 reps, 1s interval, successChecker waitingRoom - stops when packets
        //    are released
        //  - add dialog for the user that the app is closing - counting seconds possibly? to
        //    show it has not hanged
        // TODO 1: test the task!
        final int interval = (int) (config.INTERVAL_TRACKING_FAST);
        Handler handler = new Handler(Looper.myLooper());
        Runnable runnable = new Runnable() {
            int n = config.N_REPS_ADJUST_LOC_ACCURACY;
            @Override
            public void run() {
                if (n > 0 && locStorage.getPacketsWaitingForPosition().size() > 0) {
                    handler.postDelayed(this, interval);
                    n--;
                } else
                    exitNoLocationSave();
            }
        };
        handler.postDelayed(runnable, interval);
    }

    public void exitNoLocationSave() {
        // TODO 2: wait for Sender to try send and receive response from server - otherwise if
        //  packets are not delivered then they will NOT return to packets-to-send in storage and
        //  will be lost

        locActivator.disableTracking();

        // Clean up dialog queue and last seen dialog - they are kept in storage for the app to
        // restore them whey OS kills the app (or the user closes it from recent - what does not
        // work since the app will restart immediately). If the user really exits the app via
        // QuitSmartloc dialog - we want to clean up all dialogs pending in Dialogs.dialogQueue
        reqsStorage.setDialogQueue(null);
        reqsStorage.setDialogId(null);


//        activity.finish();
//        android.os.Process.killProcess(android.os.Process.myPid());
        //============= Added by Dominik on 05/07/2019 ==========================
        if (Build.VERSION.SDK_INT >= 21) {
            appState.getCurrActivity().finishAndRemoveTask();
//            activity.finishAndRemoveTask();
        } else if (Build.VERSION.SDK_INT >= 16) {
            appState.getCurrActivity().finishAffinity();
//            activity.finishAffinity();
        } else {
            ExitActivity.exit(appState.getCurrActivity());
//            ExitActivity.exit(activity);
        }
        //=======================================================================

        // TODO 9: - remove System.exit(1) ?
        System.exit(1);
    }
}