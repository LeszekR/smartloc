package smartloc.globals.components.test_helpers.waiting_counters;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import static smartloc.globals.components.test_helpers.TestUtils.getTimeMs;

public class WaitingUtils {

    private static final String TAG = "WaitingUtils";


    public static synchronized void killThread(@Nullable WaitingThread waitingThread) {
        if (waitingThread == null) return;
//        Utils.logNamePid(TAG, "killThread: [" + waitingThread.getId() + "]");
        waitingThread.stopRun();
    }

    public static synchronized void lockAll(String tag, String msg, EWaiter... waiters) {
        for (EWaiter waiter : waiters)
            WaitingLock.lock(tag, msg, waiter);
    }

    public static synchronized boolean waitForIdle(int delay, int timeout, int interval, EWaiter... waiters) {
        WaitingThread waitingThread = getWaitingThread(delay, timeout, interval, waiters);
        boolean result = waitingThread.blockAndJustWait(true);
        waitingThread.stopRun();
        return result;
    }

    @NonNull
    public static WaitingThread getWaitingThread(int delay, int timeout, int interval, EWaiter... waiters) {
        return new WaitingThread(delay, timeout, interval) {
            public boolean task() {
                boolean result = true;
                for (EWaiter waiter : waiters)
                    result &= WaitingLock.isIdle(waiter);
                return result;
            }
        };
    }

    public static synchronized WaitingThread lockAndStartWaiting(
            String tag, String msg,
            int delay, int timeout, int interval, boolean throwOnFail, EWaiter... waiters) {

        for (EWaiter waiter : waiters)
            WaitingLock.lock(tag, msg, waiter);

        WaitingThread waitingThread = getWaitingThread(delay, timeout, interval, waiters);
        waitingThread.setThrowOnFail(throwOnFail);
        waitingThread.start();
        return waitingThread;
    }

    public static synchronized boolean joinWaitingThread(WaitingThread waitingThread) {
        return waitingThread.threadJoin();
    }

    public static synchronized boolean lockAll_and_waitForIdle(
            String tag, String msg, int delay, int timeout, int interval, EWaiter... waiters) {
        lockAll(tag, msg, waiters);
        return waitForIdle(delay, timeout, interval, waiters);
    }

    public static void justBlockAndWait(int waitMs, int interval) {
        WaitingThread waitingThread = new WaitingThread(0, waitMs, interval) {
            public boolean task() {
                return false;
            }
        };
        // TODO remove after tests
        long start = getTimeMs();
        System.out.println("WaitingUtils Start: " + start);

        waitingThread.start();
        waitingThread.threadJoin();

        // TODO remove after tests
        long stop = getTimeMs();
        System.out.println("WaitingUtils Stop: " + stop + " (" + (stop - start) + ")");
    }

    public static WaitingThread justStartWaiting(int timeoutMs) {
        WaitingThread waitingThread = new WaitingThread(0, timeoutMs) {
            public boolean task() {
                return false;
            }
        };
        // TODO remove after tests
        System.out.println("WaitingUtils Start: " + getTimeMs() + ", (wait: " + timeoutMs + ")");

        waitingThread.start();
        return waitingThread;
    }

    public static WaitingThread justStartWaiting(int timeoutMs, int intervalMs) {
        WaitingThread waitingThread = new WaitingThread(0, timeoutMs, intervalMs) {
            public boolean task() {
                return false;
            }
        };
        // TODO remove after tests
        System.out.println("WaitingUtils Start: " + getTimeMs() + ", (wait: " + timeoutMs + ", interval: " + intervalMs + ")");

        waitingThread.start();
        return waitingThread;
    }
}
