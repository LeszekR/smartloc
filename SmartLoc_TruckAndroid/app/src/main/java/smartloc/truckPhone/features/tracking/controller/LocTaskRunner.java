package smartloc.truckPhone.features.tracking.controller;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.components.taskRunner.TaskRunner;

@Singleton
public class LocTaskRunner extends TaskRunner {

    public enum LocTrackerTasks {
        SAVE_POSITION
    }


    @Inject
    protected LocTaskRunner(){}

    public void runAllFreshLocTasks (Location location){
        // TODO implement
    }

}
