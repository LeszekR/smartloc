package smartloc.truckphone.features.tracking.controller;

import smartloc.truckphone.globals.components.taskRunner.IELoopTask;

public enum ELocTask implements IELoopTask {
    SAVE_POSITION,
    RELEASE_PACKETS_WITH_LOCATION;
}
