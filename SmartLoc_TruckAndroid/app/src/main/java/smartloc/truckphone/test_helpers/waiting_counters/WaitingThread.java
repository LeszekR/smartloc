package smartloc.truckphone.test_helpers.waiting_counters;

import java.util.Locale;

import lombok.Setter;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.utils.UtilStatic;

import static smartloc.truckphone.test_helpers.TestUtils.getTimeMs;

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

    private final long MS_NS_MULTIP = 1000000;
    private final long TIMEOUT_NsMs_THRESHOLD = 50 * MS_NS_MULTIP;   // 50 milliseconds
//    private final long INTERVAL_NsMs_THRESHOLD = 100 * MS_NS_MULTIP;


    private long delayNs = 0;
    private long intervalNs = 100 * MS_NS_MULTIP;        //  100 milliseconds
    private long timeoutNs = 2000 * MS_NS_MULTIP;        // 2000 milliseconds
    private boolean result;
    private boolean throwOnFail = false;
    private long threadId = -1;
    private boolean keepRunning = true;
    @Setter private Runnable runAtTheEnd = null;


    // API
    // ==============================================================================================

    /**
     * Testing task that will tell us whether the expected condition has been satisfied.
     * <p>Her must be put the method built to deliver the <code>actual</code> result for test assertion.
     *
     * @return Result of supplied external method which checks the desired condition in application.
     */
    public abstract boolean task();


    /**
     * Sets flag {@link WaitingThread#keepRunning}<tt>=true</tt>. This flag controls the thread
     * running. Once set to <tt>false</tt> the <tt>Thread.run()</tt> will be stopped.
     * <br><br>
     * Then it calls <tt>super.start()</tt>
     */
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
            // TODO test-cleanup: remove after tests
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
    // TODO 9: make test of blockAndJustWait
    public boolean blockAndJustWait(boolean throwOnFail) {
        setThrowOnFail(throwOnFail);
        start();
        return threadJoin();
    }


    /**
     * Sets flag {@link WaitingThread#keepRunning}<tt>=false</tt>. This flag controls the thread
     * running. Once set to <tt>false</tt> the <tt>Thread.run()</tt> will be stopped.
     */
    public void stopRun() {
        UtilStatic.logNamePid(TAG, "[" + threadId + "]       ### THREAD-KILL ###");
        keepRunning = false;
    }


    /**
     * @param throwOnFail if <tt>true</tt>: then if {@link WaitingThread#task()} still never returned
     *                    <tt>true</tt> while {@link WaitingThread#threadJoin()} is called then
     *                    <tt>threadJoin()</tt> throws <tt>RuntimeException</tt>,
     *                    <br><tt>false</tt>: does not throw if <tt>task()</tt> never succeeded.
     */
    public void setThrowOnFail(boolean throwOnFail) {
        this.throwOnFail = throwOnFail;
    }


    // CONSTRUCTORS
    // ==============================================================================================
    public WaitingThread() {
        super();
    }


    /**
     * @param delayMs time in milliseconds by which <code>{@link WaitingThread}</code> will delay its
     *                first call to its <code>task()</code>
     *                <br><br>
     *                COMMENT:
     *                <br>stackoverflow.com/questions/11498585/how-to-suspend-a-java-thread-for-a-small-period-of-time-like-100-nanoseconds
     *                <br>
     *                The granularity of sleeps is generally bound by the thread scheduler's interrupt period.
     *                In Linux, this interrupt period is generally 1ms in recent kernels.
     *                In Windows, the scheduler's interrupt period is normally around 10 or 15 milliseconds.
     *                <br><br>
     *                LR: experimentally established minimum on LR's laptop = {@link WaitingThread#TIMEOUT_NsMs_THRESHOLD} ms
     */
    public WaitingThread(int delayMs) {
        super();
        delayNs = delayMs * MS_NS_MULTIP;
        intervalNs = delayNs / 2;
        checkWarnBusyWait("delay", delayNs, true);
    }


    /**
     * @param delayMs   time in milliseconds by which <code>{@link WaitingThread}</code> will delay its
     *                  first call to its <code>task()</code>
     * @param timeoutMs time in milliseconds after wchich loop repeating <code>task()</code>
     *                  (called in <code>Thread.run()</code>) will terminate
     *                  regardless of the <colde>task()</colde> result
     */
    public WaitingThread(int delayMs, int timeoutMs) {
        this(delayMs);
        timeoutNs = timeoutMs * MS_NS_MULTIP;
        intervalNs = Math.min(50000000L, timeoutNs / 10L);
    }

    /**
     * Here {@link WaitingThread#intervalNs} is always 0 - making
     *
     * @param endTimeMs  system time in NANOseconds at wchich loop repeating <code>task()</code>
     *                   (called in <code>Thread.run()</code>) will terminate
     *                   regardless of the <colde>task()</colde> result
     * @param intervalMs <ul>
     *                   <li> if set to 0 this <tt>WaitingThread</tt> wil use busy-wait in its sleeps;
     *                   use zero-interval ONLY IN TESTS and with caution, busy-wait should be avoided;
     *                   this possibility is designed to make tests run things at maximally precise moment
     *                   in time - e.g. parallel call of the same method from multiple threads,
     *                   </li>
     *                   <li>
     *                   can be a fraction of ms - <tt>WaitingThread</tt> will wait this fraction
     *                   following ns granularity.
     *                   </li>
     *                   </ul>
     */
    public WaitingThread(final long endTimeMs, final double intervalMs) {
        super();

        delayNs = 0;
        intervalNs = (long) Math.max(intervalMs * MS_NS_MULTIP, 0L);

        long endNs = endTimeMs * MS_NS_MULTIP;
        long startNs = System.currentTimeMillis() * MS_NS_MULTIP;
        if (endNs <= startNs)
            throw new RuntimeException("WaitingThread endTime already passed - endTime: " + endTimeMs + ", currentTime: " + startNs);
        timeoutNs = endNs - startNs;

        throwOnIntervalGreaterThanTimeout(timeoutNs, intervalNs);
        checkWarnBusyWait("interval", intervalNs, true);
    }


    /**
     * @param delayMs    time in milliseconds by which <code>{@link WaitingThread}</code> will delay its
     *                   first call to its <code>task()</code>
     * @param timeoutMs  time in milliseconds after wchich loop repeating <code>task()</code>
     *                   (called in <code>Thread.run()</code>) will terminate
     *                   regardless of the <colde>task()</colde> result
     * @param intervalMs interval in milliseconds between repeating the call to <code>task()</code>
     */
    public WaitingThread(int delayMs, int timeoutMs, int intervalMs) {
        this(delayMs);
        this.timeoutNs = timeoutMs * MS_NS_MULTIP;
        this.intervalNs = intervalMs * MS_NS_MULTIP;
        throwOnIntervalGreaterThanTimeout(timeoutNs, intervalNs);
        checkWarnBusyWait("interval", intervalNs, false);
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

        long timeLeftNs = timeoutNs;

        if (delayNs > 0)
            doSleepNanoSecs(delayNs);

        while (timeLeftNs > 0 && !result && keepRunning) {
            doSleepNanoSecs(intervalNs);
            timeLeftNs -= intervalNs;
            result = task();
        }

        if (runAtTheEnd != null) {
            runAtTheEnd.run();
        }
    }


    // PRIVATE
    // ==============================================================================================
    private void logJoin(String logResult) {
        UtilStatic.logNamePid(TAG, "[" + threadId + "] ==> " + logResult + " *** THREAD-JOIN ***");
    }


    /**
     * source:
     * <br>https:*stackoverflow.com/questions/11498585/how-to-suspend-a-java-thread-for-a-small-period-of-time-like-100-nanoseconds
     * <br><br>
     * The granularity of sleeps is generally bound by the thread scheduler's interrupt period.
     * In Linux, this interrupt period is generally 1ms in recent kernels.
     * In Windows, the scheduler's interrupt period is normally around 10 or 15 milliseconds
     * <br><br>
     * Here we use minimum: {@link WaitingThread#TIMEOUT_NsMs_THRESHOLD} ms - established
     * experimentally for LR P17 machine as approx granularity of the machine's sleeps.
     * Below this threshold we use busy-wait.
     */
    private void doSleepNanoSecs(long waitNs) {
        if (waitNs == 0)
            return;

        try {
            if (waitNs >= TIMEOUT_NsMs_THRESHOLD)
                sleep(waitNs / MS_NS_MULTIP);
            else {
                // CAREFUL! this is busy-waiting, use only when necessary
                long startNs = System.nanoTime();
                while (System.nanoTime() - startNs < waitNs) ;
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void checkWarnBusyWait(String paramName, long waitNs, boolean zeroIsOk) {
        if (!(waitNs == 0 && zeroIsOk) && waitNs < TIMEOUT_NsMs_THRESHOLD) {
//            intervalNs = waitNs / 2;
            System.out.println(String.format(Locale.getDefault(),
                    "WARNING => %s: %f ms => WaitingThread uses BUSY-WAIT for less than " + TIMEOUT_NsMs_THRESHOLD / MS_NS_MULTIP + " ms! <=",
                    paramName, waitNs / MS_NS_MULTIP * 1.0));
        }
    }

    private void throwOnIntervalGreaterThanTimeout(long timeoutNs, long intervalNs) {
        if (timeoutNs < intervalNs) {
//            intervalNs = timeoutNs / 2;
            throw new RuntimeException(String.format(Locale.getDefault(),
                    "WaitingThread: timeoutNs (%d) is smaller than intervalNs (%d).",
                    timeoutNs, intervalNs));
        }
    }

}
