package smartloc.truckPhone.main.model;

import javax.inject.Inject;

import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.controller.main.MainTaskRunner;


//==================================================================================================
public class StorageMain extends StorageBase {

    private static final String TAG = "StorageMain";

    private enum SKeys {
    }

    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public StorageMain(Main main) {
        super(main, "STORAGE_MAIN");
    }


    // WRITE, READ
    //==============================================================================================
    public void setTimeAutostartTracking(Long time) {
        longApply(MainTaskRunner.ETasks.AUTOSTART_TRACKING, time);
    }
    public Long getTimeAutostartTracking () {
        return readLong(MainTaskRunner.ETasks.AUTOSTART_TRACKING);
    }

    //----------------------------------------------------------------------------------------------
    public void setTimeSlowDownTracking(Long time) {
        longApply(MainTaskRunner.ETasks.SLOW_DOWN_TRACKING, time);
    }
    public Long getTimeSlowDownTracking () {
        return readLong(MainTaskRunner.ETasks.SLOW_DOWN_TRACKING);
    }





    // CONSTRUCTOR
    //==============================================================================================
//    public StorageMain(SharedPreferences sharedPrefs) {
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
