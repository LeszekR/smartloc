package smartloc.utils;

import smartloc.exceptions.IException;

public enum EInstrumentedTestException implements IException {

    UNIMPLEMENTED_TEST("This test is not implemented yet"),
    UNIMPLEMENTED_UIAUTOMATOR_TEST("This test needs UI_AUTOMATOR and is not implemented yet");


    public final String message;

    EInstrumentedTestException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
