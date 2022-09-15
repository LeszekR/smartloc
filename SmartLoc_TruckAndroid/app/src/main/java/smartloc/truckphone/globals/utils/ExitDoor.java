package smartloc.truckphone.globals.utils;

import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import org.jetbrains.annotations.NotNull;

import javax.inject.Singleton;

import smartloc.truckphone.features.tracking.controller.LocActivator;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.main.view.ExitActivity;

@Singleton
public class ExitDoor {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private final Config config;
    private final AppState appState;
    private final EventReport eventReport;
    private final LocStorage locStorage;
    private final ReqsStorage reqsStorage;
    private final LocActivator locActivator;


    public ExitDoor(
            @NotNull Config config,
            @NotNull AppState appState,
            @NotNull EventReport eventReport,
            @NotNull LocStorage locStorage,
            @NotNull ReqsStorage reqsStorage,
            @NotNull LocActivator locActivator) {

        this.config = config;
        this.appState = appState;
        this.eventReport = eventReport;
        this.locStorage = locStorage;
        this.reqsStorage = reqsStorage;
        this.locActivator = locActivator;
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
