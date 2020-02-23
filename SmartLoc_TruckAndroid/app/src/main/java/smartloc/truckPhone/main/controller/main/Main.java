package smartloc.truckPhone.main.controller.main;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;

import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import java.net.HttpURLConnection;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import lombok.Getter;
import lombok.Setter;
import smartloc.truckPhone.R;
import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.features.messages.view.ActvMessagesQuick;
import smartloc.truckPhone.features.orders.model.OrdersStorage;
import smartloc.truckPhone.features.orders.view.ActvOrderCurrent;
import smartloc.truckPhone.features.orders.view.ActvOrdersAll;
import smartloc.truckPhone.features.tracking.controller.LocActivator;
import smartloc.truckPhone.features.tracking.controller.LocReadSave;
import smartloc.truckPhone.features.tracking.controller.LocTracker;
import smartloc.truckPhone.features.tracking.controller.TrackingAutoActivator;
import smartloc.truckPhone.features.tracking.model.LocStorage;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgAskPhoneFrag;
import smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.DlgNotificationFragment;
import smartloc.truckPhone.dagger.AppGraph;
import smartloc.truckPhone.dagger.DaggerAppGraph;
import smartloc.truckPhone.dagger.MainModule;
import smartloc.truckPhone.main.controller.requirements.AuthenticationChecker;
import smartloc.truckPhone.main.controller.requirements.Permissions;
import smartloc.truckPhone.main.model.AppState;
import smartloc.truckPhone.main.model.MainStorage;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.main.view.ActvMain;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Receiver;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Sender;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.LastNetworkRequestStatus;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.utils.GlobalJavascriptInterface;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.DebugSettings;
import smartloc.truckPhone.utils.debugTools.MyLog;

//import androidx.annotation.NonNull;



//==================================================================================================
@Singleton
public class Main extends Application implements Application.ActivityLifecycleCallbacks {

    //Constants
    private static final String TAG = "=MainApplication=";
    private static final String DIALOG_TAG = "notification_dialog_fragment";
    private static final String SHARED_PREFERENCES_NAME = "smartloc.truckPhone";

    // Internal variables to track application and activity visibility
    private int activityReferences = 0;
    private boolean isActivityChangingConfiguration = false;
    private boolean isAppInForeground = false;
    private boolean isMainActivityForeground = false;
    private boolean isMessagesActivityForeground = false;
    private boolean isAllOrdersActivityForeground = false;
    private boolean isCurrentOrderActivityForeground = false;
    private boolean isQuickMessagesActivityForeground = false;

//    // TODO make test of it!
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
    @Inject protected TrackingAutoActivator trackingAutoActivator;
    @Inject protected LocReadSave locationRecorder;

    // late-created
    // .............................................................................................
    @Inject protected AppState appState;
    @Inject protected LocTracker locTracker;
    @Inject protected LocActivator locActivator;
    @Inject protected LocReadSave locReadSave;
    @Inject protected Util util;
    @Inject protected MainStorage mainStorage;
    @Inject protected ReqsStorage reqsStorage;
    @Inject protected SendStorage sendStorage;
    @Inject protected MessagesStorage messagesStorage;
    @Inject protected LocStorage locStorage;
    @Inject protected OrdersStorage ordersStorage;
    @Inject protected DebugSettings debugSettings;
    @Inject Dialogs dialogs;


    // .............................................................................................
    private boolean waitForUserPermissions = false;
    private boolean permissionsGranted;
    private boolean waitForInput = false;

    // TODO move everything related to dialogs to "dialogs" package
    private DlgNotificationFragment dialogFragment;
    private DlgAskPhoneFrag dlgAskPhoneFrag;




    // APP START
    //==============================================================================================
    @Inject
    public Main() {}

    private static Main instance;
    public static Main getInstance(){
        return instance;
    }

    // APP START
    //==============================================================================================
    @Override
    public void onCreate() {
        super.onCreate();
        DaggerAppGraph.builder().mainModule(new MainModule(this)).build().inject(this);

        // TODO remove when Dagger is introduced everywhere and Main.getInstance() is redundant
        instance = this;

        registerActivityLifecycleCallbacks(this);
        init();
        MyLog.i(TAG, "Application instance created.");
    }


    // ACTIVITY LIFE-CYCLE CALLBACKS
    //==============================================================================================
    public void onActivityCreated(@NonNull Activity activity, Bundle bundle) {
//        waitPermisRodoPhoneGoogle();
    }

    //----------------------------------------------------------------------------------------------
    public void onActivityStarted(Activity activity) {
        if (++activityReferences == 1 && !isActivityChangingConfiguration) {
            isAppInForeground = true;
        }

        if (activity instanceof ActvMain) {
            isMainActivityForeground = true;
        } else if (activity instanceof ActvMessages) {
            isMessagesActivityForeground = true;
        } else if (activity instanceof ActvOrdersAll) {
            isAllOrdersActivityForeground = true;
        } else if (activity instanceof ActvOrderCurrent) {
            isCurrentOrderActivityForeground = true;
        } else if (activity instanceof ActvMessagesQuick) {
            isQuickMessagesActivityForeground = true;
//>>>>>>> development
        }
    }

