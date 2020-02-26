package smartloc.truckPhone.components.test_helpers.waiting_counters;


import smartloc.truckPhone.components.exceptions.IException;

public enum EWaitingException implements IException {

    WAITING_LOCK_NOT_ACTIVATED("Check your test - WaitingLock must be ACTIVATED BEFORE the test"),
    WAITING_LOCK_DOUBLE_ACTIVATED("Attempt to activate WaitingLock TWICE - correct your test flow"),
    WAITING_LOCK_NOT_ALL_IDLE("WaitingLock HAS UNLOCKED LockCounters"),
    WAITING_COUNTER_NEGATIVE("LockCounter LESS THAN ZERO"),
    WAITING_COUNTER_NOT_STARTED("WaitingCounter was not initiated (NOT LOCKED)"),
    WAITING_THREAD_TIMEOUT("WaitingLock TIMED OUT returning FALSE");

    public final String message;

    EWaitingException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
