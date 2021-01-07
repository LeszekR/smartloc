package smartloc.globals.components.test_helpers.waiting_counters;

import java.util.Locale;

import smartloc.exceptions.MException;
import smartloc.globals.components.utils.Utils;

import static smartloc.globals.components.test_helpers.TestUtils.getTimeMs;

/**
 * <p>Tool for tests where test-thread must wait for other thread to finish.
 * <p>In case of Espresso tests similar result can be achieved with <code>IdlingResource</code>. Yet that requires the test to
 * perform some Espresso action (<code>perform(...)</code> or <code>check(...)</code>) to activate waiting for release of
 * <code>IdlingResuorce</code>.
 * <p>In case of multi-threaded tests (like starting a <code>Service</code> in Android, what is done by OS i some not
 * accessible thread) this cannot be achieved without employing Espresso, what is unwelcome and redundant in some cases.
 * <p>In such cases <code>WaitingThread</code> performs waiting for result starting its own, new thread leaving test-thread
 * unblocked to do whatever it needs to do. When waiting-thread is finished it will wait for
 * <code>WaitingThread.threadJoin()</code> (calling  regular <code>Thread.join()</code>) to unblock test-thread which at
 * this moment can proceed to do its assertions.
 */

public abstract class WaitingThread extends Thread {

    private final String TAG = "WaitingThread";

    private final int TIMEOUT_NsMs_THRESHOLD = 50;
    final int INTERVAL_NsMs_THRESHOLD = 100;

    private int delay = 0;
    private int interval = INTERVAL_NsMs_THRESHOLD;
    private int timeout = 2000;
    private boolean result;
    private boolean throwOnFail = false;
    private long threadId = -1;
    private boolean keepRunning = true;


    // API
    // =============================================================================================

    /**
     * Testing task that will tell us whether the expected condition has been satisfied.
     * <p>Her must be put the method built to deliver the <code>actual</code> result for test assertion.
     *
     * @return Result of supplied external method which checks the desired condition in application.
     */
    public abstract boolean task();


    // TODO docs
    @Override
    public void start() {
        keepRunning = true;
        super.start();
    }


    /**
     * Calls <code>Thread.join()</code> allowing test-thread to resume further execution.
     *
     * @return <p>If <codde>timeout</codde> has not been reached - returns <code>task()</code> result.
     * (The <code>result</code> is set in <code>WaitingThread.run()</code>.)
     * <p>If <code>timout</code> has been reached the result can still be <code>false</code> -
     * the expected result may not have been reached due to timeout.
     * In such a case you should check whether the test truly fails (the condition in <code>task()</code>
     * will never be satisfied) or it only needs longer <code>timeout</code>.
     */
    public boolean threadJoin() {
        try {
            join();
            // TODO remove after tests
            System.out.println("WaitingThread join: " + getTimeMs());
        } catch (InterruptedException e) {
            e.printStackTrace();
            return failOrThrow();
        }
        return failOrThrow();
    }

    private boolean failOrThrow() {
        if (result) {
            logJoin("TRUE");
            return true;
        } else if (throwOnFail) {
            logJoin("THROW!");
            throw MException.get(EWaitingException.WAITING_THREAD_TIMEOUT, TAG);
        } else {
            logJoin("FALSE");
            return false;
        }
    }


    /**
     * Allows to use this class as waiting tool only when no other calls are to be made between
     * <code>start()</code> and <code>threadJoin()</code>.
     * <p>It starts this {@link WaitingThread} and waits time set with <code>delay</code> and
     * <code>timeout</code> then returns value returned by <code>threadJoin()</code>.
     *
     * @return Returns value returned by <code>threadJoin()</code>.
     */
    // TODO make test of blockAndJustWait
    public boolean blockAndJustWait(boolean throwOnFail) {
        setThrowOnFail(throwOnFail);
        start();
        return threadJoin();
    }


    // TODO docs
    public void stopRun() {
        Utils.logNamePid(TAG, "[" + threadId + "]       ### THREAD-KILL ###");
        keepRunning = false;
    }


    // TODO docs
    public void setThrowOnFail(boolean throwOnFail) {
        this.throwOnFail = throwOnFail;
    }


    // CONSTRUCTORS
    // =============================================================================================
    public WaitingThread() {
        super();
    }


