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
public class Main extends Application {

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