package smartloc.truckPhone.features.tracking.controller;

import java.util.Date;

import smartloc.truckPhone.main.controller.main.Main;


/**
 * The user can disable tracking. It is done with the use of {@link smartloc.truckPhone.info.infoForPhoneUser.view.dialogs.TurnOnTrackingTimeDialog}.
 * In that dialog_window the user must set period of time after which the tracking will start automatically
 * again.
 * This class does the auto-start of tracking.
 */
//==================================================================================================
public class TrackingAutoActivator {


    // PUBLIC
    //==============================================================================================
    /** Starts tracking if the period of waiting expired. */
    public void update() {

        Date activateDate = Main.getInstance().getStorageTrack().getTrackingAutoActivatorDate();

        if( activateDate != null ) {

            Date now = new Date();

            if( activateDate.before(now) ) {
                TrackingOnOff.enableTracking();
                this.disable();
//
//                // update tracking state_list_button_main
//                BaseActivity currentActivity = BaseActivity.getCurrentActivity();
//                if (currentActivity instanceof ActvMain)
//                    ((ActvMain)currentActivity).updateTrackingButton();
            }
        }
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Records the period of time after which the tracking will automatically start again.
     * @param hours
     * @param minutes
     */
    public void activateAfter(int hours, int minutes) {
        Date activateDate = new Date();

        activateDate.setTime(activateDate.getTime()
                + minutes * 1000 * 60
                + hours * 1000 * 60 * 60);

        Main.getInstance().getStorageTrack().setTrackingAutoActivatorDate(activateDate);
    }

    //----------------------------------------------------------------------------------------------
    /**
     * Disables this TrackingAutoActivator while the user chooses new tracking auto-start time.
     */
    public void disable() {
        Main.getInstance().getStorageTrack().setTrackingAutoActivatorDate(null);
    }
}
