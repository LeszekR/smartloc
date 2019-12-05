package smartloc.truckPhone.main.model;

import android.content.SharedPreferences;
import smartloc.truckPhone.components.storageComponents.BaseStorage;


//==================================================================================================
public class StorageMain extends BaseStorage {


    // CONSTRUCTOR
    //==============================================================================================
    public StorageMain(SharedPreferences sharedPrefs) {
        super(sharedPrefs);
    }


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

    // getTaskTime (taskName) {
    //     return THIS.taskTimes[taskName];
    // }

    // setTaskTime (taskName, tNext) {
    //     THIS.taskTimes[taskName] = tNext;
    // }
}
