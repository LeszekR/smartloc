package smartloc.truckphone.toolsForInstrTests.exceptions;


import smartloc.truckphone.exceptions.IException;

public enum ETestException implements IException {


    UIAUTOMATOR_GONE_OBJECT_FAIL("OBJECT FAILED TO VANISH in UIAutomator test"),
    UIAUTOMATOR_FIND_OBJECT_FAIL("FAILED TO FIND OBJECT in UIAutomator test"),
    UIAUTOMATOR_KILL_APPS_FAIL("Failed to kill apps from Recent in UIAutomator test"),
    TEST_KILL_SERVICE_FAIL("Failed to kill MainService in"),
    TEST_KILL_PULSE_FAIL("Failed to kill PulseActivity");


    public final String message;

    ETestException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
