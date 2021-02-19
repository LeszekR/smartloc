package smartloc.main.controller.main.mainLoop;

import smartloc.globals.components.taskRunner.IELoopTaskId;

public enum EMainTask implements IELoopTaskId {
    CHECK_REQUIREMENTS,
    SLOW_DOWN_CHECK_REQS,

    CHECK_SERVER,
    AUTHENTICATION,

    CHECK_TRACKING,
    TRY_START_TRACKING,
    RELEASE_PACKETS_IF_LOCATING_RESTORED,
    AUTOSTART_TRACKING,
    SLOW_DOWN_TRACKING,

    TRY_SEND_NOW,
    TRY_SEND_ROUTE_VIA_NETWORK,
    CHECK_OLD_PACKETS,
    SEND_OLD_PACKETS_NOW,

    REMINDER,
    DELETE_OLD_MSGS
}
