package smartloc.features.tracking.controller;

import smartloc.globals.components.taskRunner.IELoopTaskId;

public enum ELocTask implements IELoopTaskId {
    SAVE_POSITION,
    RELEASE_PACKETS_WITH_POSITION;
}
