package smartloc.truckphone.features.tracking.controller;

import smartloc.truckphone.globals.components.taskRunner.IELoopTask;

public enum ELocTask implements IELoopTask {
    LOCTRACK_SAVE_POSITION,
    LOCTRACK_RELEASE_PACKETS_WITH_LOCATION;
}