    //----------------------------------------------------------------------------------------------
    public void onActivityResumed(Activity activity) {

        // Permissions, RODO, phone No and Google are checked regularly in Main.triggerUpdateOfEverything()
        // but in case an activity is resumed between that loop cycles here they are additionally
        // checked the moment the activity resumes.
        // Those two calls to waitPermisRodoPhoneGoogle() will not lock each other since
        // waitForPermissions and waitForInput prevent multi-calls to associated UI windows.
        if (waitPermisRodoPhoneGoogle()) return;

        showLastNetworkError(activity);
    }

    //----------------------------------------------------------------------------------------------
    public void onActivityPaused(Activity activity) {
        if (dialogFragment != null) {
            dialogFragment.dismiss();
            dialogFragment = null;
        }
        if (dlgAskPhoneFrag != null) {
            dlgAskPhoneFrag.dismiss();
            dlgAskPhoneFrag = null;
        }
//        setWaitForPermissions(false);
//        setWaitForInput(false);
    }

    // TODO Dominik - verify master-development merge choice
//<<<<<<< HEAD
//    public void onActivityStopped(Activity activity) {
//=======
    @Override
    public void onActivityStopped(Activity activity) {
        MyLog.i(TAG, "ACTIVITY STOPPED");
//>>>>>>> development
        isActivityChangingConfiguration = activity.isChangingConfigurations();

        if (!isActivityChangingConfiguration) {
            if (--activityReferences == 0) {
                isAppInForeground = false;
            }

            // TODO Dominik - verify master-development merge choice
//<<<<<<< HEAD
//            if (activity instanceof  ActvMain) {
//=======
            if (activity instanceof ActvMain) {
//>>>>>>> development
                isMainActivityForeground = false;
            } else if (activity instanceof ActvMessages) {
                isMessagesActivityForeground = false;
            } else if (activity instanceof ActvOrdersAll) {
                isAllOrdersActivityForeground = false;
            } else if (activity instanceof ActvOrderCurrent) {
                isCurrentOrderActivityForeground = false;
            } else if (activity instanceof ActvMessagesQuick) {
                isQuickMessagesActivityForeground = false;
            }
        }
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
        return;
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        return;
    }

    // INIT
    //==============================================================================================
    private void init() {

        // instantiate late-created components
        sharedPrefs = getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);

//        mainStorage = new MainStorage(sharedPrefs);
//        messagesStorage = new StorageMsgs(sharedPrefs);
//        ordersStorage = new OrdersStorage(sharedPrefs);
//        locStorage = new LocStorage(sharedPrefs);
//        reqsStorage = new ReqsStorage(sharedPrefs);
//        sendStorage = new SendStorage(sharedPrefs);

//        appState = new appState();
//        locTracker = new LocTracker(this);

        // debug init
        debugSettings.doDebugInit();
        MyLog.v(TAG, "Initializing.");

        // Start the loop of regular sending data, requests, turning on activityComponents, etc.
        // - everything that will be done in regular intervals set in time-interval variables
        // associated with each of corresponding activityComponents.
        startUpdateTimerLoop();
    }

    //----------------------------------------------------------------------------------------------
    private void showLastNetworkError(Activity activity) {
        LastNetworkRequestStatus lastNetworkRequestStatus = reqsStorage.getLastNetworkRequestStatus();

        if (lastNetworkRequestStatus != null && lastNetworkRequestStatus.getStatusCode() != HttpURLConnection.HTTP_OK) {

            int statusCode = lastNetworkRequestStatus.getStatusCode();

//            // if it's HTTP_UNAUTHORIZED, then show the dialog_window only if the password we used
//            // is the same we have now (it could change in the meantime)
//            boolean unauthorized = statusCode != HttpURLConnection.HTTP_UNAUTHORIZED;
//            boolean unauthorized = (statusCode == HttpURLConnection.HTTP_UNAUTHORIZED);
//
//            String persistentPassword = mainStorage.getPassword();
//            String lastUsedPassword = lastNetworkRequestStatus.getUsedPassword();
//            boolean samePassword = Util.stringsSame(persistentPassword, lastUsedPassword);
//
//            if (unauthorized || samePassword) {
//                // set password to null because it's invalid
//                mainStorage.setPassword(null);

            DlgNotificationFragment networkErrorDialog = dialogs.createNetworkErrorDialog(
                    activity, statusCode, lastNetworkRequestStatus.getResponse());
            networkErrorDialog.setPositiveButtonListener(v -> networkErrorDialog.dismiss());
            networkErrorDialog.show(((BaseActivity) activity).getSupportFragmentManager(),
                    "NETWORK_ERROR_DIALOG");
//            }
            reqsStorage.setLastNetworkRequestStatus(null); // Assume now everything will be =button_ok
        }
    }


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
                    updateHandler.postDelayed(this, Config.UPDATE_INTERVAL_MS);
                }
            }
            // *********************************************


        }, Config.UPDATE_INTERVAL_MS);
    }

    //----------------------------------------------------------------------------------------------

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

