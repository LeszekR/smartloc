package smartloc.truckPhone.features.tracking.model;


import java.util.Date;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.Nullable;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.main.controller.main.Main;

//==================================================================================================
@Singleton
public class StorageTrack extends StorageBase { //} BaseStorage {

    private static final String TAG = "StorageTrack";

    private enum SKeys {
        TRACKING_AUTO_ACTIVATOR_DATE,
        TRACKING_ENABLED,
        WAIT_FOR_FRESH_LOC,
        TIME_FAST_TRACKING
    }

    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public StorageTrack(Main main) {
        super(main, "STORAGE_TRACKING");
    }


    // PUBLIC
    //==============================================================================================

    // **********************************************************************************************
    // TODO replace or remove with new app flow ************************************************
    //----------------------------------------------------------------------------------------------
    @Nullable
    public Date getTrackingAutoActivatorDate() {
//        long value = sharedPrefs.getLong(TRACKING_AUTO_ACTIVATOR_DATE, Long.MIN_VALUE);
        long value = readLong(SKeys.TRACKING_AUTO_ACTIVATOR_DATE);
        return value != Long.MIN_VALUE ? new Date(value) : null;
    }

    //----------------------------------------------------------------------------------------------
    public void setTrackingAutoActivatorDate(@Nullable Date date) {
        long value = date != null ? date.getTime() : Long.MIN_VALUE;
//        sharedPrefs.edit().putLong(TRACKING_AUTO_ACTIVATOR_DATE, value).apply();
        longApply(SKeys.TRACKING_AUTO_ACTIVATOR_DATE, value);
    }
    // **********************************************************************************************

    //----------------------------------------------------------------------------------------------
    public void setTrackingEnabled(boolean enable) {
//        sharedPrefs.edit().putBoolean(TRACKING, enable).apply();
        boolApply(SKeys.TRACKING_ENABLED, enable);
    }

    public boolean getTrackingEnabled() {
//        return sharedPrefs.getBoolean(TRACKING, false);
        return readBool(SKeys.TRACKING_ENABLED);
    }






    // NEW IMPLEMENTATION METHODS =>
    //==============================================================================================

    // GEOFENCING
    //----------------------------------------------------------------------------------------------
//    public void addGeofencing (int geof)

//    public void updGeofencing (int geof)

//    public void delGeofencing (int geof)

//    public ArrayList<GeofencingPoint> getGeofencingAll ()

//    public void setGeofencInside (int geof, boolean inside)

//    public boolean isGeofencInside (int geof)

//    public void setGeofencClose (boolean isClose)

    public boolean getGeofencClose () {
        // TODO implement properly
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
    }



    // TRACKING
    //----------------------------------------------------------------------------------------------
     public void setTimeFastTracking (Long mTime) {
        longApply(SKeys.TIME_FAST_TRACKING, mTime);
     }

     public long getTimeFastTracking () {
        return readLong(SKeys.TIME_FAST_TRACKING);
     }

    // ----------------------------------------------------------------------------------------------
     public void setWaitingForFreshLoc (boolean wait) {
        boolApply(SKeys.WAIT_FOR_FRESH_LOC, wait);
     }

     public boolean getWaitingForFreshLoc () {
        return readBool(SKeys.WAIT_FOR_FRESH_LOC);
     }
}
