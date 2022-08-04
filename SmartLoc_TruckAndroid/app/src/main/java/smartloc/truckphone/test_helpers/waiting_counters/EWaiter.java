package smartloc.truckphone.test_helpers.waiting_counters;

public enum EWaiter {

    GoogleGps_CLICKED(false),
//    MainLoop_CHECK_REQUIREMENTS(false),
    Activity_RESUME(false),
    Activity_DESTROY(false),
    MainServiceLoc_START(false),
    MainServiceLoc_BIND(false),
    MainServiceLoc_REBIND(false),
    MainServiceLoc_UNBIND(false),
    MainServiceLoc_DESTROY(false),
    RestartBroadcast_SENT(false),
    UiTracking_UPDATED(true),
    MainLoop_RUNALLTASKS(true),

    // optional - called NOT in tests but in production code - to react to Android actions
    // that are out of our control.
    MainServiceLoc_RESTART(true);

    /**
     * Will allow {@link WaitingLock} to skip <code>throw</code> if this <code>EWaiter</code> is
     * null in <code>isIdle</code>.
     * <p>Use it ONLY for <code>EWaiters</code> whose <code>WaitingConter.lock()</code> is called
     * NOT in tests but in production code to react to Android actions that are out of our control.
     */
    boolean nullAllowed;

    EWaiter(boolean nullAllowed) {
        this.nullAllowed = nullAllowed;
    }
}
