package smartloc.truckPhone.globals.components.test_helpers;

import java.util.Timer;
import java.util.TimerTask;

import smartloc.truckPhone.globals.components.utils.Utils;


/**
 * Tool class for tests that need to be delayed and / or repeated a number of times but performed not
 * longer than given time in ms.
 */

public abstract class TestDelayedRunner extends Thread {

    private static final String TAG = "TestDelayedRunner";

    private int timeLeft;
    private boolean result;
    private Timer timer = new Timer();

    /**
     * Testing task passed from the calling method. The method must return <code>boolean</code>.
     *
     * @return @see constructor description.
     */
    protected abstract boolean task();


    /**
     * Runs test tasks that need to be delayed and / or repeated a number of times but performed not
     * longer than given time in ms.
     *
     * @param expected   value expected in the test - once returned from <code>task()</code>
     *                   - breaks further repetitions and returns.
     * @param delay      time in ms before first run of the <code>task()</code>
     * @param interval   interval in ms between repetitions of <code>task()</code>
     * @param maxRunTime max ms after which <code>runTest()</code> returns
     */
    public boolean runTest(boolean expected, int delay, int interval, int maxRunTime) throws Exception {
        result = !expected;
        timeLeft = maxRunTime;
        return repeatTask(expected, delay, interval, maxRunTime);
    }

    /**
     * First delays <code>delay</code> ms then starts repeating <code>task()</code> every
     * <code>interval</code> ms.
     *
     * @return If <code>expected</code> result has been returned from <code>task()</code> before
     * <code>maxRunTime</code> then returns this result, else returns negated <code>expected</code>.
     * @throws Exception on <code?Thread.sleep()</code>
     */
    private boolean repeatTask(final boolean expected, final int delay, final int interval, final int maxRunTime) throws Exception {
        int counter = 0;
        int taskDelay;

        while (result != expected && timeLeft > 0) {
            counter++;
            Utils.logNamePid(TAG, "test repeat: " + counter);

            taskDelay = counter <= 1 ? delay : interval;
            timeLeft -= interval;
            timer.schedule(new TestTimerTask(), taskDelay);
            Thread.sleep(taskDelay + 5);
        }
        return result;
    }


    private class TestTimerTask extends TimerTask {
        @Override
        public void run() {
            result = task();
        }
    }
}
