package smartloc.truckphone.test_helpers.waiting_counters;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.testTools.MyLog;

import static smartloc.truckphone.test_helpers.TestUtils.getTimeMs;

public class WaitingUtils {

    private static final String TAG = "WaitingUtils";


    public static synchronized void killThread(@Nullable WaitingThread waitingThread) {
        if (waitingThread == null) return;
//        UtilStatic.logNamePid(TAG, "killThread: [" + waitingThread.getId() + "]");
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

    public static void justBlockAndWait(int waitMs, int intervalMs) {
        WaitingThread waitingThread = new WaitingThread(0, waitMs, intervalMs) {
            public boolean task() {
                return false;
            }
        };
        // TODO test-cleanup: remove after tests
        long start = getTimeMs();
        MyLog.d(TAG, "justBlockAndWait() Start: " + start);

        waitingThread.start();
        waitingThread.threadJoin();

        // TODO test-cleanup: remove after tests
        long stop = getTimeMs();
        MyLog.d(TAG, "justBlockAndWait() Stop: " + stop + " (" + (stop - start) + ")");
    }

    public static WaitingThread justStartWaiting(int timeoutMs) {
        return justStartWaiting(timeoutMs, null, null);
    }

    public static WaitingThread waitAndRun(int timeoutMs, @NotNull Runnable runAtTheEnd) {
        return justStartWaiting(timeoutMs, null, runAtTheEnd);
    }

    public static WaitingThread justStartWaiting(int timeoutMs, int intervalMs) {
        return justStartWaiting(timeoutMs, intervalMs, null);
    }

    public static WaitingThread justStartWaiting(int timeoutMs, int intervalMs, @Nullable Runnable runAtTheEnd) {
        return justStartWaiting(timeoutMs, Integer.valueOf(intervalMs), null);
    }

    private static WaitingThread justStartWaiting(int timeoutMs, @Nullable Integer intervalMs, @Nullable Runnable runAtTheEnd) {
        WaitingThread waitingThread = getWaitingThread(timeoutMs, intervalMs, runAtTheEnd);

        // TODO test-cleanup: remove after tests
        MyLog.d(TAG, "waitAndRun() Start: " + getTimeMs() + ", (wait: " + timeoutMs + ")");

        waitingThread.start();
        return waitingThread;
    }

    @NotNull
    public static WaitingThread getWaitingThread(int timeoutMs) {
        return getWaitingThread(timeoutMs, null, null);
    }

    @NotNull
    private static WaitingThread getWaitingThread(int timeoutMs, @Nullable Integer intervalMs, @Nullable Runnable runAtTheEnd) {
        WaitingThread waitingThread;
        if (intervalMs != null)
            waitingThread = new WaitingThread(0, timeoutMs, intervalMs) {
                public boolean task() {
                    return false;
                }
            };
        else
            waitingThread = new WaitingThread(0, timeoutMs) {
                public boolean task() {
                    return false;
                }
            };

        if (runAtTheEnd != null)
            waitingThread.setRunAtTheEnd(runAtTheEnd);
        return waitingThread;
    }
}
