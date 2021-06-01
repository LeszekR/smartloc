package smartloc.truckphone.test_helpers;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import androidx.annotation.VisibleForTesting;
import smartloc.truckphone.globals.utils.UtilStatic;
import smartloc.truckphone.test_helpers.waiting_counters.EWaiter;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingLock;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingThread;
import smartloc.truckphone.test_helpers.waiting_counters.WaitingUtils;

import static smartloc.truckphone.test_helpers.waiting_counters.EWaiter.MainServiceLoc_DESTROY;
import static smartloc.truckphone.test_helpers.waiting_counters.EWaiter.MainServiceLoc_START;
import static smartloc.truckphone.test_helpers.waiting_counters.EWaiter.MainServiceLoc_UNBIND;


@VisibleForTesting
public class TestUtils {

    private static final String TAG = "TestUtils";


    public static synchronized void startServiceWithIntent(Context context, Intent serviceIntent) {
        UtilStatic.logNamePid(TAG, "startServiceWithIntent_STARTING_SERVICE");
        WaitingThread waitingThread = WaitingUtils.lockAndStartWaiting(TAG, "ActivityTestRule",
                0, 2000, 100, true,
                MainServiceLoc_START);
        // ........................................................
        context.startService(serviceIntent);
        // ........................................................
        WaitingUtils.joinWaitingThread(waitingThread);
    }

    public static synchronized WaitingThread forceStopService(Context context, Class serviceClass, String msg) {
        WaitingThread waitingThread = WaitingUtils.lockAndStartWaiting(TAG, msg,
                0, 10000, 200, true,
                MainServiceLoc_DESTROY);
        // ........................................................
        // TODO 9: do NOT throw away until self-restart-service is introduced. Uncomment then and use.
//        ServiceRunStatusSwitch.deactivateService(context, serviceClass);
        context.stopService(new Intent(context, serviceClass));
        // ........................................................
        WaitingUtils.joinWaitingThread(waitingThread);
        return waitingThread;
    }

    public static void unbindTestContext(Context context, String msg) {
        WaitingThread waitingThread = WaitingUtils.lockAndStartWaiting(TAG, msg,
                0, 10000, 100, true,
                MainServiceLoc_UNBIND);
        context.unbindService(TestUtils.getMockServiceConnection());
        WaitingUtils.joinWaitingThread(waitingThread);
    }

    public static ServiceConnection getMockServiceConnection() {
        return new ServiceConnection() {
            public void onServiceConnected(ComponentName name, IBinder service) {
            }

            public void onServiceDisconnected(ComponentName name) {
            }
        };
    }


    public static void logTestPrep() {
        UtilStatic.logNamePid(TAG, ">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
        UtilStatic.threadSleep(10);
        UtilStatic.logNamePid(TAG, "========> TEST PREPARATION <========");
    }

    public static void logTestStart() {
        UtilStatic.logNamePid(TAG, ">>>>>>>>>>>>>>>>>>>>>>>>>>");
        UtilStatic.logNamePid(TAG, ">>>>>>> TEST START >>>>>>>");
        UtilStatic.logNamePid(TAG, ">>>>>>>>>>>>>>>>>>>>>>>>>>");
        UtilStatic.threadSleep(10);
    }

    public static void logTestEnd() {
        UtilStatic.logNamePid(TAG, "<<<<<<<<<<<<<<<<<<<<<<<<");
        UtilStatic.logNamePid(TAG, "<<<<<<< TEST END <<<<<<<");
        UtilStatic.logNamePid(TAG, "<<<<<<<<<<<<<<<<<<<<<<<<");
        UtilStatic.threadSleep(10);
    }

    public static void logTestFinished() {
        UtilStatic.logNamePid(TAG, "=====> TEST CLEAN-UP FINISHED <=====");
        UtilStatic.threadSleep(10);
        UtilStatic.logNamePid(TAG, "<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<");
    }


    public static void testWait(int delay) {
        new WaitingThread(delay, 10) {
            public boolean task() {
                return false;
            }
        }.blockAndJustWait(false);
    }


    /**
     * Necessary in cases when Android tries to kill the service on <code>unbindService</code>.
     * <p>In such a case the service run-status in <code>SharedPreferences</code> is still set to true.
     * As a result <code>ServiceBaseResilient</code> on kill attempt
     * sends self-restart broadcast and locks <code>MainServiceLoc_START</code>.
     * In such scenario we must additionally wait wor the lock to be released here.
     * <p>(We do not have control over Android here - hence contingency has to be prepared.)
     * <p></p>
     * <p>WARNING: this DOES NOT GUARANTEE catching Android's attempt to kill the service if Android
     * does it after <code>delay</code> ms.
     *
     * @param waiter <code>LockCounter</code> to be waited for
     * @param delay  Time in ms before checking whether Android tried to kill the service. If until
     *               that time it did not happen the method will return even if Android actually
     *               tries to kill the service it the next moment.
     */
    // TODO 9: make test of it!!
    public static void waitIfAndroidKilledService(EWaiter waiter, int delay) {
        UtilStatic.logNamePid(TAG, "[[ WAIT for ANDROID SERVICE-KILL ]]");

        // First give Android time to try and kill the service.
        // If it does then ServiceBaseResilient will call sendSelfRestartBroadcast where it will
        // call WaitingLock.lock(MainServiceLoc_RESTART) thus creating its instance.
        WaitingThread waitingThread = new WaitingThread(delay) {
            @Override
            public boolean task() {
                return !WaitingLock.isNull(waiter);
            }
        };
        waitingThread.blockAndJustWait(false);

        if (!WaitingLock.isNull(waiter)) {
            UtilStatic.logNamePid(TAG, "[[ ANDROID KILLED-SERVICE => WAITNG FOR RESTART ]]");
            WaitingUtils.waitForIdle(0, 5000, 250, waiter);
        }

        waitingThread.stopRun();
    }


    public static double calcHeightPart(int maxTries, int i) {
        double startHalf = 0.5;

        double oddQuarter = 0.25 * (i % 2);

        int iterHalf = i / 2;
        int maxTriesHalf = maxTries / 2;
        double singleStep = 0.5 / maxTries;
        double smallSteps = iterHalf % maxTriesHalf * singleStep;

        return startHalf + oddQuarter + smallSteps;
    }

    public static long getTimeMs() {
        return System.currentTimeMillis() % 10000;
    }

    public static long getTimeNs(int precision) {
        precision = 6 - Math.min(6, precision);
        return (long) (System.nanoTime() % 1000000 / Math.pow(10.0, precision));
    }

    public static String getTimeMsNs() {
        return String.valueOf(getTimeMs()) + "." + String.valueOf(getTimeNs(2));
    }
}