//        // Permisssions and locProviderGps can be switched off by the user while SmartLoc is active but in background.
//        // Therefore they have to be checked regularly here, not only in BaseActivity.onResume().
//        // If the user switched any of them off - here they will be prompted to switch back on.
//        // (RODO, phone No and Google services can not but for the sake of code clarity they are
//        // checked together with permissions and locProviderGps in one function. Resuliting verhead is negligible
//        // since only simple values have to be read from shared preferences to check those.)
//        if (waitPermisRodoPhoneGoogle())
//            return;

        // locTracker may be stopped if the user withdrew permissions.
        // If so - here it is started when the permissions are granted again.
        // Starts tracker of the geographic position of the telephone - it will  record positions
        // if the user clicks "startTracking tracking", until the user clicks "stopTracking tracking"
        if (appState.isTrackingOn() && !locTracker.isRunning())
//            locTracker.start();

        // GPS_LOCATOR tracking and recording of subsequent positions is described in javadoc
        // for <code>LocTracker</code>.
        if (locTracker.isRunning())
            locationRecorder.update();

        // Checks if the period of tracking  to remain inactive has passed (period chosen by the user),
        // if yes - activates tracking.
        trackingAutoActivator.update();

        // Checks if we have server-access password; if not - requests a new one from the server.
        // First however checks if enough time passed from the last try.
        authenticationChecker.update();

        // If there are any packets waiting for sending in MainStorage - tries to send them all.
        // First however checks if enough time passed from the last try.
        sender.update();
    }


    // PERMISSIONS, RODO, GPS_LOCATOR, GOOGLE
    //==============================================================================================
    private boolean waitPermisRodoPhoneGoogle() {

        Activity activity = BaseActivity.getCurrentActivity();

        // PERMISSIONS
        // If Android hasn't killed all our activityComponents to reclaim resources - check permissions.
        if (activity != null)
            checkAndAskPermissions(activity);


        // If all our activityComponents are dead or if permissions are still being checked in parallel thread
        // we will assume the last state of permissions as valid for the time being.
        // (checkAndAskPermissions() called above runs on separate thread.)
        if (!permissionsGranted) {
            locActivator.disableTracking();
            return true;
        }

        // RODO
        if (!appState.isRodoAccepted()) {
            locActivator.disableTracking();
            if (activity != null)
                ((BaseActivity) activity).startRodoActivity();
            return true;
        }

        // PHONE NO
        if (reqsStorage.getPhoneNo() == null) {
            if (activity != null)
                askForPhoneNo((ActvMain) activity);
            return true;
        }

        // PHONE GPS -> TRACKING
        if (appState.isTrackingOn()) {
            if (appState.isGpsOn())
//            if (Main.getInstance().getLocTracker().isGpsOn())
                locActivator.enableTracking();
            else {
                locActivator.disableTracking();
                if (activity != null)
                    Dialogs.askTurnOnGps(activity);
            }
        }

        // FIREBASE
        if (!appState.isGooglePlayServicesAvailable())
            ensureGooglePlayServicesAvailable(activity);


        // All ok - do not wait any longer
        return false;
    }

    //----------------------------------------------------------------------------------------------
    private void checkAndAskPermissions(Activity activity) {

        BaseActivity baseActivity = (BaseActivity) activity;
        permissionsGranted = Permissions.checkIfAllPermissionsAreGranted(activity);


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
        if (reqsStorage.isFirsTimeAskingPermissions()) {
            reqsStorage.setFirstTimeAskingPermissions(false);
            Permissions.grantPermissions(activity, Permissions.getUngrantedPermissions(activity));
        }

        // STILL not all PERMISSIONS accepted, asking for them is still allowed
        // .............................................................
        else if (!baseActivity.isDontAskAgainChecked()) {
            dialogFragment = DlgNotificationFragment.newInstance(
                    getResources().getString(R.string.permissions_explanation_dialog_title),
                    getResources().getString(R.string.permissions_explanation_dialog_message),
                    getResources().getString(R.string.button_quit_smartloc),
                    getResources().getString(R.string.permissions_explanation_dialog_positive_button_text)
            );
            dialogFragment.setPositiveButtonListener(v -> {
                Permissions.grantPermissions(activity, Permissions.getUngrantedPermissions(activity));
                dialogFragment.dismiss();
            });
            dialogFragment.setNegativeButtonListener(v -> exitWithLocationSave(dialogFragment.getDialogActivity()));

            dialogFragment.setCancelable(false);
            dialogFragment.show(baseActivity.getSupportFragmentManager(), DIALOG_TAG);
        }

        // STILL not all PERMISSIONS accepted but asking for them not possible now
        // .............................................................
        else {
            dialogFragment = DlgNotificationFragment.newInstance(
                    getResources().getString(R.string.disabled_permission_dialog_titile),
                    getResources().getString(R.string.disabled_permission_dialog_message),
                    getResources().getString(R.string.button_quit_smartloc),
                    getResources().getString(R.string.disabled_permission_positive_button_text)
            );
            dialogFragment.setPositiveButtonListener(v -> {
                dialogFragment.dismiss();
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", getPackageName(), null));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            });
            dialogFragment.setNegativeButtonListener(v -> exitWithLocationSave(dialogFragment.getDialogActivity()));

            dialogFragment.setCancelable(false);
            dialogFragment.show(baseActivity.getSupportFragmentManager(), DIALOG_TAG);
        }
    }

    //----------------------------------------------------------------------------------------------
    private void askForPhoneNo(ActvMain activity) {
        dlgAskPhoneFrag = new DlgAskPhoneFrag();
        dlgAskPhoneFrag.setCancelable(false);
        dlgAskPhoneFrag.show(activity.getSupportFragmentManager(), "PHONE_DIALOG");
    }

    //----------------------------------------------------------------------------------------------
    private void ensureGooglePlayServicesAvailable(Activity activity) {

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();

        googleApiAvailability.makeGooglePlayServicesAvailable(activity)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(Task<Void> task) {
                        if (task.isSuccessful())
                            tryInitEverythingWhichDependsOnGooglePlayServices();
                        else
                            exitWithLocationSave(activity);
                    }
                });
    }

    //----------------------------------------------------------------------------------------------
    private void tryInitEverythingWhichDependsOnGooglePlayServices() {

        if (!appState.isGooglePlayServicesAvailable())
            return;

        // init firebase
        FirebaseMessaging.getInstance().subscribeToTopic("deliveries");
    }



    //----------------------------------------------------------------------------------------------
    public void exitWithLocationSave(Activity activity) {
        locReadSave.saveCurrentLocation();
//        LocActivator.disableTracking();
        activity.finish();
//        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(1);
    }

    //============================== VISIBILITY CHECKING============================================
    // TODO Dominik - verify master-development merge choice
