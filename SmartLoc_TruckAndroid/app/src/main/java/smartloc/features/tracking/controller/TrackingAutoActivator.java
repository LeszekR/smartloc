package smartloc.features.tracking.controller;

import java.util.Date;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.features.tracking.model.LocStorage;
import smartloc.info.infoForPhoneUser.view.dialogs.a_DialogFrag_LocTrackerStart;


/**
 * The user can disable tracking. It is done with the use of
 * {@link a_DialogFrag_LocTrackerStart}. Therethe user must set period of time after which the tracking will
 * startTracking automatically again.
 * <br><br>
 * This class does the auto-startTracking of tracking.
 */
@Singleton
public class TrackingAutoActivator {

    private final LocStorage locStorage;
    private final LocActivator locActivator;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public TrackingAutoActivator (
            @NonNull LocStorage locStorage,
            @NonNull LocActivator locActivator) {

        this.locStorage = locStorage;
        this.locActivator = locActivator;
    }


    // PUBLIC
    //==============================================================================================
    /** Starts tracking if the period of waiting expired. */
    public void update() {

        // TODO rebuild / remove class with new implementation
        if  (true) return;

        Date activateDate = locStorage.getTrackingAutoActivatorDate();

        if( activateDate != null ) {

            Date now = new Date();

            if( activateDate.before(now) ) {
                locActivator.enableTracking(null);
                this.disable();
//
//                // update tracking state_list_button_main
//                BaseActivity currentActivity = BaseActivity.getCurrentActivity();
//                if (currentActivity instanceof ActvMain)
//                    ((ActvMain)currentActivity).updateTrackingButton();
            }
        }
    }

    /**
     * Records the period of time after which the tracking will automatically startTracking again.
     * @param hours
     * @param minutes
     */
    public void activateAfter(int days, int hours, int minutes) {
        Date activateDate = new Date();

        activateDate.setTime(activateDate.getTime()
                + days * 24 * 1000 * 60 * 60
                + hours * 1000 * 60 * 60
                + minutes * 1000 * 60
        );

        locStorage.setTrackingAutoActivatorDate(activateDate);
    }

//    public void deactivateAfter(int hours, int minutes) {
//        Date activateDate = new Date();
//
//        activateDate.setTime(activateDate.getTime()
//                + minutes * 1000 * 60
//                + hours * 1000 * 60 * 60);
//
//        // TODO make it WORK - now only temp mock/fix/totally untested, necessary for LocTrackerStop Dialog
//        locStorage.setTrackingAutoDeactivatorDate(activateDate);
//    }

    /**
     * Disables this TrackingAutoActivator while the user chooses new tracking auto-startTracking time.
     */
    public void disable() {
        locStorage.setTrackingAutoActivatorDate(null);
    }
}
