package smartloc.truckphone.main.controller.main;

import android.app.Application;

import com.google.firebase.messaging.FirebaseMessaging;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Getter;
import smartloc.truckphone.globals.dagger.AppGraph;
import smartloc.truckphone.globals.dagger.DaggerAppGraph;
import smartloc.truckphone.globals.dagger.MainModule;
import smartloc.truckphone.testTools.MyLog;

//import androidx.annotation.NonNull;


@Singleton
public class Main extends Application /*implements Application.ActivityLifecycleCallbacks*/ {

    //Constants
    private static final String TAG = "=MainApplication=";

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
    @Inject protected AppState appState;

//    @Inject protected Sender sender;
//    @Inject protected Receiver receiver;
//    @Inject protected GlobalJavascriptInterface javascriptInterface;
//    @Inject protected AuthenticationChecker authenticationChecker;

    // late-created
    // .............................................................................................
//    @Inject protected Config config;
//    @Inject protected ExitDoor exitDoor;
//    @Inject protected Permissions permissions;
//    @Inject protected MainStorage mainStorage;
//    @Inject protected ReqsStorage reqsStorage;
//    @Inject protected SendStorage sendStorage;
//    @Inject protected LocStorage locStorage;
//    @Inject protected OrdersStorage ordersStorage;
//    @Inject protected MessagesStorage messagesStorage;
//    @Inject protected LocTracker locTracker;
//    @Inject protected LocActivator locActivator;
//    @Inject protected EventReport eventReport;
//    @Inject protected Util util;
//    @Inject protected UtilsTime utilsTime;
//    @Inject protected DebugSettings debugSettings;
//    @Inject protected Info info;
//    @Inject protected VisibilityChecker visibilityChecker;
//
//
//    // .............................................................................................
//    private final boolean waitForUserPermissions = false;
//    private boolean permissionsGranted;
//    private final boolean waitForInput = false;

    // APP START
    //==============================================================================================
    @Inject
    public Main() {
    }

    @Override
    public void onCreate() {
        super.onCreate();

        createAppGraph();
        appGraph.inject(this);

        // NECESSARY FOR TESTS - this changes originally set Main to mock created for tests
        // and since the mock has appGraph field empty after being built with real Main we also
        // must restore the appGraph field here
        mainContext = appGraph.main();
        mainContext.appGraph = appGraph;

//        registerActivityLifecycleCallbacks(this);
        init();
    }

    protected void createAppGraph() {
        appGraph = DaggerAppGraph.builder()
                .mainModule(new MainModule(this))
                .build();
    }

    /**
     * Only <tt>protected</tt> for tests
     */
    protected void init() {

        MyLog.v(TAG, "Initializing.");

        // Start loop of regular actions: sending data, sending requests, turning on
        // activityComponents, etc. - everything that will be done in regular intervals set in
        // time-interval variables associated with each of the corresponding activityComponents.
        appGraph.mainLoop().startTaskLoop(null);

        // init firebase
        if (appState.isGoogleOn())
            FirebaseMessaging.getInstance().subscribeToTopic("deliveries");
    }


    // ACTIVITY LIFE-CYCLE CALLBACKS
    //==============================================================================================
//    public void onActivityCreated(@NonNull Activity activity, Bundle bundle) {
//    }
//
//    public void onActivityStarted(@NotNull Activity activity) {
//    }
//
//    public void onActivityResumed(@NotNull Activity activity) {
//
//        visibilityChecker.startVisibility((FragmentActivity) activity);
//
//        /* Triggers showing all pending dialogs on coming back from background.
//         * This may be necessary if some dialogs have been scheduled while the app was in background
//         * (like {@link Reminders}) or some dialogs did not make it to front from
//         * {@link Dialogs#dialogQueue} in time before the app went to background and now need to
//         * be shown as soon as the app comes back.
//         */
//        if (appState.isComingFromBackground() && info.noDialogOnTop()) {
//            DebugSettings.NO_PROBLEMS = false;
//            info.showRestoredOrNextDialog();
//        }
//    }
//
//    public void onActivityPaused(@NotNull Activity activity) {
//        visibilityChecker.stopVisibility(activity);
//    }
//
//    @Override
//    public void onActivityStopped(@NotNull Activity activity) {
//    }
//
//    @Override
//    public void onActivitySaveInstanceState(@NotNull Activity activity, Bundle bundle) {
//        return;
//    }
//
//    @Override
//    public void onActivityDestroyed(@NotNull Activity activity) {
//        return;
//    }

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
//
//    private void provideGooglePlayServices(Activity activity) {
//        GoogleApiAvailability
//                .getInstance()
//                .makeGooglePlayServicesAvailable(activity)
//                .addOnCompleteListener(new OnCompleteListener<Void>() {
//                    @Override
//                    public void onComplete(@NotNull Task<Void> task) {
//                        if (task.isSuccessful())
//                            tryInitEverythingWhichDependsOnGooglePlayServices();
//                        else
//                            exitDoor.exitWithLocationSave();
//                    }
//                });
//    }
//
//    private void tryInitEverythingWhichDependsOnGooglePlayServices() {
//
//        if (!appState.isGoogleOn())
//            return;
//
//        // init firebase
//        FirebaseMessaging.getInstance().subscribeToTopic("deliveries");
//    }
}