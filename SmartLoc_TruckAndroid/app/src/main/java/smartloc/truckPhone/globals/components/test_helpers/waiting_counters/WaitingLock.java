package smartloc.truckPhone.globals.components.test_helpers.waiting_counters;

import java.util.HashMap;
import java.util.Objects;

import androidx.annotation.VisibleForTesting;
import lombok.Getter;
import smartloc.truckPhone.exceptions.MException;
import smartloc.truckPhone.globals.components.utils.Utils;

import static smartloc.truckPhone.globals.components.test_helpers.waiting_counters.EWaitingException.WAITING_COUNTER_NEGATIVE;
import static smartloc.truckPhone.globals.components.test_helpers.waiting_counters.EWaitingException.WAITING_COUNTER_NOT_STARTED;
import static smartloc.truckPhone.globals.components.test_helpers.waiting_counters.EWaitingException.WAITING_LOCK_DOUBLE_ACTIVATED;
import static smartloc.truckPhone.globals.components.test_helpers.waiting_counters.EWaitingException.WAITING_LOCK_NOT_ACTIVATED;
import static smartloc.truckPhone.globals.components.test_helpers.waiting_counters.EWaitingException.WAITING_LOCK_NOT_ALL_IDLE;


//
public class WaitingLock {

    private static final String TAG = "WaitingLock";

    @Getter
    private static boolean active = false;
    @Getter
    private StringBuilder sb = new StringBuilder();

    @Getter
    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    public HashMap<EWaiter, LockCounter> counterMap = new HashMap<>();

    // will be null in production
    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    public static WaitingLock instance;


    // API
    // =============================================================================================
    public static synchronized void activate() {
        activate(false);
    }

    public static synchronized void activate(boolean exceptionThrown) {
        Utils.logNamePid(TAG, "!! ACTIVATE !!");
        if (instance == null)
            instance = new WaitingLock();
        instance.throwIfDoubleActivate();
        if (!exceptionThrown)
            instance.throwIfNotEmpty();
        active = true;
    }

    public static synchronized void deactivate() {
        deactivate(false);
    }

    public static synchronized void deactivate(boolean exceptionThrown) {
        if (!active)
            throw MException.get(WAITING_LOCK_NOT_ACTIVATED, TAG);
        Utils.logNamePid(TAG, "!! DE-ACTIVATE !!");
        active = false;
        if (!exceptionThrown)
            instance.throwIfNotEmpty();
        instance.clearAllCounters();
    }

    public static synchronized void reActivate() {
        deactivate();
        activate();
    }

    public static void lock(String tag, String msg, EWaiter waiter) {
        if (!active) return;
        if (instance.getWaitingCounter(waiter) == null)
            instance.addWaitingCounter(waiter);
        else
            instance.getWaitingCounter(waiter).lock(tag, msg);
    }


    public static void unlock(String tag, String msg, EWaiter waiter) {
        if (!active) return;

        LockCounter lockCounter = instance.getWaitingCounter(waiter);

        if (lockCounter == null) return;
        // We assume that uninitiated counter was not needed for the test.
        // BEWARE! The counter might have been necessary!
        // If this causes problems then get back to throwing - but remember that then keeping count
        // of all counters that are triggered during test becomes a chore.
//            throw MException.get(WAITING_COUNTER_NOT_STARTED, waiter.name(), TAG);

        if (lockCounter.getCounter() == 0)
            throw MException.get(WAITING_COUNTER_NEGATIVE, getWaiterTxt(waiter), TAG);

        lockCounter.unlock(tag, msg);
    }


    public static boolean isIdle(EWaiter waiter) {
        if (!active)
            throw MException.get(WAITING_LOCK_NOT_ACTIVATED, TAG);

        LockCounter waitingLock = instance.getWaitingCounter(waiter);

        if (waitingLock == null)
            if (waiter.nullAllowed)
                return true;
            else
                throw MException.get(WAITING_COUNTER_NOT_STARTED, getWaiterTxt(waiter), TAG);

        return waitingLock.isIdle();
    }

    public static boolean isNull(EWaiter waiter) {
        return instance.getWaitingCounter(waiter) == null;
    }


    // PRIVATE
    // =============================================================================================
    private LockCounter getWaitingCounter(EWaiter waiter) {
        return getCounterMap().get(waiter);
    }

    private void addWaitingCounter(EWaiter waiter) {
        getCounterMap().put(waiter, new LockCounter(waiter));
    }

    private void clearAllCounters() {
        counterMap.clear();
//        for (EWaiter waiter : counterMap.keySet())
//            Objects.requireNonNull(counterMap.get(waiter)).clear();
    }

    private void throwIfDoubleActivate() {
        if (isActive())
            throw MException.get(WAITING_LOCK_DOUBLE_ACTIVATED, TAG);
    }

    private void throwIfNotEmpty() {
        String locked = countLocked();
        if (!locked.isEmpty())
            throw MException.get(WAITING_LOCK_NOT_ALL_IDLE, locked, TAG);
    }

    private synchronized String countLocked() {
        int locked = 0;
        sb.setLength(0);
        LockCounter counter;

        for (EWaiter waiter : counterMap.keySet()) {
            counter = Objects.requireNonNull(counterMap.get(waiter));
            if (!counter.isIdle()) {
                sb.append("\n");
                sb.append(counter.getCounter());
                sb.append(": ");
                sb.append(counter.getName());
                locked += counter.getCounter();
            }
        }
        return locked == 0 ? "" : "\n==> locked: " + locked + ": " + sb.toString() + "\n";
    }

    private static String getWaiterTxt(EWaiter waiter) {
        return "(" + waiter.name() + ")";
    }
}
