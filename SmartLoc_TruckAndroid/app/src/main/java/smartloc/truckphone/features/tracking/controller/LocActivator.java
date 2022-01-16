package smartloc.truckphone.features.tracking.controller;

import java.util.Date;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckphone.R;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.EMainTask;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.view.ActvMain;

import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS;
import static smartloc.truckphone.info.infoForPhoneUser.controller.EShowAskTracking.DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF;

/**
 * Starts and stops tracking locations and updates TrackingButton accordingly.
 */
@Singleton
public class LocActivator {

    private final Config config;
    private final AppState appState;
    private final UtilsTime utilsTime;
    private final LocTracker locTracker;
    private final EventReport eventReport;
    private final LocStorage locStorage;
    private final Info info;

    @Setter private MainLoop mainLoop;
    @Setter private ActvMain actvMain;


    public LocActivator(
            @NonNull Config config,
            @NonNull AppState appState,
            @NonNull UtilsTime utilsTime,
            @NonNull LocTracker locTracker,
            @NonNull EventReport eventReport,
            @NonNull LocStorage locStorage,
            @NonNull Info info) {

        this.config = config;
        this.appState = appState;
        this.utilsTime = utilsTime;
        this.locTracker = locTracker;
        this.eventReport = eventReport;
        this.locStorage = locStorage;
        this.info = info;
    }


    public void enableTracking(ProblemArr problems) {
        if (problems == null)
            problems = appState.checkForTracking();

        locStorage.setTrackingEnabled(true);
        locTracker.startTaskLoop(problems);
        eventReport.sendEventPosition(EEventReport.TRACKING_ON);

        // Info will not show dialog if
        // - problems == null
        // - app is not visible
        info.trackingAskUpdateStatus(
                R.string.dialog_enable_tracking_locactivator_enable,
                R.string.dialog_enable_tracking_all_fixed,
                problems,
                DIALOG_IF_HAS_PROBLEMS);
    }

    public void disableTracking(boolean showDialogIfProblems) {
        // send event first, before you stop LocTracker
        eventReport.sendEventPosition(EEventReport.TRACKING_OFF);

        // Stop LocTracker before setting it disabled in LocStorage.
        // Here any packets waiting for position will be released with best obtainable location.
        locTracker.stop();

        // Set tracking disabled ONLY after sendEventPosition() and stop() - otherwise LocTracker
        // will always release waiting packets with NULL position, because it only provides real one
        // when tracking is enabled.
        locStorage.setTrackingEnabled(false);

        mainLoop.enableTaskSingleRun(EMainTask.AUTOSTART_TRACKING, false, false);

        if (showDialogIfProblems)
            info.trackingAskUpdateStatus(
                    R.string.dialog_enable_tracking_locactivator_disable,
                    R.string.dialog_enable_tracking_will_work_when_starts,
                    appState.checkForTracking(),
                    DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF);
    }

    /**
     * Records the period of time after which the tracking will automatically startTracking again.
     */
    public void activateAfter(int days, int hours, int minutes) {

        Date activateDate = new Date();

        activateDate.setTime(utilsTime.nowMillis()
                + days * config.ONE_DAY
                + hours * config.ONE_HOUR
                + minutes * config.ONE_MINUTE
        );

        locStorage.setTrackingAutoActivateDate(activateDate);
    }

    public void tryActivateTracking(@Nullable ProblemArr problems) {
        if (locStorage.getTrackingAutoActivateDate() <= utilsTime.nowMillis())
            enableTracking(problems);
    }

    /**
     * Disables this tracking auto-activation while the user chooses new tracking auto-startTracking time.
     */
    public void disableAutoActivation() {
        locStorage.setTrackingAutoActivateDate(null);
    }
}