//    public boolean getIsAppInForeground() {
//        return isAppInForeground;
//    }
//
//    public boolean getIsMainActivityForeground() {
//        return isMainActivityForeground;
//    }
//
//    public boolean getIsMessaggesActivityForeground() {
//        return isMessagesActivityForeground;
//    }
//
//    public boolean getIsAllOrdersActivityForeground() {
//        return isAllOrdersActivityForeground;
//    }


    //GETTERS
    //==============================================================================================
//    public MainStorage getMainStorage() {
//        return mainStorage;
//    }
//    public StorageMsgs getMessagesStorage() {
//        return messagesStorage;
//    }
//    public OrdersStorage getOrdersStorage() {return ordersStorage;}
//    public LocStorage getLocStorage() {return locStorage;}
//    public ReqsStorage getReqsStorage() {return reqsStorage;}
//    public SendStorage getSendStorage() {return sendStorage;}
//
//    @NonNull
//    public Sender getSender() {
//        return schedulerMailbox;
//    }
//
//    @NonNull
//    public Receiver getReceiver() {
//        return receiver;
//    }
//
//    public LocTracker getLocTracker() {
//        return locTracker;
//    }
//
//    @NonNull
//    public GlobalJavascriptInterface getJavascriptInterface() {
//        return javascriptInterface;
//    }
//
//    @NonNull
//    public TrackingAutoActivator getTrackingAutoActivator() {
//        return trackingAutoActivator;
//    }

    //============================ VISIBILITY CHECKING =============================================
    public boolean getIsAppInForeground() {
        return isAppInForeground;
    }

    public boolean getIsMainActivityForeground() {
        return isMainActivityForeground;
    }

    public boolean getIsMessagesActivityForeground() {
        return isMessagesActivityForeground;
    }

    public boolean getIsAllOrdersActivityForeground() {
        return isAllOrdersActivityForeground;
    }

    public boolean getIsCurrentOrderActivityForeground() {
        return isCurrentOrderActivityForeground;
    }

    public boolean getIsQuickMessagesActivityForeground() {
        return isQuickMessagesActivityForeground;
    }

//    public void setWaitForInput(boolean wait) { waitForInput = wait; }
//
//    public void setWaitForPermissions(boolean wait) { waitForUserPermissions = wait; }
}