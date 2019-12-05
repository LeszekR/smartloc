package smartloc.truckPhone.features.tracking.model;


import android.content.SharedPreferences;
import android.support.annotation.Nullable;
import smartloc.truckPhone.components.storageComponents.BaseStorage;

import java.util.Date;

//==================================================================================================
public class StorageTrack extends BaseStorage {

    private static final String TRACKING = "tracking";
    private static final String TRACKING_AUTO_ACTIVATOR_DATE = "trackingAutoActivatorDate";


    // CONSTRUCTOR
    //==============================================================================================
    public StorageTrack(SharedPreferences sharedPrefs) {
        super(sharedPrefs);
    }

    // PUBLIC
    //==============================================================================================

    // **********************************************************************************************
    // TODO replace or remove with new app flow ************************************************
    //----------------------------------------------------------------------------------------------
    @Nullable
    public Date getTrackingAutoActivatorDate() {
        long value = sharedPrefs.getLong(TRACKING_AUTO_ACTIVATOR_DATE, Long.MIN_VALUE);
        return value != Long.MIN_VALUE ? new Date(value) : null;
    }

    //----------------------------------------------------------------------------------------------
    public void setTrackingAutoActivatorDate(@Nullable Date date) {
        long value = date != null ? date.getTime() : Long.MIN_VALUE;
        sharedPrefs.edit().putLong(TRACKING_AUTO_ACTIVATOR_DATE, value).apply();
    }
    // **********************************************************************************************

    //----------------------------------------------------------------------------------------------
    public void setTrackingEnabled(boolean enable) {
        sharedPrefs.edit().putBoolean(TRACKING, enable).apply();
    }

    public boolean getTrackingEnabled() {
        return sharedPrefs.getBoolean(TRACKING, false);
    }

    // ----------------------------------------------------------------------------------------------
    // setTimeFastTracking (time) {
    // }

    // getTimeFastTracking () {
    // }

    // ----------------------------------------------------------------------------------------------
    // setWaitingForFreshLoc (true | false) {
    // }

    // getWaitingForFreshLoc () {
    // }
}
