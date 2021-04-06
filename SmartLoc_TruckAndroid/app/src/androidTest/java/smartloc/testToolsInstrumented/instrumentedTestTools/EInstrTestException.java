package smartloc.testToolsInstrumented.instrumentedTestTools;

import smartloc.exceptions.IException;

public enum EInstrTestException implements IException {

    BAD_TASK_INTERVAL_FOR_SUCCESS("LoopTask with nextRunSetter interval must be equal to its primary interval"),
    UNIMPLEMENTED_TEST("This test is not implemented yet"),
    UNIMPLEMENTED_UIAUTOMATOR_TEST("This test needs UI_AUTOMATOR and is not implemented yet");


    public final String message;

    EInstrTestException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
