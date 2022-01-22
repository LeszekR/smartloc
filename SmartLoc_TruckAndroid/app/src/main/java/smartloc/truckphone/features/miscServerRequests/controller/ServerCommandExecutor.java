package smartloc.truckphone.features.miscServerRequests.controller;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.NonNull;
import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;

import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_TRACKING_ON_BUT_HAS_PROBLEMS;

@Singleton
public class ServerCommandExecutor {

    @Setter
    private SchedulerPositioned schedulerPositioned;

    private final AppState appState;
    private final Info info;
    private final LocTracker locTracker;


    @Inject
    public ServerCommandExecutor(
            @NotNull AppState appState,
            @NotNull Info info,
            @NonNull LocTracker locTracker) {

        this.appState = appState;
        this.info = info;
        this.locTracker = locTracker;
    }

    // SERVER REQUESTS
    // ==============================================================================================
    // TODO 0: test showing the dialog
    public void singlePositionRequest() {
        schedulerPositioned.scheduleCurrentPositionReport();

        if (!appState.isLocatingAvailableCheck())
            info.askGpsAndProblemsFix(
                    R.string.dialog_enable_tracking_general,
                    R.string.dialog_enable_tracking_now_fixed,
                    DIALOG_IF_TRACKING_ON_BUT_HAS_PROBLEMS);
    }

    public void speedUpTracking(long fastTrackingSeconds) {
        locTracker.speedUpTracking(fastTrackingSeconds);
    }

    public void showServerStatus() {
        info.showServerStatus(appState.checkForServer());
    }
}
