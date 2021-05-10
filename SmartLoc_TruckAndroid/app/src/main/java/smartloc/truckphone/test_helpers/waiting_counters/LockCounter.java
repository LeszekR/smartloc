package smartloc.truckphone.test_helpers.waiting_counters;

import lombok.Getter;
import smartloc.truckphone.globals.utils.UtilStatic;

class LockCounter {

    @Getter
    private int counter = 1;
    private final EWaiter waiter;
    private final StringBuilder sb = new StringBuilder();

    LockCounter(EWaiter waiter) {
        this.waiter = waiter;
    }

    synchronized boolean isIdle() {
        UtilStatic.logNamePid(waiter.name(), "IDLE? : " + String.valueOf(counter == 0).toUpperCase());
        return counter == 0;
    }

    /**
     * Apart from tests can be also put in production code following the same logic as recommended
     * in Espresso IdlingResource official docs.
     * @param TAG TAG of object doing the locking - for debugging logging purposes. Allows to
     *            identify who actually locked this {@link LockCounter} in cases test throws
     *            Exception {@link }
     * @param msg
     */
    public synchronized void lock(String TAG, String msg) {
        if (WaitingLock.isActive()) {
            counter++;
            logLockChange(TAG, msg, false);
        }
    }

    public synchronized void unlock(String TAG, String msg) {
        if (WaitingLock.isActive()) {
            counter--;
            logLockChange(TAG, msg, true);
        }
    }

    synchronized void clear() {
        counter = 0;
    }

    String getName() {
        return waiter.name();
    }

    private void logLockChange(String TAG, String msg, boolean unlocking) {
        sb.setLength(0);
        sb.append("\n!! ");
        if (unlocking) sb.append("UN-");
        sb.append("LOCKING ==> ");
        sb.append(counter).append(" : ");
        sb.append(waiter.name());
        sb.append("\n (").append(msg).append(")");
        UtilStatic.logNamePid(TAG, sb.toString());
    }
}
