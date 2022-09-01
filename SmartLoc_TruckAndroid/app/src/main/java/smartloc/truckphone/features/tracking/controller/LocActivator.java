package smartloc.truckphone.features.tracking.controller;

import org.jetbrains.annotations.NotNull;

import java.util.Date;

import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;
import smartloc.truckphone.features.tracking.model.LocStorage;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.GoogleGpsOnDialog;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;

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

    @Setter private MainLoop mainLoop;


    public LocActivator(
            @NonNull Config config,
            @NotNull AppState appState,
            @NonNull UtilsTime utilsTime,
            @NonNull LocTracker locTracker,
            @NonNull EventReport eventReport,
            @NonNull LocStorage locStorage,
            @NonNull GoogleGpsOnDialog googleGpsOnDialog) {

        this.config = config;
        this.appState = appState;
        this.utilsTime = utilsTime;
        this.locTracker = locTracker;
        this.eventReport = eventReport;
        this.locStorage = locStorage;

        googleGpsOnDialog.setLocActivator(this);
    }


    public void tryAutoStartTracking(@Nullable ProblemArr problems) {
        if (locStorage.getTrackingAutoActivateDate() <= utilsTime.nowMillis() && !appState.isTrackingOn())
            enableTracking(problems);
    }

    public void enableTracking(@Nullable ProblemArr problems) {
        locStorage.setTrackingEnabled(true);
        if (problems != null) problems.remove(EProblem.TRACKING_OFF);
        tryStartStopLocTracker(problems);
        eventReport.sendEventPosition(EEventReport.TRACKING_ON, false);
    }

    public void tryStartStopLocTracker(@Nullable ProblemArr problems) {
        if (appState.isLocatingAvailableExceptTracking(problems))
            locTracker.startTaskLoop(problems);
        else
            locTracker.stop();
    }

    public void disableTracking() {
        // send event first, before you stop LocTracker
        eventReport.sendEventPosition(EEventReport.TRACKING_OFF, false);

        // Stop LocTracker before setting it disabled in LocStorage.
        // Here any packets waiting for position will be released with best obtainable location.
        // One of them will be EventReport.TRACKING_OFF
        locTracker.stop();

        // Set tracking disabled ONLY after sendEventPosition() and stop() - otherwise LocTracker
        // will always release waiting packets with NULL position, because it only provides real one
        // when tracking is enabled.
        locStorage.setTrackingEnabled(false);
    }

    /**
     * Records the period of time after which the tracking will automatically startTracking again.
     */
    public void setEnableTrackingAfter(int days, int hours, int minutes) {

        Date activateDate = new Date();

        activateDate.setTime(utilsTime.nowMillis()
                + days * config.ONE_DAY
                + hours * config.ONE_HOUR
                + minutes * config.ONE_MINUTE
        );

        locStorage.setTrackingAutoActivateDate(activateDate);
//
//        mainLoop.enableTaskSingleRun(EMainTask.MAINLOOP_AUTOSTART_TRACKING, false, false);
    }

    /**
     * Disables this tracking auto-activation while the user chooses new tracking auto-startTracking time.
     */
    public void disableAutoActivation() {
        locStorage.setTrackingAutoActivateDate(null);
    }
}
