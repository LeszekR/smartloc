package smartloc.truckphone.main.controller.main.mainLoop;

import smartloc.truckphone.globals.components.taskRunner.IELoopTask;

public enum EMainTask implements IELoopTask {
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

    REMINDERS,
    REMINDERS_NOTIFICATION,
    DELETE_OLD_MSGS
}
