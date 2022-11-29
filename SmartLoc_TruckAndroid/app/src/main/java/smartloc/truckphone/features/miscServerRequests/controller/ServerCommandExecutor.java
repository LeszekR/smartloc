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

import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS;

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
    // TODO 1: test showing the dialog
    // TODO 2: TEST
    //  Test receiving comm from server only to the point of calling Messages, Orders,
    //  ServerCommandExecutor, etc. Test all ways of receiving comm.
    //  In separate tests test all of those classes for doing what they should once received comm
    //  from the server.

    public void singlePositionRequest() {
        schedulerPositioned.scheduleCurrentPositionReport();

        // This request means that the office needs the phone location. Therefore we will show the
        // dialog even if the user has turned off tracking. The office want them to turn it on.
        if (!appState.isLocatingAvailableCheck())
            info.askGpsAndProblemsFix(
                    R.string.dialog_enable_tracking_from_notification_or_server_command,
                    R.string.dialog_enable_tracking_now_fixed,
                    DIALOG_IF_HAS_PROBLEMS,
                    true, true);
    }

    public void speedUpTracking(@NotNull String fastTrackingSeconds) {
        long seconds = Long.parseLong(fastTrackingSeconds);
        locTracker.speedUpTracking(seconds);

        // This request means that the office needs the phone location. Therefore we will show the
        // dialog even if the user has turned off tracking. The office want them to turn it on.
        if (!appState.isLocatingAvailableCheck())
            info.askGpsAndProblemsFix(
                    R.string.dialog_enable_tracking_from_notification_or_server_command,
                    R.string.dialog_enable_tracking_now_fixed,
                    DIALOG_IF_HAS_PROBLEMS,
                    true, true);
    }
}