    /**
     * @param delay time in milliseconds by which <code>{@link WaitingThread}</code> will delay its
     *              first call to its <code>task()</code>
     *              <br><br>
     *              COMMENT:
     *              <br>stackoverflow.com/questions/11498585/how-to-suspend-a-java-thread-for-a-small-period-of-time-like-100-nanoseconds
     *              <br>
     *              The granularity of sleeps is generally bound by the thread scheduler's interrupt period.
     *              In Linux, this interrupt period is generally 1ms in recent kernels.
     *              In Windows, the scheduler's interrupt period is normally around 10 or 15 milliseconds.
     *              <br><br>
     *              LR: experimentally established minimum on LR's laptop = {@link WaitingThread#TIMEOUT_NsMs_THRESHOLD} ms
     */
    public WaitingThread(int delay) {
        super();
        checkMsMinimum("delay", delay, true);
        this.delay = delay;
    }


    /**
     * @param delay   time in milliseconds by which <code>{@link WaitingThread}</code> will delay its
     *                first call to its <code>task()</code>
     * @param timeout time in milliseconds after wchich loop repeating <code>task()</code>
     *                (called in <code>Thread.run()</code>) will terminate
     *                regardless of the <colde>task()</colde> result
     */
    public WaitingThread(int delay, int timeout) {
        this(delay);
        this.timeout = timeout;
        checkIntervalFitsTimeout(timeout, interval);
    }


    /**
     * @param delay    time in milliseconds by which <code>{@link WaitingThread}</code> will delay its
     *                 first call to its <code>task()</code>
     * @param timeout  time in milliseconds after wchich loop repeating <code>task()</code>
     *                 (called in <code>Thread.run()</code>) will terminate
     *                 regardless of the <colde>task()</colde> result
     * @param interval interval in milliseconds between repeating the call to <code>task()</code>
     */
    public WaitingThread(int delay, int timeout, int interval) {
        this(delay);
        this.timeout = timeout;
        this.interval = interval;
        checkMsMinimum("interval", interval, false);
        checkIntervalFitsTimeout(timeout, interval);
    }


    /**
     * Repeatedly calls <code>task()</code> until either
     * <ul>
     * <li><code>result</code> is <code>true</code></li>
     * <li>or <code>timeout</code> has been reached.</li>
     * </ul>
     * <p>In each loop assigns value returned from <code>task()</code> to <code>result</code>.
     */
    @Override
    public void run() {
        threadId = Thread.currentThread().getId();
        result = false;

        int timeLeft = timeout;

        if (delay > 0)
            doSleep(delay);

        while (timeLeft > 0 && !result && keepRunning) {
            doSleep(interval);
            timeLeft -= interval;
            result = task();
        }
    }


    // PRIVATE
    // =============================================================================================
    private void logJoin(String logResult) {
        Utils.logNamePid(TAG, "[" + threadId + "] ==> " + logResult + " *** THREAD-JOIN ***");
    }


    /**
     * source:
     * <br>https:*stackoverflow.com/questions/11498585/how-to-suspend-a-java-thread-for-a-small-period-of-time-like-100-nanoseconds
     * <br><br>
     * The granularity of sleeps is generally bound by the thread scheduler's interrupt period.
     * In Linux, this interrupt period is generally 1ms in recent kernels.
     * In Windows, the scheduler's interrupt period is normally around 10 or 15 milliseconds
     * <br><br>
     * Here experimentally established minimum: {@link WaitingThread#TIMEOUT_NsMs_THRESHOLD} ms.
     * Therefore below this threshold we use busy-wait.
     */
    private void doSleep(int waitMs) {
        try {
            if (waitMs >= TIMEOUT_NsMs_THRESHOLD && interval >= INTERVAL_NsMs_THRESHOLD)
                sleep(waitMs);
            else {
                // CAREFUL! this is busy-waiting, use only when necessary
                long startNs = System.nanoTime();
                while (System.nanoTime() - startNs < waitMs * 1000000) ;
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void checkMsMinimum(String paramName, int waitMs, boolean zeroIsOk) {
        if (!(waitMs == 0 && zeroIsOk) && waitMs < TIMEOUT_NsMs_THRESHOLD) {
            interval = waitMs / 2;
            System.out.println(String.format(Locale.getDefault(),
                    "WARNING => %s: %d ms => WaitingThread uses BUSY-WAIT for less than " + TIMEOUT_NsMs_THRESHOLD + " ms! <=",
                    paramName, waitMs));
        }
    }

    private void checkIntervalFitsTimeout(int timeout, int interval) {
        if (timeout < interval) {
            interval = timeout / 2;
            throw new RuntimeException(String.format(Locale.getDefault(),
                    "WaitingThread: timeout (%d) is smaller than interval (%d).",
                    timeout, interval));
        }
    }

}
