package smartloc.features.tracking.controller;

import smartloc.globals.components.taskRunner.IELoopTask;

public enum ELocTask implements IELoopTask {
    SAVE_POSITION,
    RELEASE_PACKETS_WITH_POSITION;
}
