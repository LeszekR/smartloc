package smartloc.truckphone.utilsForUnitTests.unitTestTools;

import smartloc.truckphone.exceptions.IException;

public enum EUnitTestException implements IException {

    BAD_TASK_INTERVAL_FOR_SUCCESS("LoopTask with nextRunSetter interval must be equal to its primary interval"),
    UNIMPLEMENTED_TEST("This test is not implemented yet"),
    REQUIRES_ROBOLECTRIC("This method can only be used in ROBOLECTRIC and - this test is not run by ROBO"),
    NULL_ARGUMENT("Arguement must not be null");


    public final String message;

    EUnitTestException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
