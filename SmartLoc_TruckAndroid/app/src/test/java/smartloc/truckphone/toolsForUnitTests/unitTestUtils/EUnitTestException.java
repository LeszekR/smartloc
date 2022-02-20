package smartloc.truckphone.toolsForUnitTests.unitTestUtils;

import smartloc.truckphone.exceptions.IException;

public enum EUnitTestException implements IException {

    BAD_TASK_INTERVAL_FOR_SUCCESS("LoopTask with nextRunSetter interval must be equal to its primary interval"),
    REQUIRES_ROBOLECTRIC("This method can only be used in ROBOLECTRIC and - this test is not run by ROBO"),
    NULL_ARGUMENT("Arguement must not be null"),
    LOCATION_QUEUE_EMPTY("Locations queue is empty - set ENOUGH locations BEFORE TEST"),
    LOCATION_TABLE_EMPTY("Locations table is empty - you must pass at least ONE location to test"),
    LOCATION_LISTENER_ARR_EMPTY("LocationListener array is empty - one LocationListener should be set"),
    LOCATION_LISTENER_ARR_TOO_MANY("LocationListener array contains MORE THAN 1 LISTENER - SmartLoc should use only one at a time"),
    LOCATION_HAS_NOT_2_COORDS("Location coords must contain EXACTLY TWO double coordinates"),
    UNIMPLEMENTED_METHOD_TO_BE_TESTED("Tested method yet unimplemented"),
    UNIMPLEMENTED_TEST("This test is not implemented yet");

    public final String message;

    EUnitTestException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
