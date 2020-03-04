package smartloc.truckPhone.main.model;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.globals.components.model.StorageBase;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.main.mainLoop.EMainTask;


//==================================================================================================
@Singleton
public class MainStorage extends StorageBase {

    private static final String TAG = "MainStorage";

    private enum SKeys {
    }

    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public MainStorage(Main main) {
        super(main, "STORAGE_MAIN");
    }


    // WRITE, READ
    //==============================================================================================
    public void setTimeAutostartTracking(Long time) {
        longApply(EMainTask.AUTOSTART_TRACKING, time);
    }
    public Long getTimeAutostartTracking () {
        return readLong(EMainTask.AUTOSTART_TRACKING);
    }

    //----------------------------------------------------------------------------------------------
    public void setTimeSlowDownTracking(Long time) {
        longApply(EMainTask.SLOW_DOWN_TRACKING, time);
    }
    public Long getTimeSlowDownTracking () {
        return readLong(EMainTask.SLOW_DOWN_TRACKING);
    }





    // CONSTRUCTOR
    //==============================================================================================
//    public MainStorage(SharedPreferences sharedPrefs) {
//        super(sharedPrefs);
//    }


    // PUBLIC
    //==============================================================================================
    // **********************************************************************************************
    // TODO replace or remove with new app flow ************************************************
//    //----------------------------------------------------------------------------------------------
//    public boolean isFirstRun() {
//        return sharedPreferences.getBoolean(FIRST_RUN, true);
//    }
//    //----------------------------------------------------------------------------------------------
//    public void setFirstRun(boolean value) {
//        sharedPreferences.edit().putBoolean(FIRST_RUN, value).apply();
//    }
    // **********************************************************************************************


    // MAIN-LOOP TASK TIMES
    // ----------------------------------------------------------------------------------------------
    // (… task Times init …) {
    //     HashMap <String,LocalDateTime> taskTimes;
    //     THIS.taskTimes.put(autostartTracking, 0);
    //     THIS.taskTimes.put(slowDownTracking, 0);
    //     THIS.taskTimes.put(trySendRouteViaNetwork, 0);
    //     THIS.taskTimes.put(sendOldPacketsNow, 0);
    //     THIS.taskTimes.put(reminder, 0);
    //     THIS.taskTimes.put(deleteOldMsgs, 0);
    //     THIS.taskTimes.put(geofencing, 0);
    // }

    // getTaskTime (id) {
    //     return THIS.taskTimes[id];
    // }

    // setTaskTime (id, tNext) {
    //     THIS.taskTimes[id] = tNext;
    // }
}
